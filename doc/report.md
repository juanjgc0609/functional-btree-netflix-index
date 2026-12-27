# Informe experimental — Árbol B inmutable

Contexto del experimento y objetivo del informe. Se evaluaron dos instancias de un B-tree inmutable implementado en Scala: una indexada con una clave numérica (función de hashing tipo Knuth multiplicativa) y otra indexada con claves textuales transformadas a números mediante polynomial rolling hash. Las mediciones entregadas corresponden a tiempos de inserción (total para poblar con `n` registros) y tiempos de búsqueda (latencia por búsqueda reportada) para tamaños de muestra `n = 500, 1000, 2000, 4000, 8000`. Todas las entradas registran altura final `height = 1`.

### Datos crudos

| size | index_type | insertion_ms | search_ms | height |
| ---: | :--------: | -----------: | --------: | :----: |
|  500 |   numeric  |     101.4033 |   11.1448 |    1   |
|  500 |   textual  |      28.1271 |    4.7238 |    1   |
| 1000 |   numeric  |      16.4104 |    7.1149 |    1   |
| 1000 |   textual  |      13.5829 |    7.2889 |    1   |
| 2000 |   numeric  |      42.6521 |   15.4036 |    1   |
| 2000 |   textual  |      36.2440 |   10.2184 |    1   |
| 4000 |   numeric  |     122.5585 |   26.2151 |    1   |
| 4000 |   textual  |     119.3338 |   35.7123 |    1   |
| 8000 |   numeric  |     482.7381 |   81.5188 |    1   |
| 8000 |   textual  |     531.4878 |   73.5805 |    1   |

### Métricas derivadas y normalizaciones

Se usan las siguientes definiciones matemáticas para comparar con la complejidad teórica:  
$\text{per_insert} = \dfrac{\text{insertion_ms}}{n}$,  
$\text{norm_ins} = \dfrac{\text{insertion_ms}}{n \cdot \log_2 n}$,  
$\text{search_norm} = \dfrac{\text{search_ms}}{\log_2 n}$.

Valores calculados (redondeados):

| size | index_type | per_insert (ms) | insertion / (n·log₂ n) | search_ms (ms) | search / log₂ n |
| ---: | :--------: | --------------: | ---------------------: | -------------: | --------------: |
|  500 |   numeric  |          0.2028 |                0.02262 |        11.1448 |          1.2430 |
|  500 |   textual  |          0.0563 |                0.00627 |         4.7238 |          0.5269 |
| 1000 |   numeric  |          0.0164 |                0.00165 |         7.1149 |          0.7139 |
| 1000 |   textual  |          0.0136 |                0.00136 |         7.2889 |          0.7314 |
| 2000 |   numeric  |          0.0213 |                0.00195 |        15.4036 |          1.4047 |
| 2000 |   textual  |          0.0181 |                0.00165 |        10.2184 |          0.9318 |
| 4000 |   numeric  |          0.0306 |                0.00256 |        26.2151 |          2.1908 |
| 4000 |   textual  |          0.0298 |                0.00249 |        35.7123 |          2.9845 |
| 8000 |   numeric  |          0.0603 |                0.00465 |        81.5188 |          6.2872 |
| 8000 |   textual  |          0.0664 |                0.00512 |        73.5805 |          5.6750 |

Interpretación cuantitativa sobre las métricas. El tiempo medio por inserción crece con $n$ en ambas instancias, lo que indica que el coste por inserción no se mantiene constante y empeora a medida que aumenta el tamaño de la muestra. La métrica $\dfrac{\text{insertion_ms}}{n\log_2 n}$ aumenta con $n$, por lo que en la práctica el tiempo total de inserción está creciendo más rápido que $O(n\log n)$ en las mediciones registradas. El tiempo de búsqueda por operación también crece con $n$ y la normalización por $\log_2 n$ muestra un incremento marcado, por lo que la dependencia observada no es puramente logarítmica.

### Observación crítica sobre la altura del árbol

Todas las mediciones reportan `height = 1`. Si la altura final del B-tree permanece 1 cuando $n$ crece hasta 8000, entonces la estructura se comporta en la práctica como un único nodo raíz que contiene la mayoría (o todas) las claves. Si el número de claves en la raíz se denota $m$, la complejidad de una búsqueda depende del coste de localizar la clave dentro del nodo raíz. Si la búsqueda dentro del nodo es lineal, la complejidad real por búsqueda tiende a $O(m)$, y si $m$ escala linealmente con $n$, entonces el coste por búsqueda tiende a $O(n)$ en lugar de $O(\log n)$. Si en cambio la búsqueda dentro del nodo se hace por búsqueda binaria, el coste por operación dentro del nodo es $O(\log m)$ y con altura $h$ la complejidad total sería $O(h \log m)$. Para un B-tree correctamente balanceado con grado mínimo $t$ y altura $h \approx \log_t n$, el coste teórico por búsqueda es $O(\log_t n)$ asumiendo que el coste por nodo es $O(1)$ o $O(\log m)$ con $m$ acotado. En tu caso la condición $h=1$ transforma la expresión teórica en un coste dominado por el término relativo al trabajo dentro del nodo raíz, lo que explica el crecimiento observado en las mediciones.

### Parte matemática: complejidad teórica y expresión aplicada

Si el B-tree tiene grado mínimo $t$ y altura $h$, y cada nodo contiene a lo sumo $2t-1$ claves, la complejidad por búsqueda se expresa como  
$$T_{search}(n) = O\big(h \cdot C_{\text{node}}\big),\qquad h = O(\log_t n),$$  
donde $C_{\text{node}}$ es el coste de localizar la clave dentro de un nodo. Si $C_{\text{node}} = O(m)$ (búsqueda lineal en un nodo con $m$ claves) y $m = \Theta(2t)$ acotado, entonces $T_{search}=O(\log_t n)$. Si $h = 1$ y $m = \Theta(n)$, entonces  
$$T_{search}(n) = O(n)$$  
y la búsqueda deja de ser logarítmica. Para la inserción, insertar $n$ elementos uno a uno en un B-tree correctamente balanceado cuesta $O(n\log n)$ en tiempo total si los splits y copias son de coste amortizado bajo control. La métrica empírica $\dfrac{\text{insertion_ms}}{n\log_2 n}$ creciente indica que hay costos adicionales (copias, splits mal distribuidos, overhead por inmutabilidad) que rompen la equivalencia práctica con la cota asintótica ideal.

### Funciones de hash usadas (definición matemática)

La instancia numérica utiliza el método multiplicativo de Knuth. La forma matemática habitual del hash multiplicativo es  
$$h(k) = \left\lfloor m \cdot \big({k\cdot A}\big)\right\rfloor$$  
donde ${x}$ indica la parte fraccionaria de $x$, $m$ es el tamaño del espacio de salida (por ejemplo el número entero de buckets) y $A$ es una constante irracional bien elegida; Knuth sugiere $A = \dfrac{\sqrt{5}-1}{2}$. En implementaciones de enteros de 32/64 bits se acostumbra a usar la constante entera $w$-bit $c = \lfloor A\cdot 2^w\rfloor$ y calcular $h(k) = (k \cdot c) \gg (w - \ell)$ para obtener $\ell$ bits de salida.

La instancia textual utiliza polynomial rolling hash. La formulación iterativa es  
$$h(s) = \left(\sum_{i=0}^{L-1} \text{code}(s_i)\cdot B^{L-1-i}\right) \bmod M,$$  
o de forma acumulativa más eficiente  
$$h_0 = 0,\qquad h_{i+1} = (h_i\cdot B + \text{code}(s_i)) \bmod M.$$  
Se recomiendan constantes como una base $B$ grande (por ejemplo $B=131$) y un módulo primo $M$ para distribuir mejor los valores. En la práctica se debe almacenar también la cadena original junto con su hash para detectar/corroborar colisiones.

### Interpretación centrada y recomendaciones prácticas

Los resultados indican que la causa principal de la desviación frente a la cota teórica es que el árbol no ha aumentado de altura y la raíz concentra la mayoría de las claves. Esto transforma las búsquedas en operaciones que dependen del tamaño del nodo raíz y no de la altura del árbol, lo que explica el crecimiento no logarítmico de los tiempos de búsqueda y el aumento del coste por inserción cuando $n$ crece. Además, la implementación inmutable puede incurrir en sobrecostes por copias y actividad de recolección de basura que se amplifican con tamaños grandes si no se aplica *sharing* estructural eficiente.

Para corregir y obtener un comportamiento más cercano a $O(\log n)$ conviene asegurar tres condiciones fundamentales:
- Que el parámetro de grado $t$ permita que los nodos particionen las claves en varios niveles (es decir, $t$ no sea demasiado grande para que la raíz no tenga que contener todas las claves).
- Que el procedimiento `split` esté funcionando y propagando particiones hasta crear nuevos niveles cuando corresponda.
- Que la búsqueda dentro de cada nodo se haga de forma $O(\log m)$ (búsqueda binaria) en lugar de lineal si los nodos pueden ser grandes.

En cuanto al hashing ya implementado, el uso de la multiplicativa de Knuth para claves numéricas y del polynomial rolling hash para cadenas es correcto; conviene mantener además verificación de colisiones (guardar la cadena original o usar doble hashing) al indexar textos en la estructura.

### Conclusión

Las gráficas y las métricas muestran que, con la configuración y los resultados actuales, las operaciones no están exhibiendo el comportamiento logarítmico esperado de un B-tree balanceado. El dato más significativo es la altura final $h=1$, que indica que el árbol no está escalando en niveles y que la presión está en el tamaño del nodo raíz. La parte matemática confirma que con $h=1$ la complejidad de búsqueda puede degenerar a $O(n)$ si el coste dentro del nodo es lineal en el número de claves del nodo. Corregir la distribución de claves entre niveles (ajustar $t$ y depurar `split`) y optimizar la búsqueda dentro de nodos son pasos necesarios para alinear los resultados empíricos con la complejidad teórica.