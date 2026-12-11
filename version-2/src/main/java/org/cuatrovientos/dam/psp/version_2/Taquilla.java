package org.cuatrovientos.dam.psp.version_2;

import java.util.List;
import java.util.Random;
import java.util.concurrent.Semaphore;

public class Taquilla implements Runnable {
	int tiempoQueSePasaVendiendoUnTicket;
	Random rnd = new Random();
	List<Cola> listaDeColas;
	List<Cola> listaDeColasConGente;
	Cola colaALaQueDarTicket;
	Semaphore semaforo;
	Mundo mundo;

	public Taquilla(List<Cola> listaDeColaAUsar, Mundo mundoAUsar, Semaphore semaforoAUsar) {
		listaDeColas = listaDeColaAUsar;
		mundo = mundoAUsar;
		semaforo = semaforoAUsar;
	}

	public void run() {
		try {
			while (mundo.tiempoAAcabado == false) {
				if (mundo.quedanTickets() == false) {
					break;
				}
				semaforo.acquire();
				listaDeColasConGente = listaDeColas.stream().filter(cola -> cola.cantidadDeClientesEnCola > 0).toList();
				if (listaDeColasConGente.isEmpty() == false) {
					try {
						semaforo.release();
						tiempoQueSePasaVendiendoUnTicket = rnd.nextInt(Configuracion.tiempoMinVender, Configuracion.tiempoMaxVender + 1);
						Thread.sleep(tiempoQueSePasaVendiendoUnTicket * 1000);
						semaforo.acquire();
						colaALaQueDarTicket = listaDeColasConGente.get(rnd.nextInt(0, listaDeColasConGente.size()));
						if (colaALaQueDarTicket.cantidadDeClientesEnCola > 0 && mundo.tiempoAAcabado == false) {
							colaALaQueDarTicket.ClienteSeVaDeCola();
							mundo.ticketDado(tiempoQueSePasaVendiendoUnTicket);
						} else if (mundo.tiempoAAcabado == true) {
							semaforo.release();
							System.out.println("El trabajador paró de vender los tickets, ya que la película ya empezó. Se quedó un poco más de tiempo para dar un último ticket solo para que el cliente no lo comprara...");
							break;
						}
						semaforo.release();
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				} else {
					semaforo.release();
				}
			}
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
}