package TripleHerenciaEjemplo;

public class Main {

	public static void main(String[] args) {
		
		//Prueba 1
		Hija hija = new Hija();
        hija.mostrarNombres();
        hija.intentarAcceder(); // Imprime: "Este secreto solo lo sabe Abuelo."
        
        //Prueba 2
        prueba2();
	}
	
	public static void prueba2() {

		        System.out.println("=== 1. UPCASTING (Hija -> Padre -> Abuelo) ===");
		        // Siempre es seguro y puede ser implícito (sin paréntesis).
		        // El objeto real en memoria sigue siendo una Hija, pero cambiamos las "gafas" con las que lo miramos.
		        Hija hija = new Hija();
		        Padre vistaPadre = hija;          // Upcasting implícito a Padre
		        Abuelo vistaAbuelo = (Abuelo) hija; // Upcasting explícito a Abuelo (los paréntesis sobran, pero funcionan)

		        // Los ATRIBUTOS dependen del tipo de la variable/casting (enlace estático):
		        System.out.println("Como Hija:   " + hija.nombre);        // Hija Ana
		        System.out.println("Como Padre:  " + vistaPadre.nombre);  // Padre Juan
		        System.out.println("Como Abuelo: " + vistaAbuelo.nombre); // Abuelo Pepe

		        // Con 'vistaAbuelo' perdemos acceso a los métodos exclusivos de Hija:
		        // vistaAbuelo.mostrarNombres(); // ❌ ERROR DE COMPILACIÓN: Abuelo no tiene ese método.
		        vistaAbuelo.revelarSecreto();    // ✅ Funciona: revelarSecreto() existe en Abuelo y es protected (mismo paquete).


		        System.out.println("\n=== 2. DOWNCASTING VÁLIDO (Abuelo -> Hija) ===");
		        // Bajamos en la jerarquía. Es OBLIGATORIO poner el casting explícito.
		        // Funciona porque en memoria 'vistaAbuelo' REALMENTE nació como 'new Hija()'.
		        Hija recuperada = (Hija) vistaAbuelo;
		        System.out.println("Recuperada: " + recuperada.nombre); // Hija Ana
		        ((Hija) vistaAbuelo).mostrarNombres(); // Casting al vuelo para llamar a un método de Hija


		        System.out.println("\n=== 3. SITUACIÓN LÍMITE: ClassCastException (Compila, pero explota al ejecutar) ===");
		        // Creamos un objeto que REALMENTE es solo un Padre (nunca fue Hija).
		        Abuelo padreDisfrazado = new Padre();

		        // Bajarlo a Padre SÍ funciona, porque nació como Padre:
		        Padre p = (Padre) padreDisfrazado;
		        System.out.println("Bajar a Padre OK: " + p.nombre); // Padre Juan

		        // Intentar bajarlo a Hija COMPILA (Java confía en ti), pero falla en ejecución:
		        try {
		            Hija imposible = (Hija) padreDisfrazado;
		            System.out.println(imposible.nombre);
		        } catch (ClassCastException e) {
		            System.out.println("💥 BOOM -> ClassCastException: Un Padre en memoria NO puede convertirse en Hija.");
		        }

		        // Lo mismo ocurre si intentas convertir un Abuelo puro en Padre o Hija:
		        Abuelo soloAbuelo = new Abuelo();
		        try {
		            Padre p2 = (Padre) soloAbuelo;
		        } catch (ClassCastException e) {
		            System.out.println("💥 BOOM -> ClassCastException: Un Abuelo puro NO puede convertirse en Padre.");
		        }


		        System.out.println("\n=== 4. SITUACIÓN LÍMITE: Casting con NULL (¡NO da ClassCastException!) ===");
		        // En Java, 'null' puede convertirse a CUALQUIER clase de referencia sin error en el casting.
		        Abuelo abueloNulo = null;
		        Hija hijaNula = (Hija) abueloNulo; // ✅ NO lanza excepción
		        System.out.println("El casting de null funcionó. Valor: " + hijaNula);

		        // El problema viene si intentas USARLO después (NullPointerException, no ClassCastException):
		        try {
		            System.out.println(hijaNula.nombre);
		        } catch (NullPointerException e) {
		            System.out.println("💥 BOOM -> NullPointerException: El casting pasó, pero no hay objeto al que pedirle .nombre.");
		        }


		        System.out.println("\n=== 5. SITUACIÓN LÍMITE: Tipos sin relación (Error de COMPILACIÓN) ===");
		        // Java ni siquiera te deja compilar si dos clases no están en la misma línea de herencia.
		        // String texto = (String) hija;  // ❌ ERROR DE COMPILACIÓN: Cannot cast from Hija to String
		        // Integer num = (Integer) vistaAbuelo; // ❌ ERROR DE COMPILACIÓN


		        System.out.println("\n=== 6. SITUACIÓN LÍMITE: Métodos 'private' no se saltan con casting ===");
		        // Aunque tengas una referencia exacta de Abuelo, desde Main sigues fuera de la clase Abuelo.
		        // ((Abuelo) hija).secretoDelAbuelo(); // ❌ ERROR DE COMPILACIÓN: secretoDelAbuelo() es private


		        System.out.println("\n=== 7. FORMA SEGURA: Comprobar antes con instanceof ===");
		        // Siempre que hagas downcasting y no sepas con certeza qué hay en memoria, usa instanceof.
		        Abuelo[] familia = { new Abuelo(), new Padre(), new Hija(), null };
		        
		        /*
		         * ¿HACE FALTA try-catch AL HACER DOWNCASTING EN ESTE BUCLE? NO.
		         *
		         * 1. 'instanceof' hace de escudo: Si el código entra en el 'if (miembro instanceof Hija)',
		         *    Java garantiza dos cosas a la vez:
		         *    - Que 'miembro' NO es null (sin riesgo de NullPointerException).
		         *    - Que el objeto real en memoria SÍ es una Hija (sin riesgo de ClassCastException).
		         *    Por tanto, el casting '(Hija) miembro' justo debajo es 100% seguro.
		         *
		         * 2. ¿Por qué usamos try-catch en el primer ejemplo?
		         *    Porque allí hicimos un downcasting "a ciegas" (sin comprobar con instanceof)
		         *    a propósito para provocar el fallo y evitar que el programa se detuviera.
		         *
		         * 3. Buena práctica: NUNCA uses try-catch para "probar suerte" con un casting como si
		         *    fuera un 'if' (es más lento y ensucia el código). Además, ClassCastException es una
		         *    excepción 'unchecked', así que el compilador tampoco te obliga a poner try-catch.
		         */
	

		        for (Abuelo miembro : familia) {
		            if (miembro instanceof Hija) {
		                Hija h = (Hija) miembro;
		                System.out.println("Es una Hija -> " + h.nombre);
		            } else if (miembro instanceof Padre) {
		                Padre pad = (Padre) miembro;
		                System.out.println("Es un Padre (pero no Hija) -> " + pad.nombre);
		            } else if (miembro instanceof Abuelo) {
		                System.out.println("Es solo un Abuelo -> " + miembro.nombre);
		            } else {
		                // Ojo: (null instanceof cualquierClase) SIEMPRE devuelve false
		                System.out.println("Es null (instanceof siempre da false con null).");
		            }
		        }
	}
	

}
