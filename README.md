# BeanRegistrarDsl Test Project

Test project for IntelliJ IDEA support of Spring Framework 7 `BeanRegistrarDsl`.

## IDE Issues Tested

1. **No autowired candidates found** - `bean<BusinessFoo>()` shows error despite transitive registration
2. **Missing navigation** - Cannot navigate from `registerBean<CoreFoo>()` to its usage in `CoreBar`
3. **Missing "Autowired In" in structure** - Structure panel shows `<empty>` for autowired places
4. **Missing transitive beans in diagram** - `BusinessBeans` and `BusinessFoo` not shown in dependency diagram
5. **Missing gutter icons** - No Spring icon on `register(registrar = businessBeans)` line
6. **Missing transitive beans in structure** - `BusinessFoo` not shown in "Produced Beans"

## Key File

`CoreBeans.kt` - demonstrates transitive registration via `register(registrar = businessBeans)`
