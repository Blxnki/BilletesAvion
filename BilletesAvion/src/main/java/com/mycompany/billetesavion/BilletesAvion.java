package com.mycompany.billetesavion;

import java.io.*;
import java.util.*;

public class BilletesAvion {

    public static List<String> obtenerAeropuerto(String nombreFichero, String pais) {
        List<String> aeropuertos = new ArrayList<>();

        // Lee el archivo línea por línea de forma segura (try-with-resources cierra el recurso automáticamente).
        try (BufferedReader br = new BufferedReader(new FileReader(nombreFichero))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                // Elimina caracteres no imprimibles y espacios innecesarios.
                linea = linea.replaceAll("[^\\p{Print}]", "").trim();
                String[] partes = linea.split(",");

                // Asegura que la línea tenga al menos 2 campos.
                if (partes.length >= 2) {
                    String paisActual = partes[1].replaceAll("[^\\p{Print}]", "").trim();

                    // Incluye el aeropuerto si el país coincide o si se pidió "cualquiera".
                    if (pais.trim().equalsIgnoreCase("cualquiera") || paisActual.equalsIgnoreCase(pais)) {
                        aeropuertos.add("" + linea.trim());
                    }
                }
            }
        } catch (IOException ioe) {
            System.out.println("Error al leer el fichero: " + ioe.getMessage());
            System.exit(1);
        }

        // Si no se encontró ningún aeropuerto, notifica el error y termina.
        if (aeropuertos.isEmpty()) {
            System.out.println("Error: el país [" + pais + "] no existe o no tiene aeropuertos operativos.");
            System.exit(1);
        }
        return aeropuertos;
    }

    public static List<String> obtenerRutas(String nombreFichero, List<String> aeropuertos) {
        List<String> rutas = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(nombreFichero))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                linea = linea.replaceAll("[^\\p{Print}]", "").trim();
                String[] partes = linea.split(",");

                // Verifica que la línea tenga los 5 campos esperados.
                if (partes.length >= 5) {
                    String origen = partes[0].trim();
                    String destino = partes[1].trim();
                    boolean origenValido = false;
                    boolean destinoValido = false;

                    // Comprueba si tanto origen como destino están en la lista de aeropuertos permitidos.
                    for (String aeropuerto : aeropuertos) {
                        String codigo = aeropuerto.split(",")[0].trim();
                        if (codigo.equalsIgnoreCase(origen)) {
                            origenValido = true;
                        }
                        if (codigo.equalsIgnoreCase(destino)) {
                            destinoValido = true;
                        }
                        if (origenValido && destinoValido) {
                            break;
                        }
                    }

                    if (origenValido && destinoValido) {
                        rutas.add(linea.trim());
                    }
                }
            }
        } catch (IOException ioe) {
            System.out.println("Error al leer el fichero de rutas: " + ioe.getMessage());
            System.exit(1);
        }
        return rutas;
    }

    public static List<String> filtrarRutas(List<String> rutas, String origen, String destino) {
        List<String> rutasFiltradas = new ArrayList<>();

        for (String ruta : rutas) {
            String[] partes = ruta.split(",");
            if (partes.length >= 2) {
                String origenRuta = partes[0].trim();
                String destinoRuta = partes[1].trim();

                // Coincide si el origen es el indicado y el destino es el especificado o "cualquiera".
                if (origenRuta.equalsIgnoreCase(origen)
                        && (destino.equalsIgnoreCase("cualquiera") || destinoRuta.equalsIgnoreCase(destino))) {
                    rutasFiltradas.add(ruta.trim());
                }
            }
        }

        if (rutasFiltradas.isEmpty()) {
            System.out.println("Error: no se encontraron rutas que coincidan con los criterios de origen y destino.");
            System.exit(1);
        }
        return rutasFiltradas;
    }

    public static List<String> ordenarRutas(List<String> rutas, String criterio, boolean ascendente) {
        List<String> rutasOrdenadas = new ArrayList<>(rutas); // Copia para no modificar la original.

        rutasOrdenadas.sort((r1, r2) -> {
            String[] p1 = r1.split(",");
            String[] p2 = r2.split(",");
            // Si alguna ruta no tiene suficientes campos, se mantiene el orden original.
            if (p1.length < 4 || p2.length < 4) {
                return 0;
            }

            try {
                double valor1 = 0, valor2 = 0;
                if (criterio.equalsIgnoreCase("precio")) {
                    valor1 = Double.parseDouble(p1[2].trim());
                    valor2 = Double.parseDouble(p2[2].trim());
                } else if (criterio.equalsIgnoreCase("duracion")) {
                    valor1 = Double.parseDouble(p1[3].trim());
                    valor2 = Double.parseDouble(p2[3].trim());
                }

                // Compara los valores según el orden solicitado.
                return ascendente ? Double.compare(valor1, valor2) : Double.compare(valor2, valor1);
            } catch (NumberFormatException e) {
                // Si no se puede convertir a número, no cambia el orden.
                return 0;
            }
        });
        return rutasOrdenadas;
    }

    
    public static void guardarRutas(String nombreFichero, List<String> rutas, int posicion) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(nombreFichero))) {
            if (posicion == rutas.size()) {
                // Guarda todas las rutas.
                for (String ruta : rutas) {
                    escribirRutaFormateada(bw, ruta);
                }
            } else if (posicion >= 0 && posicion < rutas.size()) {
                // Guarda solo la ruta en la posición indicada.
                escribirRutaFormateada(bw, rutas.get(posicion));
            } else {
                // Posición fuera de rango.
                System.out.println("Error: posición (" + posicion + ") inválida. Debe estar entre 0 y " + rutas.size());
                System.exit(1);
            }
            System.out.println("Las rutas se han guardado correctamente en: " + nombreFichero);
        } catch (IOException ioe) {
            System.out.println("Error al guardar el fichero: " + ioe.getMessage());
            System.exit(1);
        }
    }

    private static void escribirRutaFormateada(BufferedWriter bw, String ruta) throws IOException {
        String[] partes = ruta.split(",");
        if (partes.length < 5) {
            return; // Ignora líneas mal formadas.
        }
        String origen = partes[0].trim();
        String destino = partes[1].trim();
        String precio = partes[2].trim();
        String duracion = partes[3].trim();
        String lineaAerea = partes[4].trim();

        // Formato legible para el usuario final.
        bw.write("---");
        bw.newLine();
        bw.write("Flight: " + origen + " to " + destino);
        bw.newLine();
        bw.write("Carrier: " + lineaAerea);
        bw.newLine();
        bw.write("Duration: " + duracion + " minutes");
        bw.newLine();
        bw.write("Total Cost: " + precio + " euros");
        bw.newLine();
        bw.write("---");
        bw.newLine();
    }

    
    public static void main(String[] args) {
        Scanner t = new Scanner(System.in);

        // Bienvenida e identificación del usuario.
        System.out.print("Bienvenido, por favor, introduzca su nombre: ");
        String nombre = t.nextLine();

        // Cargar aeropuertos por país.
        System.out.print("Bienvenido " + nombre + ". Ingrese el nombre del fichero de localizaciones(Ejemplo: localizacion.txt): ");
        String ficheroLocalizacion = t.nextLine();
        System.out.print("ntroduzca el país a filtrar (o 'cualquiera' para todos): ");
        String pais = t.nextLine();
        List<String> aeropuertos = obtenerAeropuerto(ficheroLocalizacion.trim(), pais);

        System.out.println("___AEROPUERTO/S ENCONTRADO/S___");
        for (String aeropuerto : aeropuertos) {
            System.out.println(aeropuerto);
        }
        System.out.println("Para la ubicación (" + pais + ") hay " + aeropuertos.size() + " aeropuertos operativos.");

        //Cargar rutas entre esos aeropuertos.
        System.out.print("Ingrese el nombre del fichero de rutas(Ejemplo: precios.txt): ");
        String ficheroRutas = t.nextLine();
        List<String> rutas = obtenerRutas(ficheroRutas.trim(), aeropuertos);

        System.out.println("___RUTAS ENCONTRADAS___");
        for (String ruta : rutas) {
            System.out.println(ruta);
        }
        System.out.println("Total de rutas nacionales activas encontradas: " + rutas.size());

        //Filtrado opcional por origen y destino.
        List<String> rutasFiltradas = new ArrayList<>();
        System.out.print("¿Desea filtrar las rutas por origen y destino? (Sí/No): ");
        String eleccion1 = t.nextLine().trim();

        if (!eleccion1.equalsIgnoreCase("Sí") && !eleccion1.equalsIgnoreCase("Si") && !eleccion1.equalsIgnoreCase("No")) {
            System.out.println("Respuesta inválida. Debe ser 'Sí' o 'No'.");
            System.exit(1);
        }

        if (eleccion1.equalsIgnoreCase("Sí") || eleccion1.equalsIgnoreCase("Si")) {
            System.out.print("Ingrese el código del aeropuerto de origen: ");
            String origen = t.nextLine().trim();
            if (origen.isEmpty() || origen.length() < 3) {
                System.out.println("Código de origen inválido. Debe tener al menos 3 caracteres.");
                System.exit(1);
            }

            System.out.print("Ingrese el código del aeropuerto de destino (o 'cualquiera'): ");
            String destino = t.nextLine().trim();
            if (destino.isEmpty() || (destino.length() < 3 && !destino.equalsIgnoreCase("cualquiera"))) {
                System.out.println("Código de destino inválido.");
                System.exit(1);
            }

            rutasFiltradas = filtrarRutas(rutas, origen.toUpperCase(), destino.toUpperCase());

            System.out.println("___RUTAS FILTRADAS___");
            for (String r : rutasFiltradas) {
                System.out.println(r);
            }
            System.out.println("Total de rutas filtradas desde [" + origen + "] a [" + destino + "]: " + rutasFiltradas.size());
        }

        //Ordenación opcional.
        System.out.print("¿Desea ordenar las rutas? (Sí/No): ");
        String eleccion2 = t.nextLine().trim();

        if (!eleccion2.equalsIgnoreCase("Sí") && !eleccion2.equalsIgnoreCase("Si") && !eleccion2.equalsIgnoreCase("No")) {
            System.out.println("Respuesta inválida. Debe ser 'Sí' o 'No'.");
            System.exit(1);
        }

        if (eleccion2.equalsIgnoreCase("Sí") || eleccion2.equalsIgnoreCase("Si")) {
            System.out.print("¿Por qué criterio desea ordenar? (precio/duracion): ");
            String criterio = t.nextLine().trim();
            if (!criterio.equalsIgnoreCase("precio") && !criterio.equalsIgnoreCase("duracion")) {
                System.out.println("Criterio inválido. Debe ser 'precio' o 'duracion'.");
                System.exit(1);
            }

            System.out.print("¿Orden ascendente o descendente?: ");
            String orden = t.nextLine().trim();
            if (!orden.equalsIgnoreCase("ascendente") && !orden.equalsIgnoreCase("descendente")) {
                System.out.println("Orden inválido. Debe ser 'ascendente' o 'descendente'.");
                System.exit(1);
            }

            boolean ascendente = orden.equalsIgnoreCase("ascendente");
            // Usa rutas filtradas si existen; de lo contrario, usa todas las rutas.
            List<String> rutasAOrdenar = rutasFiltradas.isEmpty() ? rutas : rutasFiltradas;
            List<String> rutasOrdenadas = ordenarRutas(rutasAOrdenar, criterio.toLowerCase(), ascendente);

            System.out.println("___RUTAS___");
            for (String r : rutasOrdenadas) {
                System.out.println(r);
            }
            System.out.println("Total de rutas ordenadas por " + criterio + " (" + orden + "): " + rutasOrdenadas.size());
        }

        // Paso 5: Guardado opcional en archivo.
        System.out.print("¿Desea guardar alguna ruta en fichero? (Sí/No): ");
        String guardar = t.nextLine().trim();

        if (!guardar.equalsIgnoreCase("Sí") && !guardar.equalsIgnoreCase("Si") && !guardar.equalsIgnoreCase("No")) {
            System.out.println("Respuesta inválida. Debe ser 'Sí' o 'No'.");
            System.exit(1);
        }

        if (guardar.equalsIgnoreCase("Sí") || guardar.equalsIgnoreCase("Si")) {
            System.out.print("Nombre del fichero de salida: ");
            String ficheroSalida = t.nextLine().trim();

            System.out.print("osición de la ruta a guardar (o " + rutas.size() + " para todas): ");
            try {
                int posicion = Integer.parseInt(t.nextLine());
                guardarRutas(ficheroSalida, rutas, posicion);
            } catch (NumberFormatException e) {
                System.out.println("Posición inválida. Debe ser un número entero.");
                System.exit(1);
            }
        }

        t.close();
    }
}
