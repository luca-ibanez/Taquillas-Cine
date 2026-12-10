package org.cuatrovientos.dam.psp.version_1;

import java.util.concurrent.Semaphore;

public class App {
    public static void main(String[] args) {
    	Semaphore semaforo = new Semaphore(1);
    	Cola colaAUsar = new Cola();
    	
        Mundo mundo = new Mundo(colaAUsar, semaforo);
        Taquilla taquilla1 = new Taquilla(colaAUsar, mundo, semaforo);
    	Taquilla taquilla2 = new Taquilla(colaAUsar, mundo, semaforo);
        
        Thread hilo1 = new Thread(taquilla1);
        Thread hilo2 = new Thread(taquilla2);
        Thread hiloDeMundo = new Thread(mundo);
        
        hilo1.start();
        hilo2.start();
        hiloDeMundo.start();
        
    	
        
    }
    
    //Notas:
    //Cuando nos quedemos sin entradas, contar cuantos hay en la lista en ese momento y cuantos mas vienen antes de que la pelicula empieze.
    //Ya que habra que dar la cantidad de gente que no obtubo tickets y cuantos clientes por minuto vienen.
    //Puede haber varias colas, por lo que el app tendra que tener lo de los datos?
    //Quiza necesite otra clase llamada mundo que haga track de cuanta gente llega y a que fila va, cuantos asientos ya estan llenos/no llenos (Y cuantos hay de maximo)
    
}
