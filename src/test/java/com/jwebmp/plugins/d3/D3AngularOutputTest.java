package com.jwebmp.plugins.d3;

import com.jwebmp.core.base.angular.client.AppUtils;
import com.jwebmp.core.base.angular.services.compiler.assets.AssetManager;
import com.jwebmp.core.base.angular.services.compiler.setup.AngularAppSetup;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The Angular application files that the plugin contributes to, as the application generates them.
 */
class D3AngularOutputTest {

    @Test
    void theGeneratedPackageJsonDependsOnD3() throws Exception {
        new AngularAppSetup(new D3TestApp()).processPackageJsonFile(D3TestApp.class);
        var file = AppUtils.getAppPackageJsonPath(D3TestApp.class, false);
        JsonNode dependencies = JsonMapper.builder().build().readTree(Files.readString(file.toPath())).get("dependencies");

        assertEquals("^7.9.2", dependencies.get("d3").asString());
    }

    @Test
    void theGlobalScriptsContainTheD3Bundle() {
        AssetManager assets = new AssetManager(new D3TestApp());
        assets.processScripts();

        assertTrue(assets.getScripts().contains("node_modules/d3/dist/d3.min.js"), assets.getScripts().toString());
    }

    @Test
    void thePluginIsExcludedFromClasspathScanningByModuleAndJarName() {
        var exclusions = new com.jwebmp.plugins.d3.implementations.D3ExclusionsModule();

        assertEquals(java.util.Set.of("com.jwebmp.plugins.d3"), exclusions.excludeModules());
        assertTrue(exclusions.excludeJars().contains("d3.jar"));
        assertTrue(exclusions.excludeJars().contains("d3-2*.jar"));
        // a sibling plugin whose jar starts with "d3-" followed by a letter is not excluded by this one
        assertFalse(exclusions.excludeJars().contains("d3-reingold-telford-tree.jar"));
    }
}
