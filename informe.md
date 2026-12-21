# Mis gastos — Informe del final

**Materia:** Aplicaciones Móviles
**Comisión:** ACN4BV
**Institución:** Escuela Da Vinci
**Alumno:** Ilya Belunik
**Docente:** Sergio Medina
**Repositorio:** https://github.com/ilyabelunikdavinci/final-am-acn4bv-belunik

---

## 1. Descripción de la aplicación

*Mis gastos* es una aplicación Android (Java) para registrar los gastos del día a día y ver en qué categorías se va el dinero. Cada usuario inicia sesión con su e-mail y contraseña, y sus gastos se guardan en la nube (Firebase Firestore), separados de los de otros usuarios.

La idea surge de una necesidad real: antes registraba los gastos pasando los tickets de papel a una planilla de Excel. La app es el primer paso hacia una herramienta que permita controlar el presupuesto y saber dónde se puede ahorrar.

**Funcionalidades principales**

- Registro e inicio de sesión con Firebase Authentication; la sesión se mantiene abierta.
- Carga de gastos con descripción, monto (formato argentino, por ejemplo `1.500,50`), categoría y comentario opcional.
- Gastos guardados en Firestore en `usuarios/{uid}/gastos`: cada usuario ve solo los suyos (reglas de seguridad).
- Pantalla de detalle para editar o eliminar un gasto (con confirmación).
- Resumen por categoría con porcentaje, ícono y barra de progreso.
- Total del mes también en dólares, con la cotización obtenida de internet (Retrofit + dolarapi.com).
- Avatar del usuario cargado desde una URL (Glide).

## 2. Tecnologías y conceptos aplicados

| Tema | Dónde se aplica |
|---|---|
| Varias pantallas y navegación con `Intent` | Login → Principal → Detalle / Resumen |
| `ConstraintLayout` con constraints reales | Las cuatro pantallas (encabezado, contenido y botones) |
| `LinearLayout` vertical y horizontal | Lista de movimientos, fila "Categoría: [spinner] ARS", filas del resumen |
| `Button`, `TextView`, `EditText`, `Spinner`, `ImageView`, `ProgressBar` | Todas las pantallas |
| Contenido dinámico y `ScrollView` | Lista de movimientos y resumen creados desde Java |
| Pasaje de datos entre activities | Principal → Resumen (extras con claves constantes); Principal ⇄ Detalle (objeto `Gasto` Parcelable, ida y vuelta con `ActivityResultLauncher` y `setResult`) |
| Firebase Authentication | Registro, inicio de sesión, sesión persistente, cierre de sesión |
| Firebase Firestore | Colección `usuarios/{uid}/gastos`: agregar, leer, actualizar y eliminar |
| Contenido desde URL con biblioteca | Retrofit + Gson: cotización del dólar (`https://dolarapi.com/v1/dolares/oficial`) |
| Imágenes desde URL | Glide: avatar del usuario (`ui-avatars.com`) |
| Toasts | Confirmaciones y errores |
| Recursos | `strings.xml` (con parámetros), `dimens.xml`, `colors.xml` (paleta propia aplicada en el tema) |
| Clases propias | `Gasto` (modelo, Parcelable), `Cotizacion` (respuesta de la API), `DolarApi` (interfaz Retrofit) |
| Conventional Commits | Todos los commits del final |

## 3. Pantallas: mock y flujo de uso

### 3.1 Inicio de sesión (`LoginActivity`)

![Login](Capturas/final-01-login.png)

**Flujo de uso**

1. Es la primera pantalla de la app. Si el usuario ya había iniciado sesión, pasa directo a la pantalla principal.
2. El usuario escribe su e-mail y contraseña.
3. **Ingresar**: inicia sesión con Firebase Authentication. Si los datos son correctos, muestra "Bienvenido" y abre la pantalla principal; si no, muestra el error.
4. **Registrarse**: crea una cuenta nueva (la contraseña debe tener al menos 6 caracteres) y entra a la app.
5. Si falta algún campo, se marca con un error en el propio campo.

### 3.2 Pantalla principal (`MainActivity`)

![Pantalla principal](Capturas/final-02-principal.png)

**Flujo de uso**

1. Al abrir, se cargan desde Firestore los gastos del usuario, ordenados por fecha, y se muestra el total del mes. Arriba a la derecha aparece el avatar del usuario (Glide).
2. El usuario completa descripción y monto, y elige una categoría. Si elige **Otros**, aparece el campo de comentario (los botones se reacomodan solos gracias a las constraints).

   ![Categoría Otros](Capturas/final-03-otros.png)

3. **Agregar gasto**: valida los datos, guarda el gasto en Firestore y, cuando se confirma, lo agrega a la lista y actualiza el total.
4. Al **tocar un gasto** de la lista se abre su pantalla de detalle.
5. **Ver resumen por categoría**: abre el resumen.
6. **Cerrar sesión**: cierra la sesión y vuelve al login.

### 3.3 Detalle del gasto (`DetalleActivity`)

![Detalle](Capturas/final-04-detalle.png)

**Flujo de uso**

1. Recibe el gasto tocado en la pantalla principal (objeto `Gasto` Parcelable) y completa los campos.
2. **Guardar cambios**: valida y actualiza el documento en Firestore. Devuelve `RESULT_OK` a la pantalla principal, que recarga la lista.
3. **Eliminar gasto**: pide confirmación y elimina el documento en Firestore. También devuelve `RESULT_OK`.

   ![Confirmación de eliminar](Capturas/final-05-eliminar.png)

4. **Volver**: cierra la pantalla sin cambios.

### 3.4 Resumen por categoría (`ResumenActivity`)

![Resumen](Capturas/final-06-resumen.png)

**Flujo de uso**

1. Recibe desde la pantalla principal las categorías, los montos y el total.
2. Muestra el total del mes y, debajo, el equivalente en dólares con la cotización oficial obtenida con Retrofit. Si no hay conexión, muestra un mensaje.
3. Agrupa los gastos por categoría y muestra, para cada una, su ícono, el porcentaje del total, el monto y una barra.
4. Si todavía no hay gastos, muestra "Todavía no hay gastos cargados".
5. **Volver**: regresa a la pantalla principal.

### 3.5 Datos en Firestore

![Firestore](Capturas/final-07-firestore.png)

Cada gasto es un documento en `usuarios/{uid}/gastos` con los campos `categoria`, `descripcion`, `comentario`, `monto` y `fecha`. Las reglas de seguridad permiten leer y escribir solo si el `uid` de la ruta coincide con el del usuario autenticado:

```
match /usuarios/{uid}/{document=**} {
  allow read, write: if request.auth != null && request.auth.uid == uid;
}
```

## 4. Correcciones realizadas según la devolución del Parcial 2

| # | Devolución | Qué se hizo |
|---|---|---|
| 1 | Textos en `strings.xml` | Todos los títulos, hints, botones, errores, Toasts y el estado vacío están en `strings.xml`. Los mensajes armados usan parámetros (`%1$s (%2$d%%)`, `Error: %1$s`, etc.). |
| 2 | `dimens.xml` | Se creó `dimens.xml` y se reemplazaron los dp/sp de los layouts. En Java, `setPadding`, `setTextSize` y el tamaño de los íconos usan `getDimensionPixelSize` / `getDimension`. |
| 3 | Paleta propia | Paleta verde/ámbar en `colors.xml`, aplicada en el tema `Theme.MisGastos`. |
| 4 | ConstraintLayout | Las cuatro pantallas ubican encabezado, contenido y botones con constraints (sin `LinearLayout` envolvente). |
| 5 | Clase `Gasto` | Clase modelo `Gasto`, Parcelable, que se pasa a la pantalla de detalle. |
| 6 | Claves de Extras | Constantes `EXTRA_CATEGORIAS`, `EXTRA_MONTOS`, `EXTRA_TOTAL` y `EXTRA_GASTO`. |
| 7 | Editar y borrar | Pantalla de detalle que edita o elimina en Firestore y devuelve el resultado a la principal. |
| 8 | Contenido desde URL | Retrofit + Gson: cotización del dólar para mostrar el total en USD. |
| 9 | Imágenes desde URL | Glide: avatar del usuario. |
| 10 | Authentication + Firestore | Login/registro y gastos guardados por usuario. |
| 11 | No comparar texto de categorías | Se usa la posición en el `string-array` (`POSICION_OTROS`) y un arreglo de íconos en el mismo orden. |
| 12 | Separador de miles | El monto se lee con `NumberFormat` y `Locale` es-AR (`1.000,50`). |
| 13 | Idioma de comentarios | Todos los comentarios están en español. |
| 14 | Conventional Commits | Todos los commits usan `feat:`, `fix:`, `refactor:`, `style:`, `build:`, `docs:`. |
| 15 | Commits chicos | Un commit por cambio, repartidos a lo largo del desarrollo. |

## 5. Posibles mejoras

- Límite de gasto por categoría con aviso al acercarse.
- Registro de ingresos y porcentaje de ahorro mensual.
- Comparación entre meses para detectar dónde se puede ahorrar.
- Otras cotizaciones (dólar blue, cripto) y conversión a otras monedas.
