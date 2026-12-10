package org.cuatrovientos.dam.psp.version_1;

import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class Mundo implements Runnable {
	//Esta tiene que generar clientes y mandarlos a colas. Tambien contar el tiempo para cada cuanto mandar gente y cuando cerrar
	int asientosLlenos = 0;
	Cola cola;
	Random rnd = new Random();
	ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
	int genteQueSeQuedoSinTicket = 0;
	Semaphore semaforo;
	volatile boolean tiempoAAcabado = false;
	
	public Mundo(Cola cola, Semaphore semaphoroAUsar) {
		this.cola = cola;
		this.semaforo = semaphoroAUsar;
	}
	
	
	@Override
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
				semaforo.release();
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
	    }, 0, 1, TimeUnit.MINUTES);
		
		scheduler.schedule(() -> {
			System.out.println(asientosLlenos + " personas vieron la pelicula.");
			System.out.println(genteQueSeQuedoSinTicket + cola.cantidadDeClientesEnCola + " personas se quedaron sin ver la pelicula.");
			scheduler.shutdown();
		}, Configuracion.tiempoAntesDePelicula, TimeUnit.MINUTES);
	}
	
	public void ticketDado() {
		asientosLlenos = asientosLlenos + 1;
	}
	
	public boolean quedanTickets() {
		if (Configuracion.cantidadAsientos == asientosLlenos) {
			return false;
		} else {
			return true;
		}
	}
}
