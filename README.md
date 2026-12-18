# EncantamientosInfinitos

**Sistema de niveles:** cada objeto cuenta sus acciones. Al completar las acciones de su nivel sube de nivel y
recibe un encantamiento aleatorio. El primer nivel pide 5 acciones (5 bloques con un pico) y cada nivel pide 2 más
(configurable). El progreso se guarda en `progreso.yml`; el nivel queda escrito en el objeto ("✦ Nivel N").

**Kit inicial:** quien entra por primera vez al mundo recibe pico, hacha, pala y espada de madera y armadura completa de cuero.
Esos objetos mejoran de material al subir de nivel (madera → piedra → hierro → diamante → netherita; cuero → malla → hierro →
diamante → netherita) conservando sus encantamientos y reparándose. Los niveles de cada mejora se configuran desde la ventana.
`/encantamientos kit [jugador]` entrega el kit a mano.

`/encantamientos` abre la ventana de control: iniciar/detener, mensajes, sonido, maldiciones, conflictos,
creativo, acciones base y extra por nivel, y activar o desactivar grupos de objetos.

Plugin para **Paper 26.3**. Cada vez que un jugador usa una herramienta o una armadura para lo que está hecha,
el objeto suma una acción; al completar su nivel gana un encantamiento aleatorio de los que le son aplicables.
Si ya lo tiene, sube un nivel.
No usa el límite de nivel de vanilla (el máximo real es 255, el límite del propio juego).

| Objeto | Se encanta cuando... |
|---|---|
| Pico, hacha, pala, azada, tijeras | rompes un bloque para el que sirven |
| Azada, hacha, pala | aras, pelas un tronco o haces un camino |
| Espada, hacha, maza, lanza, tridente | golpeas a una criatura |
| Arco, ballesta | disparas |
| Tridente | lo lanzas |
| Caña de pescar | pescas algo |
| Tijeras | esquilas |
| Mechero | enciendes fuego |
| Escudo | bloqueas un golpe |
| Armadura y élitros | recibes daño que la armadura afecta |

Ajustes en `plugins/EncantamientosInfinitos/config.yml`: nivel máximo, maldiciones, conflictos, modo creativo,
mensajes, pausa de la armadura y lista de encantamientos desactivados.

Comando (OP): `/encantamientos [estado|activar|desactivar|recargar]`. Alias `/ench`.
Permiso `encantamientos.usar` (por defecto todos): quien no lo tenga no recibe la mecánica.

## Compilar

JDK 25: `gradle build`. El `.jar` queda en `build/libs/`.
O sube el contenido de la carpeta a GitHub y usa el flujo `.github/workflows/build.yml`.
