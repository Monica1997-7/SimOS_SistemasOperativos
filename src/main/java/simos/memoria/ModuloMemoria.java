package simos.memoria;

import java.util.*;

public class ModuloMemoria {

    public static void ejecutar(Scanner scanner) {
        System.out.println("\n==============================================");
        System.out.println("   MODULO 3 - GESTION DE MEMORIA (PAGINACION)");
        System.out.println("==============================================");

        int marcos = 0;
        while (marcos <= 0) {
            System.out.print("Ingrese el numero de marcos de pagina (frames): ");
            try {
                marcos = Integer.parseInt(scanner.nextLine().trim());
                if (marcos <= 0) {
                    System.out.println("Error: el numero de marcos debe ser mayor a 0.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: ingrese un numero entero valido.");
            }
        }

        int[] referencias = null;
        while (referencias == null) {
            System.out.print("Ingrese la cadena de referencia (ej. 7, 0, 1, 2...): ");
            String entrada = scanner.nextLine().trim();
            if (entrada.isEmpty()) {
                System.out.println("Error: la cadena no puede estar vacia.");
                continue;
            }
            String[] partes = entrada.split("[,\\s]+");
            try {
                referencias = new int[partes.length];
                for (int i = 0; i < partes.length; i++) {
                    referencias[i] = Integer.parseInt(partes[i]);
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: asegurese de ingresar solo numeros separados por comas o espacios.");
                referencias = null;
            }
        }

        System.out.println("\n--- SIMULACION FIFO (" + marcos + " marcos) ---");
        int fallosFIFO = simularFIFO(referencias, marcos);

        System.out.println("\n--- SIMULACION LRU (" + marcos + " marcos) ---");
        int fallosLRU = simularLRU(referencias, marcos);

        System.out.println("\n==============================================");
        System.out.println("             COMPARACION FINAL");
        System.out.println("==============================================");
        System.out.println("Fallos FIFO : " + fallosFIFO);
        System.out.println("Fallos LRU  : " + fallosLRU);
        if (fallosLRU < fallosFIFO) {
            System.out.println("Mejor algoritmo: LRU (tuvo " + (fallosFIFO - fallosLRU) + " fallos menos)");
        } else if (fallosFIFO < fallosLRU) {
            System.out.println("Mejor algoritmo: FIFO (tuvo " + (fallosLRU - fallosFIFO) + " fallos menos)");
        } else {
            System.out.println("Empate: ambos algoritmos tuvieron la misma cantidad de fallos");
        }
        System.out.println("==============================================");
    }

    public static int simularFIFO(int[] referencias, int capacidad) {
        Queue<Integer> cola = new LinkedList<>();
        Set<Integer> enMemoria = new HashSet<>();
        int fallos = 0;
        int aciertos = 0;

        for (int pagina : referencias) {
            if (enMemoria.contains(pagina)) {
                aciertos++;
                System.out.printf("Ref %2d -> [HIT]   Marcos: %s%n", pagina, cola);
            } else {
                fallos++;
                if (cola.size() == capacidad) {
                    int expulsada = cola.poll();
                    enMemoria.remove(expulsada);
                }
                cola.add(pagina);
                enMemoria.add(pagina);
                System.out.printf("Ref %2d -> [FALLO] Marcos: %s%n", pagina, cola);
            }
        }
        imprimirResumen(referencias.length, fallos, aciertos);
        return fallos;
    }

    public static int simularLRU(int[] referencias, int capacidad) {
        LinkedHashMap<Integer, Boolean> cacheLRU = new LinkedHashMap<>(capacidad, 0.75f, true);
        int fallos = 0;
        int aciertos = 0;

        for (int pagina : referencias) {
            if (cacheLRU.containsKey(pagina)) {
                aciertos++;
                cacheLRU.get(pagina);
                System.out.printf("Ref %2d -> [HIT]   Marcos: %s%n", pagina, cacheLRU.keySet());
            } else {
                fallos++;
                if (cacheLRU.size() == capacidad) {
                    int menosUsada = cacheLRU.keySet().iterator().next();
                    cacheLRU.remove(menosUsada);
                }
                cacheLRU.put(pagina, true);
                System.out.printf("Ref %2d -> [FALLO] Marcos: %s%n", pagina, cacheLRU.keySet());
            }
        }
        imprimirResumen(referencias.length, fallos, aciertos);
        return fallos;
    }

    private static void imprimirResumen(int total, int fallos, int aciertos) {
        double tasaFallos = (double) fallos / total * 100;
        System.out.printf("Total: %d | Fallos: %d | Aciertos: %d | Tasa fallos: %.2f%%%n",
                total, fallos, aciertos, tasaFallos);
    }
}