package org.cuatrovientos.dam.psp.version_1;

import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class Mundo implements Runnable {
	int asientosLlenos = 0;
	Cola cola;
	Random rnd = new Random();
	ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
	int genteQueSeQuedoSinTicket = 0;
	Semaphore semaforo;
	volatile boolean tiempoAAcabado = false;
	int tiempoTotalQueSeTardoDandoTickets = 0;
	
	public Mundo(Cola cola, Semaphore semaphoroAUsar) {
		this.cola = cola;
		this.semaforo = semaphoroAUsar;
	}
	
	public void run() {
		scheduler.scheduleAtFixedRate(() -> {
			try {
				semaforo.acquire();
				for (int i = 0; i < rnd.nextInt(Configuracion.cantidadMinClientesPorMin, Configuracion.cantidadMaxClientesPorMin); i++) {
					if (asientosLlenos < Configuracion.cantidadAsientos) {
						cola.ClienteVieneACola();
					} else {
						genteQueSeQuedoSinTicket = genteQueSeQuedoSinTicket + 1;
					}
				}
				System.out.println("He puesto clientes en la cola. Ahora hay " + cola.cantidadDeClientesEnCola + " clientes en la cola.");
				semaforo.release();
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
	    }, 0, 1, TimeUnit.MINUTES);
		
		scheduler.schedule(() -> {
			System.out.println(asientosLlenos + " personas vieron la pelicula.");
			System.out.println("Se tardo una media de " + (tiempoTotalQueSeTardoDandoTickets / asientosLlenos) + " segundos para dar cada ticket.");
			System.out.println(genteQueSeQuedoSinTicket + cola.cantidadDeClientesEnCola + " personas se quedaron sin ver la pelicula.");
			tiempoAAcabado = true;
			scheduler.shutdown();
		}, Configuracion.tiempoAntesDePelicula, TimeUnit.MINUTES);
	}
	
	public void ticketDado(int tiempoQueSeTardoEnDarEseTicket) {
		asientosLlenos = asientosLlenos + 1;
		tiempoTotalQueSeTardoDandoTickets = tiempoTotalQueSeTardoDandoTickets + tiempoQueSeTardoEnDarEseTicket;
		System.out.println("Un asiento a sido ocupado. " + asientosLlenos + " asientos ahora estan ocupados.");
	}
	
	public boolean quedanTickets() {
		if (Configuracion.cantidadAsientos == asientosLlenos) {
			return false;
		} else {
			return true;
		}
	}
}
