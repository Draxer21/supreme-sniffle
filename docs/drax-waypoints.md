# Drax Waypoints

Mod para **Minecraft 26.2 + NeoForge**, **solo del cliente**: funciona en cualquier servidor aunque el servidor no lo tenga.

## Brújula en pantalla
Arriba de la pantalla hay una **brújula** con N, NE, E… (el norte en rojo) y tus **puntos de ruta** como cuadraditos de color. Cuando miras hacia uno, aparece su **nombre y distancia**. Debajo: tus **coordenadas**, hacia dónde miras y el **bioma**.
**H** la muestra u oculta.

## Puntos de ruta
- **B**: guarda un punto donde estás ("Punto 1", "Punto 2"…).
- **N**: abre la lista. Ahí puedes **renombrar** (escribe sobre el nombre), cambiar el **color** (●), **ocultar** (◉/○), **borrar** (✖) o crear uno nuevo donde estás.
- Sobre cada punto a menos de 160 bloques sale una **columna de luz** de su color, visible de lejos.
- Al **morir** se guarda solo un punto **"Muerte"** (siempre el de la última muerte).
- Cada mundo y cada servidor tiene su propia lista, guardada en `config/drax_waypoints/`.
- Los puntos de otra dimensión no salen en la brújula (en la lista dice en qué dimensión están).

## Teletransporte (el servidor también necesita el mod)
### Perla de ruta
Receta sin forma: **perla de ender + lingote de oro + fragmento de amatista** → 2 perlas.
Clic derecho con la perla (o **N**) abre la lista: el botón **➜** de cada punto te lleva allá.
- Cuesta **1 perla** y **1 nivel por cada 1000 bloques** (mínimo 1, máximo 5).
- A **otra dimensión**: 5 niveles.
- En creativo es gratis. Hay 5 segundos de espera entre viajes.
- Si el punto quedó tapado, te deja en el lugar seguro más cercano (arriba o abajo).

### Portal de ruta
Receta:
```
O = oro      E = ojo de ender
B = obsidiana C = brújula
 O E O
 B C B
 B B B
```
Cada portal que colocas entra a la **red del mundo** (compartida con todos los jugadores). Clic derecho en un portal: eliges el destino y viajas **gratis**, incluso a otra dimensión. Arriba de la pantalla puedes **renombrar** el portal (o ponerle nombre con un yunque antes de colocarlo). El botón **✚** guarda ese portal como punto de ruta. Si rompes un portal, sale de la red.

Las teclas se cambian en Controles.

## Compilar
Con JDK 25, en esta carpeta: `gradlew.bat build`. El `.jar` queda en `build\libs\drax_waypoints-1.1.0+mc26.2.jar`.
