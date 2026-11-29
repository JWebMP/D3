package com.jwebmp.plugins.d3;

import com.jwebmp.core.Page;
import org.junit.jupiter.api.Test;

public class D3PageConfiguratorTest {

    @Test
    public void isEnabled() {
        Page<?> p = new Page();
        System.out.println(p.toString(true));
    }
}
