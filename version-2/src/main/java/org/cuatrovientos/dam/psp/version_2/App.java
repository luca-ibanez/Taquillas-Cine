package org.cuatrovientos.dam.psp.version_2;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

public class App {
    public static void main(String[] args) {
        
    	Semaphore semaforo = new Semaphore(1, true); //El true es para que se de prioridad al hilo que mas tiempo haya estado esperando, ya que si no Mundo puede nunca conseguir el semaforo.
    	List<Cola> listDeColasAUsar = new ArrayList<Cola>(Configuracion.cantidadColas);
    	List<Taquilla> listDeTaquillasAUsar = new ArrayList<Taquilla>(Configuracion.cantidadTaquillas);

    	for (int i = 0; i < Configuracion.cantidadColas; i++) {
    		listDeColasAUsar.add(new Cola());
    	}
    	
    	Mundo mundo = new Mundo(listDeColasAUsar, semaforo);

    	for (int i = 0; i < Configuracion.cantidadTaquillas; i++) {
    		listDeTaquillasAUsar.add(new Taquilla(listDeColasAUsar, mundo, semaforo));
    	}
        
    	for (Taquilla hiloACrear: listDeTaquillasAUsar) {
    		Thread hiloAEmpezar = new Thread(hiloACrear);
    		hiloAEmpezar.start();
    	}
    	System.out.println("Las taquillas han sido abiertas.");
    	
        Thread hiloDeMundo = new Thread(mundo);
        hiloDeMundo.start();
        System.out.println("Clientes están viniendo...");
    	
    }
}
