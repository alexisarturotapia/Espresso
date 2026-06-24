# Bank Account — Proyecto demostrativo

Proyecto Java + Spring Boot enfocado en mostrar **buenas prácticas de testing**
(pruebas unitarias con JUnit 5 + Mockito, y pruebas de integración), aplicando
**Arquitectura Limpia** y los **principios SOLID**.

Dominio elegido a propósito por ser simple de entender pero rico en reglas de
negocio: una **cuenta bancaria** con depósito y retiro.

## Cómo ejecutar

```bash
mvn spring-boot:run
```

La API queda disponible en `http://localhost:8080/api/accounts`.
Consola H2: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:bankdb`).

## Cómo correr las pruebas

```bash
mvn test
```

Esto ejecuta TODAS las pruebas: unitarias y de integración. Si quieres ver el
reporte de cobertura (JaCoCo): `target/site/jacoco/index.html` tras `mvn test`.

---

## 1. Arquitectura Limpia (Clean Architecture)

```
src/main/java/com/example/bankaccount/
├── domain/                  <- Núcleo: reglas de negocio puras, sin frameworks
│   ├── model/Account.java          (entidad rica, con sus invariantes)
│   ├── exception/                  (excepciones de negocio)
│   └── repository/AccountRepository.java   (PUERTO/interfaz)
│
├── application/             <- Casos de uso (orquestan el dominio)
│   ├── usecase/                    (interfaces: 1 por caso de uso)
│   ├── usecase/impl/                (implementaciones, @Service)
│   └── dto/                        (contratos de entrada/salida)
│
└── infrastructure/          <- Detalles técnicos (lo más externo / reemplazable)
    ├── persistence/                (JPA: AccountEntity, AccountRepositoryImpl = ADAPTADOR)
    └── web/                        (AccountController, manejo global de errores)
```

**Regla de dependencia**: las flechas de dependencia siempre apuntan hacia
adentro. `domain` no conoce a nadie. `application` solo conoce `domain`.
`infrastructure` conoce a `application` y `domain`, e implementa sus puertos.
Spring, JPA y HTTP son **detalles**, no el centro del diseño.

¿Por qué importa para el testing? Porque el dominio y los casos de uso se
pueden probar **sin levantar Spring ni una base de datos**, lo que hace las
pruebas unitarias rapidísimas y confiables.

## 2. Principios SOLID aplicados

| Principio | Dónde se ve en el código |
|---|---|
| **S** — Single Responsibility | Cada caso de uso (`CreateAccountService`, `DepositService`, `WithdrawService`...) tiene una única razón de cambio. `Account` solo conoce reglas de cuenta. |
| **O** — Open/Closed | Se pueden agregar nuevos casos de uso (ej. `TransferUseCase`) sin modificar los existentes, solo añadiendo nuevas clases. |
| **L** — Liskov Substitution | Cualquier implementación de `AccountRepository` (la real con JPA, o un mock en tests) es intercambiable sin romper a los casos de uso que la consumen. |
| **I** — Interface Segregation | En vez de una interfaz gorda `AccountService`, hay interfaces pequeñas y específicas: `CreateAccountUseCase`, `DepositUseCase`, `WithdrawUseCase`, `GetAccountUseCase`, `ListAccountsUseCase`. |
| **D** — Dependency Inversion | Los casos de uso dependen de la **abstracción** `AccountRepository` (definida en `domain`), no de la implementación JPA. `AccountRepositoryImpl` (infraestructura) es quien implementa ese contrato. |

## 3. Estrategia de Testing — la pirámide de pruebas

```
        /\
       /  \      Pocas, lentas, "realistas"
      / E2E\     -> AccountApiIntegrationTest (MockMvc + Spring + H2 real)
     /------\
    / Integr.\   -> AccountRepositoryIntegrationTest (JPA + H2 real)
   /----------\
  /  Slice/Web \ -> AccountControllerWebMvcTest (@WebMvcTest + @MockBean)
 /--------------\
/   Unitarias    \ -> AccountTest, CreateAccountServiceTest, DepositServiceTest,
------------------    WithdrawServiceTest (JUnit 5 + Mockito)
```

### a) Pruebas unitarias puras del dominio — `AccountTest`
- No usan Spring ni Mockito (la entidad no tiene colaboradores externos).
- Verifican las REGLAS DE NEGOCIO: depósitos, retiros, fondos insuficientes,
  montos inválidos, inmutabilidad del estado ante errores.
- Son las más rápidas (milisegundos) y las más numerosas.

### b) Pruebas unitarias de casos de uso con Mockito
`CreateAccountServiceTest`, `DepositServiceTest`, `WithdrawServiceTest`
- Usan `@Mock` y `@ExtendWith(MockitoExtension.class)` para simular el puerto
  `AccountRepository`, sin tocar ninguna base de datos.
- Validan la **orquestación**: ¿se llama a `findById` antes de `save`? ¿se
  evita guardar si la operación de negocio falla? Se usan `verify()`,
  `ArgumentCaptor`, `InOrder` y `when(...).thenReturn(...)`.

### c) Pruebas "slice" del controlador — `AccountControllerWebMvcTest`
- `@WebMvcTest` levanta solo la capa web de Spring (serialización JSON,
  validaciones `@Valid`, manejo de excepciones), con los casos de uso
  reemplazados por `@MockBean`.
- Verifican códigos HTTP correctos (200, 201, 400, 404, 422) y el formato
  de las respuestas, sin la lentitud de un contexto completo.

### d) Pruebas de integración con base de datos real
`AccountRepositoryIntegrationTest`
- `@SpringBootTest` con H2 real en memoria (sin mocks). Verifica que el
  mapeo `Account` <-> `AccountEntity` y las consultas de Spring Data JPA
  funcionan de verdad contra una base de datos.

### e) Pruebas de integración end-to-end — `AccountApiIntegrationTest`
- Contexto completo de Spring Boot + MockMvc, sin ningún mock: petición
  HTTP real -> controlador real -> caso de uso real -> repositorio real ->
  H2 real.
- Validan flujos de negocio completos (crear cuenta, depositar, retirar,
  consultar) tal como ocurrirían en producción.
- Son las menos numerosas (más lentas y costosas de mantener), reservadas
  para los flujos críticos — coherente con la pirámide de testing.

## 4. ¿Por qué separar unitarias de integración?

- **Unitarias**: feedback inmediato durante el desarrollo, aíslan fallos de
  lógica de negocio sin "ruido" de infraestructura. Permiten testear casos
  borde (ej. fondos insuficientes) sin preparar datos en una BD real.
- **Integración**: dan confianza de que los componentes reales (Spring,
  JPA, serialización HTTP) realmente colaboran como se espera. Detectan
  errores de configuración, mapeo o conexión que un mock nunca mostraría.

Ambas son necesarias: las unitarias prueban que la lógica es *correcta*;
las de integración prueban que las piezas están *bien conectadas*.

## 5. Endpoints disponibles

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/accounts` | Crear cuenta `{ "ownerName": "...", "initialBalance": 100.0 }` |
| GET | `/api/accounts` | Listar todas las cuentas |
| GET | `/api/accounts/{id}` | Obtener una cuenta por id |
| POST | `/api/accounts/{id}/deposit` | Depositar `{ "amount": 50.0 }` |
| POST | `/api/accounts/{id}/withdraw` | Retirar `{ "amount": 30.0 }` |
