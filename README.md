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

## Controles
- **R** (la de Cobblemon, se cambia en Controles): con el menú de batalla abierto, pasa a órbita; otra vez, vuelve.
- En órbita: ratón gira, rueda acerca, WASD/Espacio/Shift desplazan. El jugador no se mueve.
- Capturar, Huir y Esc devuelven la cámara normal. Con una Poké Ball en la mano también.
- "Activar/desactivar cámara cinematográfica": sin tecla asignada.

## Qué verificar contra tu versión de Cobblemon (leído de la 1.6.0; sin confirmar en 1.8.4)
| Archivo | Depende de |
|---|---|
| CobblemonAdapter | `CobblemonClient.battle`, `ClientBattle.side1/side2/minimised/spectating/isPvW`, `PokemonEntity.battleId/SPECIES`, `PokeBallItem` |
| BattleGUIMixin | `BattleGUI.charTyped`, nombre de la clase `BattleGUI` |
| PartySendBindingMixin | `PartySendBinding.onRelease`, `setWasDown` |

No usa paquetes de red.

## Pruebas manuales
1. **Batalla salvaje:** plano frontal del rival (~1.2 s), corte seco detrás de tu Pokémon. R no hace nada durante la intro.
2. **Captura:** Capturar, vuelve la primera persona, lanza la ball; tras sacudidas o escape, R reabre el menú.
3. **Alternar R:** menú → órbita → menú, diez veces. El jugador no debe moverse en órbita.
4. **Huir:** Huir, aléjate caminando; al terminar, cámara y movimiento normales.
5. **Cambiar:** la cámara sigue al nuevo Pokémon (cámara normal mientras no exista la entidad).
6. **Entrenador/PvP**, con `cutInTrainerBattles` en true y false.
7. **Espacios cerrados:** cueva o casa, sin ver a través de muros.
8. Morir o desconectarte en batalla y comprobar que la cámara se restablece.
