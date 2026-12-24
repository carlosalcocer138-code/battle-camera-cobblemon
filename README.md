# Cobblemon Cinematic Battle Camera

Addon cliente para Fabric 1.21.1 y Java 21.

**Estado:** sin compilar contra Minecraft/Cobblemon ni probado en juego. Solo `BattleCameraStateMachine`
y `CameraMath` se han compilado y probado.

## Compilar
1. Copia tu `Cobblemon-fabric-*.jar` en `libs/`.
2. Con Gradle 8.12 o posterior: `gradle wrapper --gradle-version 8.12` y luego `./gradlew build`.
3. El mod queda en `build/libs/`. Necesita Fabric API, Fabric Language Kotlin y Cobblemon.

Prueba del núcleo, sin Gradle:
`javac -d /tmp/cbc src/main/java/dev/cbc/{BattleCameraStateMachine,CameraMath}.java src/test/java/CoreCheck.java && java -cp /tmp/cbc CoreCheck`

## Cámara
Plano frontal de tu Pokémon, corte seco, vista amplia desde detrás.

- **R, Capturar, Huir, Esc:** el mod cede la cámara. No toca movimiento, vuelo ni HUD.
- R otra vez (reabrir el menú) devuelve la vista amplia.
- "Activar/desactivar cámara cinematográfica": sin tecla asignada.

## Qué verificar contra tu versión de Cobblemon
`CobblemonAdapter` es lo único que usa Cobblemon: `CobblemonClient.battle`,
`ClientBattle.side1/side2/minimised/spectating/isPvW`, `PokemonEntity.battleId/SPECIES`.

No usa paquetes de red.

## Pruebas manuales
1. Batalla salvaje: plano de tu Pokémon (~1.2 s), corte a la vista amplia.
2. R durante la intro (con el menú ya visible) y después: cámara normal, sin volar. R otra vez: vista amplia.
3. Capturar: apuntar y lanzar la ball con normalidad.
4. Huir: alejarte caminando.
5. Cambiar y debilitar: la cámara mantiene el encuadre hasta que sale el nuevo Pokémon.
6. Cueva o casa: sin ver a través de muros.
7. Fin de batalla: cámara normal.
