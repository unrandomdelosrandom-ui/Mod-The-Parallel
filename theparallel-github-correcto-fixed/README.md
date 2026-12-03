# The Parallel: Psychological Horror (Forge 1.20.1)

Mod fan de terror psicológico inspirado en la serie "The Parallel" de LCrandom. No afiliado al creador original.

## Conseguir el .jar (sin instalar nada: GitHub Actions)
1. Sube esta carpeta a un repositorio nuevo de GitHub (privado vale).
2. Pestaña **Actions** -> "Build mod" -> espera ~5 min -> descarga el artefacto `theparallel-jar` (dentro va el .jar).
Con tu PC: instala JDK 17 + Gradle 8.1.1 y haz doble clic en `construir.bat`; el .jar queda en `build/libs/`.

## Compilar (alternativa con el wrapper del MDK)
1. Descarga el MDK de Forge 1.20.1-47.3.0 (files.minecraftforge.net) y copia `gradlew`, `gradlew.bat` y la carpeta `gradle/` a esta carpeta (yo no puedo incluir el wrapper).
2. Java 17. Ejecuta `./gradlew build` -> el .jar sale en `build/libs/`.
3. Para probar: `./gradlew runClient` o abre la carpeta en IntelliJ ("Import Gradle project").

## Qué hace
- **Dimensiones**: `The Parallel` (espejo oscuro del mundo) y `El Umbral` (bioma Deep Dark, sin cielo). Entra en la primera con `/parallel enter` y en la segunda con `/parallel enter threshold`; `/parallel exit` te devuelve al lugar de origen.
- **QTE de defensa**: si una entidad física se acerca cuando estás bajo techo, aparece una secuencia de teclas A/D/W/S para impedir que entre. Si te alcanza, hay otro QTE para escapar del agarre.
- **Puertas atrancables**: fabrica `Lote de tablones` con 3 tablones de roble y úsalo sobre una puerta. Completa el QTE para sustituirla por una barricada sólida; al romperla se restaura la puerta.
- **Biomas fríos**: las apariciones automáticas se bloquean en biomas con temperatura base <= 0,25. Las entidades colocadas manualmente allí se mueven más despacio y los QTE usan secuencias más cortas y más tiempo.
- **Cordura (0-100)**: baja en oscuridad, cuevas, de noche, cerca de entidades o en la Parallel; sube con luz, compañía, dormir y Pastillas sedantes. Tiene 4 niveles de terror.
- **Director de terror**: cada segundo decide si pasa algo según tu cordura: sonidos lejanos, pasos a tu espalda, puertas que se abren solas, antorchas que parpadean o se apagan (solo para ti), chat falso, "X joined the game", calabaza que te mira, glitches de pantalla.
- **Entidades privadas** (solo las ve y las sufre el jugador objetivo, no se guardan en el mundo):
  - **Bipedal Stalker**: observador (desaparece si le sostienes la mirada o te acercas) o cazador tipo "ángel" (solo se mueve cuando NO lo miras).
  - **Tormentor**: te persigue, algo más rápido que correr. Contrajuego: luz intensa 3 s, o golpearlo (se teletransporta).
  - **Quadrupedal Stalker**: como el cazador, pero mucho más rápido cuando no lo miras.
  - **Entity of Influence**: inmóvil a lo lejos; si la miras drena cordura y te manda mensajes/sonidos falsos.
  - **Despair Culler**: solo se acerca si tu cordura es baja Y estás a oscuras; la luz lo frena.
  - **Anguish**: lento e implacable, grita cada pocos segundos (temblor + cordura) mientras se acerca.
  - **Virus**: si cruzas la mirada ~1.5 s te infecta (efecto Infección: glitches + cordura baja).
- **Colapso**: con cordura ~0 te arrastra a **The Parallel**, un espejo del overworld (mismo terreno, noche eterna, bosque oscuro). Vuelves solo tras un rato.
- Efectos de cliente: viñeta, niebla, tinte rojo, temblor de cámara, latidos, glitch, jumpscare, apagón.

## Comandos (OP)
`/parallel sanity <0-100>` · `/parallel get` · `/parallel event <nombre>` · `/parallel summon <stalker|stalker_hunt|quadrupedal_stalker|tormentor|virus|entity_of_influence|despair_culler|anguish>` · `/parallel enter` · `/parallel enter threshold` · `/parallel exit`

Las entidades también salen con sus huevos del creativo (pestaña "The Parallel").

## Texturas
Las nuevas barricadas reutilizan la textura vanilla de tablones de roble; no necesitan PNG externo. Las dimensiones tampoco necesitan recursos gráficos adicionales.

Las entidades usan el modelo de jugador vanilla, así que **cualquier skin 64x64 de Minecraft** vale. Sustituye:
`textures/entity/<nombre>.png` (stalker, quadrupedal_stalker, virus, tormentor, entity_of_influence, despair_culler, anguish) y los ojos brillantes `<nombre>_eyes.png`.
Las actuales están hechas recortando la cara de tus fotos sobre un cuerpo de color: son aproximadas, no modelos reales. Si quieres modelos 3D propios (no humanoides), hará falta GeckoLib/Blockbench.

## Config
`config/theparallel-common.toml` (frecuencia de eventos, drenaje de cordura, multiplicador de daño -> 0 = solo asustan, colapso on/off, fake chat/blocks, segundos en la Parallel) y `theparallel-client.toml` (HUD de cordura para depurar, temblor, destellos -> `flashingEffects=false` para fotosensibilidad).

## Sonidos propios
Ahora usa sonidos vanilla con el tono modificado. Para sonidos custom: añade `.ogg` en `assets/theparallel/sounds/` y un `sounds.json`.
