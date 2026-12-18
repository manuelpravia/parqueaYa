--- 
applyTo: '**/*Test.java' 
description: 'Reglas para las pruebas de ParqueaYa' 
--- 
# Pruebas en ParqueaYa 
- Utilizar JUnit 5 para todas las pruebas unitarias.
- Utilizar AssertJ para realizar aserciones y mantener las pruebas legibles.
- Para comparar montos representados con `BigDecimal`, utilizar `isEqualByComparingTo`  en lugar de `isEqualTo`.
- Seguir el patron Arrange-Act-Assert (AAA) para estructurar las pruebas unitarias.
- Utilizar nombres descriptivos para los métodos de prueba, siguiendo el patrón `given_when_then` para reflejar el escenario que se está probando.
- Evitar pruebas unitarias que dependan de la base de datos o de servicios externos; para ello, utilizar mocks y stubs según sea necesario.
- mantener las pruebas unitarias independientes entre sí, evitando efectos secundarios que puedan afectar otras pruebas.