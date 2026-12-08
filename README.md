# The Parallel: Psychological Horror — Forge 1.20.1

Versión 0.5.0. Mod de terror psicológico para Minecraft Java 1.20.1 con Forge 47.x.

## Compilar sin instalar Gradle en tu PC

1. Sube el contenido de esta carpeta a la raíz de un repositorio de GitHub (incluye `.github`).
2. Abre **Actions** y ejecuta **Build mod** (también se ejecuta en cada `push`).
3. Cuando la ejecución esté verde, descarga el artefacto `theparallel-jar`.
4. Descomprime el artefacto y coloca `theparallel-0.5.0.jar` en `.minecraft/mods`.

La acción instala Java 17 y Gradle 8.1.1 en el runner; no necesitas instalarlos localmente.

## Cambios de esta versión

- **Modelos 3D propios**: Stalker bípedo alto y delgado, Virus encorvado con crecimientos, Tormentor voluminoso con cuernos y placas, Stalker cuadrúpedo de cuatro patas, Segador de desesperación cuadrúpedo, Entidad de influencia flotante y Angustia encorvada.
- **Texturas pixel-art rehechas** en atlas 64x64 para las siete entidades, con paletas inspiradas en las texturas originales y ojos emisivos para Stalker, Tormentor, Stalker cuadrúpedo y Segador.
- **Stalkers**: no aparecen hasta que el jugador tiene un refugio reconocible (techo, paredes y puerta/ventana). Priorizan una posición exterior junto a una ventana, observan durante un tiempo y después empiezan la persecución.
- **Virus**: cuando detecta el refugio, rompe las antorchas normales cercanas de forma permanente, lanza un rugido muy fuerte y provoca temblor/glitch; conserva su infección por contacto visual.
- **Tormentor**: persigue directamente, habla en varias fases y, si el jugador falla el QTE para escapar, inicia una secuencia lenta de presión con daño gradual en vez de un golpe instantáneo. La luz intensa aún puede hacerlo retroceder.
- **Pantalla de primer inicio**: muestra el nombre de la cuenta de Minecraft y la cabeza de su skin. Antes de que pueda aparecer un Stalker, permite elegir Stalker bípedo o cuadrúpedo. No solicita DNI, edad exacta, fotografía personal ni otros datos de identidad.

## Mecánicas existentes que se conservan

- Dimensiones **The Parallel** y **El Umbral**.
- QTE de defensa de casa, escape de agarres y barricadas con tablones.
- Apariciones automáticas bloqueadas en biomas fríos; las entidades colocadas manualmente son más lentas y los QTE son más fáciles allí.
- Cordura, efectos, sonidos privados, director de terror y comandos `/parallel`.

## Texturas y recursos

No se necesita un resource pack externo. Las texturas de las criaturas están dentro de `src/main/resources/assets/theparallel/textures/entity/`.


## Versión 0.5.0 — modelos animados, CRT y detección de micrófono

- **Detección automática del dispositivo de micrófono**: cuando el jugador activa `microphoneHearing = true`, el mod busca automáticamente una entrada compatible (micrófono integrado, USB o auriculares) y empieza a medir el nivel RMS. No requiere elegir el dispositivo manualmente. El micrófono sigue desactivado por defecto y necesita activación explícita; el mod no puede ni debe encenderlo silenciosamente.
- **Privacidad**: el medidor local calcula únicamente el nivel RMS. No guarda, graba ni transmite audio; solo envía un aviso de umbral al servidor. Ajusta `microphoneThreshold` (0.03–0.80) en `config/theparallel-client.toml`.
- **Reacción al ruido**: un Stalker o Tormentor a 24 bloques o menos puede oír un aviso si no tiene línea de visión del jugador. El Stalker inicia la caza; el Tormentor comienza a buscar al jugador.
- **Frases**: se añaden respuestas breves al detectar ruido; el Tormentor conserva sus frases de persecución y agarre.
- **CRT mejorado**: scanlines, máscara vertical sutil, oscurecimiento de bordes, franja de interferencia, aberración cromática discreta y ruido analógico escaso. Se puede desactivar con `crtEffect = false`. Es un overlay HUD optimizado, no un shader GLSL de postprocesado.
- **Animaciones de criaturas**: respiración, balanceo, inclinación de cabeza, asimetría y ciclos de marcha más diferenciados para los modelos bípedos y cuadrúpedos.

La escucha por micrófono es completamente voluntaria: permanece desactivada hasta que el jugador la active en la configuración CLIENT. Al activarla, la selección del dispositivo compatible es automática.

## Versión 0.6.0 — IA con memoria, voces graves y selector de micrófono

- **Persecución más inteligente (no omnisciente)**: Stalker y Tormentor ahora recuerdan la última
  posición en la que de verdad vieron u oyeron al jugador (`HauntEntity.pursue(...)`). Mientras te
  tienen a la vista o te acaban de oír, van directos a ti; en el momento en que te pierden de vista,
  caminan hacia ese último punto conocido y, si al llegar no hay nadie, se rinden y dejan de
  perseguir, en vez de atravesar paredes siguiéndote por arte de magia. Cada criatura también tira
  un "temperamento" propio al aparecer (velocidad ligeramente distinta cada vez), así dos
  apariciones del mismo tipo no se comportan exactamente igual.
- **Frases con variantes + voz grave**: cada línea importante (ventana, inicio de caza, "te he
  encontrado", agarre, ejecución, escapar, defender la casa...) tiene ahora 2-3 variantes en vez de
  una sola frase fija, para que no suene repetitivo. Cada frase se acompaña de un sonido reproducido
  a un tono MUY grave y ligeramente aleatorio (`Fx.grave`, pitch ~0.33-0.45) para simular una voz
  profunda. **Importante**: esto no es una voz real sintetizada (aquí no hay forma de generar audio
  de voz), es un gruñido/rugido vanilla muy pitcheado hacia abajo. Si quieres voces de verdad,
  `director/VoiceLines.java` explica cómo sustituirlo: graba o genera (con cualquier TTS que pases
  luego por un pitch-down) archivos `.ogg`, mételos en
  `assets/theparallel/sounds/voice/<clave>_0.ogg`, etc., regístralos en un `sounds.json` y pásalos a
  `VoiceLines.say(...)` en lugar del sonido vanilla.
- **Popup para elegir el micrófono**: tras elegir el estilo del Stalker en la pantalla de primer
  contacto, se abre automáticamente un segundo popup (`MicrophoneSetupScreen`) con:
  - un botón para activar/desactivar del todo la escucha por micrófono;
  - la lista de dispositivos de entrada que Java ha detectado en tu PC, para elegir cuál usar;
  - "Elegir automáticamente" (deja que el mod escoja el primero compatible, como antes).
  Puedes reabrir este popup en cualquier momento con la tecla **coma (,)** (configurable en Opciones
  de controles, categoría "The Parallel"). Sigue sin grabar ni enviar audio: solo mide el volumen
  localmente y usa el dispositivo elegido.
- **Modelos más currados**: Tormentor y Angustia tienen ahora cuernos curvados de dos segmentos
  (en vez de las orejitas/cuernos planos de antes) y brazos/piernas bastante más largos y finos,
  acercándose más a las fotos que pasaste. El Stalker cuadrúpedo y el Segador de desesperación
  también tienen las patas más largas y separadas para un porte más arácnido.

Nada de esto rompe las mecánicas que ya tenías (QTE, barricadas, dimensiones, director de terror,
cordura): son añadidos sobre tu mismo proyecto.

## Versión 0.6.0 (parte 2) — del plan grande: ajustes de criaturas y micro

He aplicado del documento de planificación 0.6.0 lo que era concreto y realista de hacer ya
mismo. El plan completo (armas, nueva dimensión "The Residential", el jefe Giant Tormentor, diario,
trampas, estructuras...) es un contenido enorme — ahí abajo tienes exactamente qué se ha hecho y
qué queda pendiente, para que no haya sorpresas.

**Hecho en esta versión:**
- **Angustia (rojo)**: ahora drena vida mientras TÚ la miras directamente a ella, y para en el
  instante en que apartas la vista o rompe la línea de visión (antes gritaba y drenaba cordura
  sola, sin depender de tu mirada).
- **Segador de desesperación**: además de cordura baja + oscuridad, ahora también se activa con
  vida baja (≤30%). Gruñe como aviso un momento antes de poder golpearte, para que una muerte suya
  nunca sea un golpe injusto de la nada.
- **Entidad de influencia**: textura recoloreada a blanco limpio (antes era gris verdoso). Mientras
  te observa, ahora también potencia a cualquier Angustia que te esté persiguiendo cerca (le hace
  drenar más rápido): empiezan a funcionar como pareja, tal como pedía el plan.
- **Virus**: si hay un Stalker persiguiéndote cerca, el Virus le "contagia" anomalías extra
  (glitches y temblor de pantalla añadidos), como pedía la interacción entre criaturas del plan.
- **Popup de micrófono ampliado**: ahora tiene un medidor de nivel en vivo (se prueba solo al
  abrir el popup, sin enviar ningún "ping" real a las criaturas), botones +/- de sensibilidad, y
  se mantiene independiente de la pantalla de "primer contacto" (el falso DNI de Stalker sigue
  intacto, tal y como me pediste).

**Pendiente del plan grande (no entra en una sola pasada, hay que ir por partes):**
- Sistema completo de armas (cuerpo a cuerpo, a distancia, especiales).
- Objetos de exploración: linterna, detector de anomalías, grabadora, escáner.
- Nueva dimensión "The Residential" (barrio infinito).
- Jefe "Giant Tormentor" (7 bloques, 4 fases, punto débil en la espalda) y el segundo jefe.
- Diario/bestiario con fichas de entidades y documentos de historia.
- Trampas, mecanismos, estructuras con rareza (laboratorio, búnker, casa abandonada...).
- Máquina de estados completa de patrulla/investigación/descanso para todas las criaturas (hoy
  solo Stalker, Tormentor, Angustia y Segador tienen la persecución "con memoria"; el resto se
  queda con su comportamiento actual).

Dime por cuál de estos bloques quieres que siga y lo construyo por partes — intentar meterlo todo
de golpe en un solo .jar sin poder probarlo es la forma más segura de que algo no encaje.

## Versión 0.6.0 (parte 3) — CRT optimizado y mejorado

El overlay CRT dibujaba una línea de escaneado por cada 3 píxeles de alto y una columna por cada
4 píxeles de ancho con `fill()` individuales: a 1080p eran ~360+480 rectángulos por frame solo
para eso, y en un monitor 4K o ultrawide esa cifra se disparaba, porque el número de llamadas
escalaba con la resolución. Ahora:

- **Número de líneas y columnas fijo** (120 líneas, 160 columnas) sea cual sea la resolución: el
  coste por frame ya no depende del tamaño de la ventana ni del monitor, y de paso la densidad del
  efecto se ve proporcional en pantallas grandes y pequeñas (antes, a más resolución, la rejilla se
  veía más fina de lo previsto).
- **Degradado de bordes suave** (`fillGradient`) en vez de 8 franjas sólidas escalonadas: menos
  llamadas y sin el "banding" visible de antes.
- **Nuevo ajuste `crtIntensity`** (0.0 a 1.5) en `theparallel-client.toml` para subir o bajar la
  fuerza de todo el efecto sin tener que apagarlo del todo.
- **Nuevo ajuste `crtReactsToSanity`**: con cordura baja, la interferencia, el flequillo cromático
  y el ruido se intensifican (la "cinta" empeora cuanto peor estás); se puede desactivar para que
  el CRT se quede siempre igual.

Nota honesta: esto sigue siendo una capa HUD (rectángulos semitransparentes encima de la pantalla),
no un shader GLSL real. Un shader de post-proceso de verdad permitiría curvatura de pantalla y
aberración cromática por píxel mucho más convincentes, pero es algo que no puedo escribir con
garantías aquí sin poder compilarlo ni verlo en juego: un fallo de sintaxis GLSL o un uniform mal
declarado solo se detecta en tiempo de ejecución. Si en algún momento quieres dar ese salto,
dímelo y lo intentamos sabiendo que hará falta que tú me confirmes cómo se ve en juego.

## Versión 0.6.0 (parte 4) — más optimización + IA y efectos más reactivos

**Optimización (menos trabajo repetido en el servidor):**
- Nuevo `HauntRegistry`: una lista en memoria de qué criaturas persiguen a cada jugador,
  actualizada sola cuando aparecen o desaparecen. Antes, el Virus (cada 80 ticks) y la Entidad de
  influencia (cada 30 ticks) escaneaban el mundo entero en un radio de ~30 bloques cada uno por su
  cuenta para saber "¿hay un Stalker/Angustia cerca?"; cada ping de micrófono también escaneaba el
  mundo entero para avisar a las criaturas. Las tres cosas ahora son una simple consulta a una
  lista ya hecha, sin tocar el mundo.
- El chequeo de cordura que ya corría una vez por segundo por jugador (`SanityEvents`) usaba su
  propio escaneo de criaturas cercanas; ahora reutiliza el mismo `HauntRegistry` en vez de lanzar
  otro escaneo aparte, y de paso calcula a qué distancia está la criatura más cercana sin coste
  extra.

**IA:**
- El Segador de desesperación y Angustia ahora también reaccionan al micrófono (antes solo
  Stalker y Tormentor "oían"): un ruido les da tu posición aproximada aunque no puedan verte.

**Efectos:**
- El CRT ahora también se intensifica si tienes una criatura encima aunque tu cordura esté alta
  (antes solo reaccionaba a la cordura): la "cinta" empeora tanto si estás asustado como si
  literalmente tienes algo pegado a ti. Se manda un valor de proximidad del servidor al cliente
  (suavizado, no a saltos) aprovechando el mismo chequeo de cordura de antes, sin tráfico de red
  extra.

Sigue sin ser un shader de verdad (ver la nota de la parte 3): esto es optimizar el camino de datos
existente y hacer que la IA y los efectos usen mejor la información que el mod ya calculaba, no un
cambio de motor de renderizado.

## Versión 0.6.0 (parte 5) — frases pequeñas, IA predictiva y "hablar" con el Tormentor

- **Frases pequeñas durante la caza**: Stalker, Tormentor, Angustia y Segador de desesperación
  ahora sueltan una línea corta de vez en cuando mientras te persiguen activamente (una respiración,
  una palabra suelta, un gruñido) - no cambian nada del juego, son solo ambiente, y no suenan en
  cada intervalo: están pensadas para ser impredecibles, no un metrónomo.
- **IA más compleja: persecución predictiva.** Antes, al perder de vista al jugador, la criatura
  caminaba hacia el último punto exacto donde lo vio. Ahora, mientras SÍ te ve, calcula hacia dónde
  te estás moviendo y guarda un punto un poco por delante de ti en esa dirección - en el instante
  en que te pierde, ya va hacia donde cree que vas a estar, no hacia donde estabas.
- **Puedes hablar con el Tormentor cuando está a punto de rematarte.** Durante su secuencia lenta
  de ejecución (cuando ya te ha agarrado y has fallado el QTE de escape), cualquier cosa que
  escribas en el chat normal de Minecraft cuenta como una súplica: hay un 5% de probabilidad por
  mensaje de que te suelte de verdad (con una línea propia y un poco de cordura recuperada). El
  resto de las veces, a veces no dice nada y a veces responde con una frase corta y despectiva -
  nunca te oculta ni te cambia el mensaje que escribiste, solo escucha.

Nota: el "hablar con ellas" usa el chat normal del juego (no hace falta ningún menú ni tecla nueva);
solo reacciona mientras el Tormentor te tiene en la secuencia de ejecución, no en cualquier momento.
