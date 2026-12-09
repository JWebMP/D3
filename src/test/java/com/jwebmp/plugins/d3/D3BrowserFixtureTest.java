package com.jwebmp.plugins.d3;

import com.guicedee.client.IGuiceContext;
import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.angular.client.services.AnnotationHelper;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.testing.BrowserFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Writes the page the headless-browser specs in {@code src/test/browser} drive in Chrome (run them with
 * {@code node ../../testlib/browser/run.mjs .} after this test). D3 has no Java component model; the plugin's contribution is
 * the npm package and the global script, so the page carries exactly the global scripts the Angular asset manager emits and the
 * fixture's npm dependencies are the packages the plugin declares with its {@code @TsDependency}, at the declared version.
 */
class D3BrowserFixtureTest {

    @Test
    @DisplayName("Page with the D3 global script for the browser")
    void d3Fixture() {
        List<NgScript> all = IGuiceContext.get(AnnotationHelper.class).getGlobalAnnotations(NgScript.class);
        List<String> scripts = all.stream()
                .filter(s -> s.value().startsWith("node_modules/"))
                .sorted(Comparator.comparingInt(NgScript::sortOrder))
                .map(NgScript::value)
                .toList();
        assertTrue(scripts.contains("node_modules/d3/dist/d3.min.js"), "the d3 bundle must be a global script: " + scripts);

        Map<String, String> dependencies = new TreeMap<>();
        for (TsDependency d : D3PageConfigurator.class.getAnnotationsByType(TsDependency.class)) {
            dependencies.put(d.value(), d.version());
        }
        for (String script : scripts) {
            String pkg = script.substring("node_modules/".length()).split("/")[0];
            assertTrue(dependencies.containsKey(pkg), "no @TsDependency declares " + pkg + " which " + script + " is loaded from");
        }
        assertEquals("^7.9.2", dependencies.get("d3"));

        Page<?> page = new Page<>();
        page.getOptions().setDynamicRender(false);
        page.getOptions().setTitle("D3");
        page.getBody().add(new DivSimple<>().setID("host"));
        String html = page.toString(true);
        StringBuilder head = new StringBuilder();
        for (String path : scripts) {
            head.append("<script src=\"/").append(path).append("\"></script>\n");
        }
        assertTrue(html.indexOf("</head>") > 0 && html.indexOf("</head>") < html.indexOf("<body"), "head must precede the body: " + html);
        BrowserFixture.write("d3-global", html.replace("</head>", head + "</head>"), dependencies);
    }
}
