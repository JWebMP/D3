package com.jwebmp.plugins.d3.implementations;

import com.guicedee.client.services.config.IGuiceScanModuleExclusions;
import com.guicedee.client.services.config.IGuiceScanJarExclusions;
import java.util.LinkedHashSet;
import java.util.Set;

/** SPI services and direct resource access do not require scanning this library. */
public class D3ExclusionsModule
        implements IGuiceScanModuleExclusions<D3ExclusionsModule>, IGuiceScanJarExclusions<D3ExclusionsModule> {
    @Override
    public Set<String> excludeModules() {
        return Set.of("com.jwebmp.plugins.d3");
    }

    @Override
    public Set<String> excludeJars() {
        Set<String> jars = new LinkedHashSet<>();
        jars.add("d3.jar");
        for (int digit = 0; digit <= 9; digit++) jars.add("d3-" + digit + "*.jar");
        return jars;
    }
}
