package org.cuatrovientos.dam.psp.version_2;

import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class Mundo implements Runnable {
	int tiempoTotalQueSeTardoDandoTickets = 0;
	int genteQueSeQuedoSinTicket = 0;
	int asientosLlenos = 0;
	volatile boolean tiempoAAcabado = false;
	Random rnd = new Random();
	Semaphore semaforo;
	ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
	List<Cola> listaDeColasConEspacio;
	List<Cola> listaDeColas;
	
	
	public Mundo(List<Cola> listDeColasAUsar, Semaphore semaphoroAUsar) {
		this.listaDeColas = listDeColasAUsar;
		this.semaforo = semaphoroAUsar;
	}
	
	public void run() {
		scheduler.scheduleAtFixedRate(() -> {
			try {
				semaforo.acquire();
				for (int i = 0; i < rnd.nextInt(Configuracion.cantidadMinClientesPorMin, Configuracion.cantidadMaxClientesPorMin); i++) {
					if (asientosLlenos < Configuracion.cantidadAsientos) {
						listaDeColasConEspacio = listaDeColas.stream().filter(cola -> cola.cantidadDeClientesEnCola < Configuracion.cantidadMaxPersonasCola).toList();
						if (listaDeColasConEspacio.isEmpty() == true) {
							genteQueSeQuedoSinTicket = genteQueSeQuedoSinTicket + 1;
						} else {
							listaDeColasConEspacio.get(rnd.nextInt(0, listaDeColasConEspacio.size())).ClienteVieneACola();
						}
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
			System.out.println(asientosLlenos + " personas vieron la película.");
			System.out.println("Se tardó una media de " + (tiempoTotalQueSeTardoDandoTickets / asientosLlenos) + " segundos para dar cada ticket.");
			for (Cola colaMirando: listaDeColas) {
				genteQueSeQuedoSinTicket = genteQueSeQuedoSinTicket + colaMirando.cantidadDeClientesEnCola;
			}
			System.out.println(genteQueSeQuedoSinTicket + " personas se quedaron sin ver la película.");
			tiempoAAcabado = true;
			scheduler.shutdown();
		}, Configuracion.tiempoAntesDePelicula, TimeUnit.MINUTES);
	}
	
	public void ticketDado(int tiempoQueSeTardoEnDarEseTicket) {
		asientosLlenos = asientosLlenos + 1;
		tiempoTotalQueSeTardoDandoTickets = tiempoTotalQueSeTardoDandoTickets + tiempoQueSeTardoEnDarEseTicket;
		System.out.print("Un asiento ha sido ocupado. " + asientosLlenos);
		if (asientosLlenos != 1) {
			System.out.println(" asientos ahora están ocupados.");
		} else {
			System.out.println(" asiento ahora está ocupado.");
		}
	}
	
	public boolean quedanTickets() {
		if (Configuracion.cantidadAsientos == asientosLlenos) {
			return false;
		} else {
			return true;
		}
	}
}
