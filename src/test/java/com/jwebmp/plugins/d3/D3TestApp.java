package com.jwebmp.plugins.d3;

import com.jwebmp.core.base.angular.client.annotations.angular.NgApp;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.angular.services.NGApplication;
import com.jwebmp.core.base.html.DivSimple;

/**
 * A minimal Angular application, the unit that the generated {@code package.json} and the global scripts belong to.
 */
@NgApp(value = "d3-test-app", bootComponent = D3TestApp.Home.class)
public class D3TestApp extends NGApplication<D3TestApp> {

    /** The boot component. */
    @NgComponent("d3-home")
    public static class Home extends DivSimple<Home> implements INgComponent<Home> {}
}
