package ro.jtonic.springktdsl

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class SpringKtDslApplication

fun main(args: Array<String>) {
    runApplication<SpringKtDslApplication>(*args)
}
