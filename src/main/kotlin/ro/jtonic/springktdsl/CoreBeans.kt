package ro.jtonic.springktdsl

import org.springframework.beans.factory.BeanRegistrarDsl
import org.springframework.core.env.get

class CoreBeans : BeanRegistrarDsl({
    val geeCValue: Int = env["gee.c"]?.toIntOrNull() ?: -1

    // This is transitive beans registration
    // BusinessBeans and all its beans should be registered through CoreBeans
    register(registrar = businessBeans)

    registerBean<CoreFoo>()

    registerBean<CoreBar>(
        name = "bar",
        prototype = true,
        lazyInit = true,
        description = "Custom description"
    ) {
        CoreBar(coreFoo = bean<CoreFoo>(), businessFoo = bean<BusinessFoo>())
    }

    profile("baz") {
        registerBean { CoreBaz(string = "Hello World!") }
    }
})

// Instance of BusinessBeans to be transitively registered
private val businessBeans = BusinessBeans()
