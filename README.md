# SupermercadoKMeans

Segmentación estratégica de clientes multiformato para una cadena de supermercados en el Perú, usando aprendizaje no supervisado (K-Means) en Java.

**Curso:** Fundamentals Dev (Oracle)
**Lenguaje:** Java 21
**Técnica:** Clustering — Algoritmo K-Means
**Autor:** Gabriel

---

## Tabla de Contenidos

1. [Contexto del negocio](#1-contexto-del-negocio)
2. [Objetivo del proyecto](#2-objetivo-del-proyecto)
3. [Arquitectura y estructura del proyecto](#3-arquitectura-y-estructura-del-proyecto)
4. [Tecnologías utilizadas](#4-tecnologías-utilizadas)
5. [Explicación del pipeline paso a paso](#5-explicación-del-pipeline-paso-a-paso)
6. [Cómo ejecutar el proyecto](#6-cómo-ejecutar-el-proyecto)
7. [Resultados obtenidos](#7-resultados-obtenidos)
8. [Perfilamiento comercial de los clusters](#8-perfilamiento-comercial-de-los-clusters)
9. [Justificación de decisiones técnicas](#9-justificación-de-decisiones-técnicas)
10. [Posibles preguntas en la sustentación](#10-posibles-preguntas-en-la-sustentación)
11. [Mejoras futuras](#11-mejoras-futuras)

---

## 1. Contexto del negocio

Una cadena de supermercados con presencia nacional en el Perú opera bajo tres formatos de tienda:

- **Mercado** — formato de cercanía, compras pequeñas y frecuentes.
- **Supermercado** — formato intermedio.
- **Hipermercado** — formato de gran volumen, compras de aprovisionamiento.

La gerencia comercial necesita **segmentar a sus clientes** para:
- Diseñar campañas de marketing personalizadas por segmento.
- Optimizar la oferta de productos según el formato de tienda.
- Incrementar la retención de clientes.

Como los datos reales de clientes están protegidos por políticas de privacidad, este proyecto trabaja sobre un **dataset sintético** de 5,000 clientes que simula comportamientos de compra realistas.

## 2. Objetivo del proyecto

Construir una solución en Java que:

1. Genere un dataset sintético de clientes con 20 variables de comportamiento.
2. Limpie y transforme los datos (texto → numérico, nulos → 0).
3. Escale las variables numéricas para que sean comparables entre sí.
4. Aplique el algoritmo **K-Means** para agrupar a los clientes en clusters homogéneos.
5. Visualice los clusters en un gráfico de dispersión.
6. Calcule la matriz de centroides y permita nombrar/interpretar comercialmente cada segmento.

## 3. Arquitectura y estructura del proyecto

```
SupermercadoKMeans/
├── data/
│   ├── clientes_supermercado.csv       (dataset generado, 5000 filas x 20 columnas)
│   ├── clientes_clusterizados.csv      (dataset final con columna "cluster")
│   └── scatter_clusters.png            (gráfico de dispersión coloreado por cluster)
│
├── src/main/java/com/senati/supermercado/
│   ├── model/
│   │   └── Cliente.java                (clase modelo: representa a un cliente)
│   │
│   ├── generator/
│   │   └── GeneradorDataset.java       (genera los 5000 clientes sintéticos)
│   │
│   ├── io/
│   │   └── CSVReader.java              (lee y limpia el CSV)
│   │
│   ├── preprocessing/
│   │   ├── LabelEncoder.java           (convierte texto -> número)
│   │   └── StandardScaler.java         (estandariza las variables numéricas)
│   │
│   ├── clustering/
│   │   └── KMeansModel.java            (envuelve el algoritmo K-Means de Smile ML)
│   │
│   ├── visualization/
│   │   └── ScatterPlot.java            (genera el gráfico de dispersión)
│   │
│   ├── report/
│   │   └── ClusterReport.java          (calcula centroides y genera el reporte)
│   │
│   └── Main.java                       (orquesta todo el pipeline de principio a fin)
│
├── pom.xml                             (dependencias Maven)
└── README.md
```

Cada paquete representa una **responsabilidad única** del pipeline (principio de separación de responsabilidades / Single Responsibility Principle), lo cual facilita explicar el proyecto por partes en la sustentación.

## 4. Tecnologías utilizadas

| Tecnología | Uso en el proyecto |
|---|---|
| **Java 21** | Lenguaje principal |
| **Maven** | Gestión de dependencias y build del proyecto |
| **Apache Commons CSV** | Lectura y escritura de archivos CSV |
| **Apache Commons Math** | Utilidades matemáticas de apoyo |
| **Smile ML** (`smile-core`) | Implementación del algoritmo K-Means |
| **JFreeChart** | Generación del gráfico de dispersión (scatter plot) |

## 5. Explicación del pipeline paso a paso

### Paso 1 — Generación del dataset sintético (`GeneradorDataset.java`)

Se generan 5,000 clientes ficticios, cada uno con 20 variables (ver tabla completa en la sección 7). En vez de generar valores completamente aleatorios, el generador construye **3 perfiles de comportamiento base** con correlaciones realistas entre variables (por ejemplo, un cliente con alto `pct_visitas_hiper` tiende a tener `ticket_promedio` más alto), y les agrega variación aleatoria. Esto asegura que el dataset tenga una estructura de segmentos reconocible, tal como ocurriría con datos reales de un negocio.

Se usa una semilla fija (`new Random(42)`) para que el dataset sea **reproducible** — cualquiera que ejecute el proyecto obtiene exactamente los mismos 5,000 clientes.

### Paso 2 — Lectura y limpieza (`CSVReader.java`)

Se lee el CSV generado y se convierte a objetos `Cliente`. Durante la lectura:
- Si un valor numérico viene vacío o no es válido, se reemplaza por `0` en vez de lanzar una excepción (esto cumple con el requerimiento de "limpieza de datos" del enunciado).

### Paso 3 — Codificación de variables categóricas (`LabelEncoder.java`)

K-Means solo puede calcular distancias entre números, no entre texto. La variable `formato_predominante` (MERCADO / SUPERMERCADO / HIPERMERCADO) se convierte a un código numérico mediante un mapa dinámico:

```
MERCADO      -> 0
HIPERMERCADO -> 1
SUPERMERCADO -> 2
```

(El orden de asignación depende de qué categoría aparece primero al recorrer los datos; lo importante es que cada categoría tenga siempre el mismo código dentro de una ejecución.)

### Paso 4 — Escalamiento (`StandardScaler.java`)

Se aplica **estandarización Z-score** sobre todas las variables numéricas:

```
valor_estandarizado = (valor - media) / desviación_estándar
```

Esto es indispensable porque K-Means usa **distancia euclidiana** para agrupar puntos. Sin escalar, una variable como `gasto_total_anual` (rango: cientos a más de 30,000) dominaría completamente el cálculo de distancia frente a una variable como `pct_visitas_hiper` (rango: 0.0 a 1.0), aunque ambas sean igual de relevantes para el negocio. Después de escalar, todas las variables contribuyen de forma comparable al cálculo de similitud entre clientes.

### Paso 5 — Modelado K-Means (`KMeansModel.java`)

Se utiliza la implementación de K-Means de la librería **Smile ML** (`smile.clustering.KMeans`), configurada con un valor de `K` entre 3 y 5 clusters (en este proyecto, `K=3` por defecto, configurable en `Main.java`).

El algoritmo:
1. Ubica `K` centroides iniciales.
2. Asigna cada cliente al centroide más cercano (menor distancia euclidiana).
3. Recalcula cada centroide como el promedio de los clientes asignados a él.
4. Repite los pasos 2-3 hasta que las asignaciones dejan de cambiar (convergencia).

Cada cliente queda con un `clusterId` (0, 1, 2...) asignado en el objeto `Cliente`.

### Paso 6 — Visualización (`ScatterPlot.java`)

Se genera un scatter plot con JFreeChart:
- **Eje X:** `frecuencia_anual`
- **Eje Y:** `gasto_total_anual`
- **Color:** cluster asignado

Los valores usados en el gráfico son los **originales** (sin escalar), porque el objetivo aquí es que los ejes se lean en unidades reales de negocio (soles, número de compras), no en unidades estadísticas abstractas.

### Paso 7 — Perfilamiento (`ClusterReport.java`)

Se calcula la **matriz de centroides en valores originales** (no escalados): el promedio de cada una de las 18 variables numéricas, por cada cluster. Esta matriz es la base para nombrar e interpretar comercialmente cada segmento (ver sección 8).

### Orquestación (`Main.java`)

Une los 7 pasos anteriores en un solo flujo ejecutable, e imprime el reporte final en consola. Al finalizar, exporta `data/clientes_clusterizados.csv` con la columna `cluster` agregada.

## 6. Cómo ejecutar el proyecto

### Requisitos previos
- JDK 21 instalado
- IntelliJ IDEA (o cualquier IDE compatible con Maven)

### Pasos

1. Clonar o descargar el proyecto.
2. Abrir la carpeta `SupermercadoKMeans` en IntelliJ como proyecto Maven.
3. Esperar a que Maven descargue las dependencias (`pom.xml`).
4. Verificar que exista la carpeta `data/` en la raíz del proyecto (si no existe, crearla manualmente).
5. Ejecutar la clase `Main.java` (▶ botón de Run, o `Shift+F10`).
6. Revisar la consola para ver el progreso de cada paso y la matriz de centroides final.
7. Abrir `data/scatter_clusters.png` para ver el gráfico generado.
8. Abrir `data/clientes_clusterizados.csv` para ver el dataset final con la columna `cluster`.

### Para probar con otro valor de K

En `Main.java`, cambiar la constante:
```java
private static final int K = 3; // probar con 4 o 5
```
y volver a ejecutar.

## 7. Resultados obtenidos

### Dataset generado
- **5,000 clientes**, 20 variables cada uno (ver detalle de variables en el enunciado del caso de estudio).

### Distribución de clusters (K=3)

| Cluster | Clientes | % de la muestra |
|---|---|---|
| 0 | 1,700 | 34.0% |
| 1 | 1,652 | 33.0% |
| 2 | 1,648 | 33.0% |

### Matriz de centroides (valores originales, K=3)

| Variable | Cluster 0 | Cluster 1 | Cluster 2 |
|---|---|---|---|
| gasto_total_anual | 3,777.28 | 2,969.47 | 5,003.29 |
| frecuencia_anual | 39.88 | 79.93 | 16.01 |
| recencia_dias | 91.11 | 91.34 | 90.96 |
| ticket_promedio | 94.74 | 37.14 | 312.54 |
| antiguedad_meses | 47.75 | 47.74 | 46.94 |
| pct_visitas_hiper | 0.20 | 0.11 | 0.80 |
| pct_visitas_super | 0.55 | 0.15 | 0.11 |
| pct_visitas_mercado | 0.25 | 0.75 | 0.10 |
| num_ciudades_visitadas | 3.00 | 2.97 | 3.00 |
| pct_gasto_frescos | 0.27 | 0.55 | 0.27 |
| pct_gasto_abarrotes | 0.37 | 0.33 | 0.45 |
| pct_gasto_electro | 0.35 | 0.13 | 0.27 |
| variedad_categorias | 15.62 | 15.31 | 15.53 |
| ticket_maximo | 251.13 | 110.81 | 702.91 |
| pct_compras_descuento | 0.64 | 0.13 | 0.20 |
| pct_gasto_marca_propia | 0.50 | 0.10 | 0.18 |
| pct_transacciones_app | 0.70 | 0.05 | 0.17 |
| pct_compras_fin_semana | 0.45 | 0.33 | 0.70 |

Distorsión total del modelo (K=3): **38,367.99** (suma de distancias al cuadrado entre cada cliente y el centroide de su cluster, en escala estandarizada — sirve para comparar contra K=4 y K=5).

## 8. Perfilamiento comercial de los clusters

### 🟦 Cluster 0 — "Cazador de Ofertas Omnicanal" (34.0%)

**Variables distintivas:** `pct_compras_descuento` = 0.64, `pct_gasto_marca_propia` = 0.50, `pct_transacciones_app` = 0.70 (las tres más altas de los 3 clusters).

**Interpretación:** cliente con formato de compra mixto (55% Súper, 25% Mercado, 20% Hiper), altamente sensible al precio y digitalizado. No es fiel a un solo formato de tienda; va donde encuentra la mejor oferta.

**Estrategia comercial sugerida:** notificaciones push de descuentos vía app/web, cupones digitales personalizados, promoción activa de marcas propias (mayor margen para la empresa).

### 🟩 Cluster 1 — "Cliente de Cercanía / Mercado de Barrio" (33.0%)

**Variables distintivas:** `pct_visitas_mercado` = 0.75, `frecuencia_anual` = 79.93 (la más alta), `ticket_promedio` = 37.14 (el más bajo).

**Interpretación:** cliente fiel al formato Mercado, con compras pequeñas y muy frecuentes (casi 80 veces al año), predominantemente de productos frescos (`pct_gasto_frescos` = 0.55). Bajo uso de canales digitales (`pct_transacciones_app` = 0.05) y poca sensibilidad a descuentos (0.13).

**Estrategia comercial sugerida:** programas de fidelización basados en frecuencia (ej. "compra 10, la 11 gratis" en productos frescos); no priorizar inversión digital en este segmento, ya que su canal es predominantemente físico.

### 🟥 Cluster 2 — "Aprovisionador de Hipermercado" (33.0%)

**Variables distintivas:** `pct_visitas_hiper` = 0.80 (la más alta), `gasto_total_anual` = 5,003.29 (el más alto), `ticket_promedio` = 312.54 y `ticket_maximo` = 702.91 (los más altos), `pct_compras_fin_semana` = 0.70.

**Interpretación:** cliente de mayor valor por transacción. Realiza compras grandes y espaciadas (16 veces al año), típicas de un aprovisionamiento mensual o quincenal, concentradas los fines de semana.

**Estrategia comercial sugerida:** promociones por volumen de compra, tarjeta de crédito propia de la tienda con cashback, combos de canasta familiar. Es el segmento de mayor valor económico por cliente.

## 9. Justificación de decisiones técnicas

**¿Por qué escalar los datos antes de aplicar K-Means?**
K-Means agrupa puntos según su distancia euclidiana. Si las variables numéricas tienen escalas muy distintas (por ejemplo, `gasto_total_anual` en miles de soles vs. `pct_visitas_hiper` entre 0 y 1), la variable con números más grandes domina el cálculo de distancia, distorsionando los clusters resultantes. La estandarización Z-score iguala el peso de todas las variables.

**¿Por qué K=3 y no otro valor?**
El enunciado permite un rango de 3 a 5. Se eligió 3 como punto de partida porque produjo una distribución balanceada de clientes (33-34% cada cluster) y perfiles comercialmente distinguibles y accionables. Se recomienda comparar la distorsión de K=3, K=4 y K=5 (método del codo) para justificar la elección final en la sustentación — a menor distorsión, mejor ajuste, pero un K demasiado alto puede generar segmentos poco interpretables o redundantes para el negocio.

**¿Por qué generar datos sintéticos con perfiles base en vez de aleatorios puros?**
Los datos reales de clientes están protegidos por políticas de privacidad, así que el generador simula un comportamiento realista: 3 perfiles de compra con correlaciones entre variables (ej. alto gasto + alta frecuencia en Hipermercado), más ruido aleatorio. Esto permite validar que el pipeline de clustering efectivamente recupera una estructura de segmentos con sentido de negocio, y no solo agrupa ruido.

**¿Por qué Smile ML y no implementar K-Means desde cero?**
El enunciado permite usar "librerías nativas de aprendizaje automático". Smile es una librería de ML madura y ampliamente usada en el ecosistema Java/JVM, lo cual permite enfocar el esfuerzo del proyecto en el pipeline completo (generación, limpieza, escalamiento, interpretación) en vez de reimplementar el algoritmo.

## 10. Posibles preguntas en la sustentación

**¿Qué pasa si no escalas los datos? ¿Puedes demostrarlo?**
Sí — se puede comentar temporalmente la llamada a `StandardScaler` en `Main.java` y volver a correr el pipeline. Los clusters resultantes tenderán a agruparse casi exclusivamente según `gasto_total_anual` (la variable de mayor magnitud), ignorando las variables porcentuales.

**¿Cómo decidiste el número de variables usadas para el clustering?**
Se usaron las 18 variables numéricas más la variable categórica codificada (`formato_predominante`), es decir, las 19 variables — se excluye únicamente `id_cliente`, que es un identificador sin valor predictivo.

**¿Qué significa la "distorsión" que imprime el modelo?**
Es la suma de las distancias al cuadrado entre cada cliente y el centroide de su cluster asignado (en escala estandarizada). Es una medida de qué tan compactos son los clusters — menor distorsión indica clusters más homogéneos internamente.

**¿Por qué el mapa de códigos de `formato_predominante` no siempre asigna los mismos números?**
El `LabelEncoder` asigna códigos en el orden en que encuentra cada categoría por primera vez al recorrer los datos, no en un orden alfabético fijo. Esto no afecta el resultado del clustering (el modelo trata los códigos como valores numéricos escalados, no como categorías ordinales con significado), pero es importante documentarlo para no confundir el número de código con una jerarquía de formato.

## 11. Mejoras futuras

- Implementar el **método del codo** (elbow method) de forma automatizada, graficando la distorsión para K=2 hasta K=8, y así justificar el K óptimo con evidencia visual.
- Calcular el **coeficiente de silueta** (silhouette score) para evaluar qué tan bien separados están los clusters, además de la distorsión.
- Probar **one-hot encoding** en vez de label encoding para `formato_predominante`, ya que al ser una variable categórica sin orden natural, el label encoding introduce una relación ordinal artificial entre los códigos (aunque en la práctica, con escalamiento posterior, el impacto suele ser menor).
- Agregar pruebas unitarias (JUnit) para `StandardScaler`, `LabelEncoder` y `CSVReader`.
