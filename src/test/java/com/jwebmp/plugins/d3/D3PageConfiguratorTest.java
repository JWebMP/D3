package com.jwebmp.plugins.d3;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.core.plugins.PluginStatus;
import com.jwebmp.core.services.IPageConfigurator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * What the D3 plugin contributes to an application: the npm dependency, the browser script and the registered
 * configurator.
 */
class D3PageConfiguratorTest {

    private static final Class<?> CONFIGURATOR = D3PageConfigurator.class;

    @Test
    void declaresTheD3NpmDependencyOnTheLatestSevenLine() {
        TsDependency dependency = CONFIGURATOR.getAnnotation(TsDependency.class);

        assertNotNull(dependency);
        assertEquals("d3", dependency.value());
        assertEquals("^7.9.2", dependency.version());
    }

    @Test
    void loadsTheMinifiedBundleThatDefinesTheGlobalD3() {
        NgScript script = CONFIGURATOR.getAnnotation(NgScript.class);

        assertNotNull(script);
        assertEquals("node_modules/d3/dist/d3.min.js", script.value());
    }

    @Test
    void thePluginInformationMatchesTheDeclaredNpmVersion() {
        PluginInformation info = CONFIGURATOR.getAnnotation(PluginInformation.class);

        assertEquals("d3", info.pluginUniqueName());
        assertEquals("7.9.2", info.pluginVersion());
        assertEquals("com.jwebmp.plugins.d3", info.pluginModuleName());
        assertEquals(PluginStatus.Released, info.pluginStatus());
    }

    @Test
    void isProvidedToTheModuleSystemAsTheOnlyPageConfigurator() {
        var provided = CONFIGURATOR.getModule().getDescriptor().provides().stream()
                .filter(p -> p.service().equals(IPageConfigurator.class.getName()))
                .flatMap(p -> p.providers().stream())
                .toList();

        assertEquals(List.of(CONFIGURATOR.getName()), provided);
    }

    @Test
    void isEnabledAndLeavesThePageItConfiguresUntouched() {
        D3PageConfigurator configurator = new D3PageConfigurator();
        Page<?> page = new Page<>();
        String before = page.toString(true);

        assertTrue(configurator.enabled());
        assertSame(page, configurator.configure(page));
        assertEquals(before, page.toString(true));
    }
}
