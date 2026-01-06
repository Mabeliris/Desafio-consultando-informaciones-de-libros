package com.aluracursos.desafio.principal;

import com.aluracursos.desafio.model.Datos;
import com.aluracursos.desafio.model.DatosLibros;
import com.aluracursos.desafio.service.ConsumoApi;
import com.aluracursos.desafio.service.ConvierteDatos;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Principal {

    private static final String URL_BASE = "https://gutendex.com/books/" ;
    private ConsumoApi consumoApi= new ConsumoApi();
    private ConvierteDatos convierteDatos= new ConvierteDatos();
    private Scanner teclado= new Scanner(System.in);

    public void muestraElmenu(){
        var json= consumoApi.obtenerDatos(URL_BASE);
        System.out.println(json);

        var datos= convierteDatos.obtenerDatos(json, Datos.class);
        System.out.println(datos);

        //top 10 libros más descargados

        System.out.println("Top 10 libros más descargados");
        datos.libros().stream()
                .sorted(Comparator.comparing(DatosLibros::numeroDeDescarga).reversed())
                .limit(10)
                .map(l->l.titulo().toUpperCase())
                .forEach(System.out::println);

        //Buscar libros por nombre

        System.out.println("Ingrese el titulo del libro que desea buscar");
        var tituloIngresado= teclado.nextLine();
        json= consumoApi.obtenerDatos(URL_BASE + "?search=" + tituloIngresado.replace(" ", "+"));
        var datosBusqueda=convierteDatos.obtenerDatos(json, Datos.class);
        Optional<DatosLibros> libroBuscado= datosBusqueda.libros().stream()
                .filter(l->l.titulo().toUpperCase().contains(tituloIngresado.toUpperCase()))
                .findFirst();

        if(libroBuscado.isPresent()){
            System.out.println("Libro encontrado");
            System.out.println(libroBuscado.get());
        }else {
            System.out.println("Libro no encontrado");
        }

        //Trabajando con estadisticas
        DoubleSummaryStatistics est= datosBusqueda.libros().stream()
                .filter(d->d.numeroDeDescarga()>0)
                .collect(Collectors.summarizingDouble(DatosLibros::numeroDeDescarga));

        System.out.println("Cantidad  media de descargas " + est.getAverage());
        System.out.println(("Cantidad maxima de descargas " + est.getMax()));
        System.out.println("Cantidad minimas de descargas " + est.getMin());
        System.out.println("Cantidad de registros evaluados para calcular estadisticas " + est.getCount());

    }
}
