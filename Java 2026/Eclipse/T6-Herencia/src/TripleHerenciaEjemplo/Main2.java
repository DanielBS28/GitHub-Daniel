package TripleHerenciaEjemplo;

import java.util.ArrayList;
import java.util.List;

public class Main2 {
	
	/*
	 * ¿POR QUÉ PODEMOS ITERAR ESTA List<Abuelo> Y QUÉ PASA REALMENTE?
	 *
	 * 1. Polimorfismo ("es un"): Como Hija hereda de Padre y Padre de Abuelo,
	 *    todos los elementos de la lista SON un Abuelo. Por eso el bucle for-each
	 *    (que internamente usa un Iterator de Iterable) puede sacar cada elemento
	 *    y guardarlo temporalmente en la variable 'Abuelo miembro'.
	 *
	 * 2. Memoria vs. Variable: La lista NO transforma los objetos en Abuelo;
	 *    solo guarda referencias a los objetos reales creados con 'new' en el heap.
	 *    Aunque 'miembro' mire al objeto "con gafas de Abuelo", el objeto en memoria
	 *    conserva intacta su clase real (Hija, Padre, Abuelo o null).
	 *
	 * 3. instanceof y casting: 'instanceof' inspecciona el objeto real en memoria
	 *    (y devuelve false de forma segura si es null). Al hacer '(Hija) miembro',
	 *    NO se crea ni modifica ningún objeto: solo obtenemos una referencia de tipo
	 *    Hija apuntando al mismo sitio en memoria para recuperar acceso a sus
	 *    atributos y métodos propios.
	 *    
	 *    for (Abuelo miembro : familia) {
	    // ...
	}
	
	/*
 * ¿HACE UN CASTING AL ITERAR? SÍ, UN UPCASTING IMPLÍCITO ("PONERSE LAS GAFAS")
 *
 * 1. Al entrar en la lista -> familia.add(new Hija()):
 *    Aquí ocurre el upcasting automático: Java le pone las "gafas de Abuelo"
 *    para poder guardarla en una List<Abuelo>. Es 100% seguro porque toda Hija ES un Abuelo.
 *
 * 2. Al iterar -> for (Abuelo miembro : familia):
 *    En cada vuelta sacamos el elemento con esas mismas gafas puestas.
 *    (Por debajo, como ArrayList guarda Object tras compilar, Java inserta un
 *    casting oculto a (Abuelo) en cada iteración, aunque tú no lo escribas).
 *
 * 3. Al bajar de tipo -> if (miembro instanceof Hija) { Hija h = (Hija) miembro; }:
 *    Aquí hacemos downcasting manual para "cambiar de gafas" y volver a ver
 *    el objeto tal y como realmente nació en memoria. Java nos obliga a escribirlo
 *    a mano porque bajar sin comprobar con instanceof puede lanzar ClassCastException.
 */

	

    public static void main(String[] args) {
        List<Abuelo> familia = new ArrayList<>();

        // 1. Objetos normales de cada nivel
        familia.add(new Abuelo());
        familia.add(new Padre());
        familia.add(new Hija());

        // 2. Una Hija "disfrazada" de Abuelo (upcasting previo)
        Abuelo hijaDisfrazada = new Hija();
        familia.add(hijaDisfrazada);

        // 3. Una Hija a la que le cambiamos su nombre de Abuelo y su nombre de Hija
        Hija hijaPersonalizada = new Hija();
        hijaPersonalizada.nombre = "Hija Laura";
        ((Abuelo) hijaPersonalizada).nombre = "Abuelo de Laura"; // Cambia SOLO el atributo heredado de Abuelo
        familia.add(hijaPersonalizada);

        // 4. Un Padre disfrazado de Abuelo
        Abuelo padreDisfrazado = new Padre();
        familia.add(padreDisfrazado);

        // 5. Valor null en la lista (muy típico cuando un método no encuentra datos)
        familia.add(null);

        // 6. Caso límite: clase anónima que hereda de Padre al vuelo
        Padre hijoDesconocido = new Padre() {
            // Esta clase no tiene nombre propio, pero hereda de Padre (y por tanto de Abuelo)
        };
        familia.add(hijoDesconocido);

        // Llamamos a nuestra función principal
        System.out.println("=== ANÁLISIS CORRECTO (de más específico a más general) ===");
        analizarFamilia(familia);

        // Llamamos a la función trampa para ver el error clásico del orden
        System.out.println("\n=== ERROR CLÁSICO (poner Abuelo primero en el if) ===");
        trampaDelOrden(familia);
    }

    // FUNCIÓN 1: Recorre la lista distinguiendo el tipo real en memoria
    public static void analizarFamilia(List<Abuelo> familia) {
        int pos = 0;

        for (Abuelo miembro : familia) {
            System.out.print("Posición " + pos + " -> ");
            pos++;

            if (miembro instanceof Hija) {
                Hija h = (Hija) miembro;
                // Podemos ver tanto su nombre de Hija como el de Abuelo en el mismo objeto
                System.out.println("ES HIJA | Como Hija: '" + h.nombre + "' | Como Abuelo: '" + miembro.nombre + "'");
                h.intentarAcceder(); // Podemos llamar a métodos exclusivos de Hija sin peligro

            } else if (miembro instanceof Padre) {
                Padre pad = (Padre) miembro;
                // Ojo con el caso 6 (clase anónima): es instanceof Padre, pero getClass() revela que NO es exactamente Padre
                boolean esPadreExacto = (miembro.getClass() == Padre.class);
                System.out.println("ES PADRE (exacto: " + esPadreExacto + ") | Nombre: '" + pad.nombre + "'");

            } else if (miembro instanceof Abuelo) {
                System.out.println("ES SOLO ABUELO | Nombre: '" + miembro.nombre + "'");

            } else {
                // Solo entra aquí si miembro == null
                System.out.println("ES NULL | No se puede hacer nada con él, pero instanceof no rompe el programa.");
            }
        }
        
        //Otra prueba mas
        probarCastingSinPerdida();
    }

    // FUNCIÓN 2: Qué pasa si pones el padre/abuelo primero en los if-else
    public static void trampaDelOrden(List<Abuelo> familia) {
        for (Abuelo miembro : familia) {
            if (miembro instanceof Abuelo) {
                // ¡TRAMPA! Como Padre y Hija también SON Abuelo, TODOS entran aquí y nunca bajan a los else if
                System.out.println("Cayó en Abuelo (clase real: " + miembro.getClass().getSimpleName() + ")");
            } else if (miembro instanceof Padre) {
                System.out.println("Aquí NUNCA entrará nadie.");
            } else if (miembro instanceof Hija) {
                System.out.println("Aquí TAMPOCO entrará nadie.");
            } else {
                System.out.println("Solo null llega al else final.");
            }
        }
    }
    
    public static void probarCastingSinPerdida() {
        System.out.println("=== MODIFICAR ATRIBUTOS CON UPCASTING Y NO PERDER DATOS ===");

        // 1. Creamos un objeto Hija.
        // En memoria nacen 3 variables 'nombre' independientes dentro del MISMO objeto:
        // la de Hija ("Hija Ana"), la de Padre ("Padre Juan") y la de Abuelo ("Abuelo Pepe").
        Hija hija = new Hija();
        
        /**
         * 
  Referencias (en tu Main)                MEMORIA HEAP (1 solo objeto: dirección @1a2b)
  ────────────────────────                ┌─────────────────────────────────────────────┐
  Hija hija          ───────────────────► │  Objeto real: Hija                          │
  Abuelo vistaAbuelo ───────────────────► │  ├─ Capa Abuelo: nombre = "Abuelo Pepe"     │
  Hija recuperada    ───────────────────► │  ├─ Capa Padre:  nombre = "Padre Juan"      │
                                          │  └─ Capa Hija:   nombre = "Hija Ana"        │
                                          └─────────────────────────────────────────────┘
                                          
          dependiendo de que "gafas me ponga" veo unos atributos u otros. 
         */
        

        // 2. Modificamos su atributo propio de Hija:
        hija.nombre = "Hija Modificada";

        // 3. Modificamos el atributo de Abuelo usando UPCASTING:
        // Al poner ((Abuelo) hija), accedemos directamente a la "capa" de Abuelo de este objeto.
        // Funciona porque 'nombre' NO es private (tiene visibilidad de paquete).
        // OJO: Esto NO afecta a 'Padre' ni a 'Hija', ni tampoco a otros objetos Abuelo distintos.
        ((Abuelo) hija).nombre = "Abuelo Cambiado";

        // 4. UPCASTING (Hija -> Abuelo): ¿Se pierden los datos de Hija? NO.
        // A diferencia de los primitivos (ej. (int) 3.99 sí recorta decimales),
        // en objetos el casting NUNCA borra ni recorta nada en memoria.
        // Solo cambian las "gafas": los datos de Hija quedan ocultos temporalmente, pero siguen ahí.
        Abuelo vistaAbuelo = hija;
        System.out.println("Viendo como Abuelo:   " + vistaAbuelo.nombre); // Abuelo Cambiado
        // vistaAbuelo.mostrarNombres(); // No visible con gafas de Abuelo, pero el método sigue en el objeto.

        // 5. DOWNCASTING (Abuelo -> Hija): recuperamos la vista completa.
        // No se crea ningún objeto nuevo ni se pierde información; simplemente volvemos
        // a mirar la misma dirección de memoria con gafas de Hija.
        Hija recuperada = (Hija) vistaAbuelo;
        System.out.println("Recuperada como Hija: " + recuperada.nombre);           // Hija Modificada (intacto)
        System.out.println("Su capa Padre:        " + ((Padre) recuperada).nombre); // Padre Juan (intacto)
        System.out.println("Su capa Abuelo:       " + ((Abuelo) recuperada).nombre);// Abuelo Cambiado (conserva el cambio)

        // 6. Comprobación definitiva: las tres variables apuntan EXACTAMENTE al mismo objeto en memoria.
        System.out.println("¿Son el mismo objeto en memoria?: " + (hija == vistaAbuelo && vistaAbuelo == recuperada)); // true
    }
}