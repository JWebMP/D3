package com.jwebmp.plugins.d3;

import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.core.plugins.PluginStatus;
import com.jwebmp.core.services.IPage;
import com.jwebmp.core.services.IPageConfigurator;

/**
 * Page configurator for D3.js 7.x, the data-driven document manipulation library. It contributes the {@code d3} npm
 * dependency and the minified browser bundle, which defines the global {@code d3}.
 * <p>
 * D3 is a library of functions that an application calls from script; there is no Java component model on top of it.
 */
@PluginInformation(
        pluginName = "D3 Graphing",
        pluginUniqueName = "d3",
        pluginDescription =
                "D3.js is a JavaScript library for manipulating documents based on data. D3 helps you bring data to life using HTML, SVG, and CSS.",
        pluginVersion = "7.9.2",
        pluginDependancyUniqueIDs = "",
        pluginCategories = "d3, graphing, reports, graphs, svg",
        pluginSubtitle = "Create stunning graphs using the D3 toolkit.",
        pluginGitUrl = "https://github.com/JWebMP/JWebMP",
        pluginSourceUrl = "https://github.com/d3/d3",
        pluginWikiUrl = "https://github.com/JWebMP/JWebMP/wiki",
        pluginOriginalHomepage = "https://d3js.org/",
        pluginDownloadUrl = "https://mvnrepository.com/artifact/com.jwebmp.plugins/d3",
        pluginIconUrl = "",
        pluginIconImageUrl = "",
        pluginLastUpdatedDate = "2026/05/09",
        pluginGroupId = "com.jwebmp.plugins",
        pluginArtifactId = "d3",
        pluginModuleName = "com.jwebmp.plugins.d3",
        pluginStatus = PluginStatus.Released)
@TsDependency(value = "d3", version = "^7.9.2")
@NgScript("node_modules/d3/dist/d3.min.js")
public class D3PageConfigurator implements IPageConfigurator<D3PageConfigurator> {
    @Override
    public IPage<?> configure(IPage<?> page) {
        return page;
    }

    @Override
    public boolean enabled() {
        return true;
    }
}
