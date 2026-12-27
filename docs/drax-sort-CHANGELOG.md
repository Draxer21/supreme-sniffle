# Changelog — Drax Sort

Formato de versión: `MAYOR.MENOR.PARCHE+mcVERSIÓN`.

## 1.5.0+mc26.2
- Buscador con filtros: `@mod` (por mod), `#tag` (por tag, con alias en español como `#minerales`, `#lingotes`, `#troncos`), `$encantamiento` (`$` solo = cualquier cosa encantada, incluye libros), `-` para excluir, varias palabras = todas a la vez, `|` = alternativas. Funcionan también al buscar en cofres cercanos (Enter).
- Al pasar el mouse por el buscador sale la ayuda.

## 1.4.0+mc26.2
- En **máquinas** (FactoriaCraft, hornos, mesas de trabajo y cualquier pantalla que no sea un cofre) los botones ya no van al costado: quedan en **una fila encima del panel**, a la derecha del buscador, sin tapar casillas ni los paneles de otros mods. Ahí no aparece el ⇅ de la máquina, para no desordenar sus casillas de entrada y salida.

## 1.3.0+mc26.2
- Nuevo: **rellenar desde cofres cercanos** (tecla R o botón ⇧): completa las pilas de la barra rápida y la mano secundaria.
- Nuevo: **reabastecer la mano**: al gastar el último bloque o romperse la herramienta, se trae otra igual del inventario.
- Nuevo: **rueda del mouse** sobre un slot para mandar/traer pilas, y **Shift + arrastrar** para mover varias.
- Nuevo: **plantilla del inventario** (botón ▣): al ordenar, cada ítem vuelve a su slot guardado.
- Protocolo de red versión 5: cliente y servidor deben tener la 1.3.0.

## 1.2.1+mc26.2
- En el inventario del jugador (tecla E), los botones ⇅ ⇩ ◆ ≡ ahora van **dentro del panel**, en fila a la derecha del libro de recetas, en vez de al costado (así no chocan con los efectos de poción). En cofres y demás siguen al costado.

## 1.2.0+mc26.2
- Nuevo: **buscar en cofres cercanos**: Enter en la barra de búsqueda revisa los contenedores a 16 bloques y hace brillar en dorado los que tienen el ítem (10 s).
- Protocolo de red actualizado (versión 3): cliente y servidor deben tener la 1.2.0.

## 1.1.0+mc26.2
- Nuevo: **depositar en cofres cercanos** (tecla Z o botón ⇩): guarda cada ítem en los contenedores a 8 bloques que ya lo tienen.
- Nuevo: **buscador** sobre cualquier inventario: resalta los slots que coinciden.
- Nuevo: **slots bloqueados** con Alt + clic: no se ordenan, no se depositan, no se mueven con Shift + clic ni se tiran con Q.

## 1.0.0+mc26.2
- Primera versión: ordenar contenedores e inventario (sin barra rápida) por categoría, nombre o cantidad, en filas o columnas; botones al costado de la pantalla y clic central; junta pilas incompletas.
