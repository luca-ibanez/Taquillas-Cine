package org.cuatrovientos.dam.psp.version_1;

import java.util.concurrent.Semaphore;

public class App {
    public static void main(String[] args) {
    	Semaphore semaforo = new Semaphore(1, true); //El true es para que se de prioridad al hilo que mas tiempo haya estado esperando, ya que si no Mundo puede nunca conseguir el semaforo.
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
}
