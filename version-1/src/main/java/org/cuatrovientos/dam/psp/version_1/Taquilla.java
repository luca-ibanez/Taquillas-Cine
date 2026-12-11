package org.cuatrovientos.dam.psp.version_1;

import java.util.Random;
import java.util.concurrent.Semaphore;

public class Taquilla implements Runnable {
	int tiempoQueSePasaVendiendoUnTicket;
	Semaphore semaforo;
	Mundo mundo;
	Cola cola;
	Random rnd = new Random();

	public Taquilla(Cola colaAUsar, Mundo mundoAUsar, Semaphore semaforoAUsar) {
		cola = colaAUsar;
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
				if (cola.cantidadDeClientesEnCola > 0) {
					try {
						semaforo.release();
						tiempoQueSePasaVendiendoUnTicket = rnd.nextInt(Configuracion.tiempoMinVender, Configuracion.tiempoMaxVender + 1);
						Thread.sleep(tiempoQueSePasaVendiendoUnTicket * 1000);
						semaforo.acquire();
						if (cola.cantidadDeClientesEnCola > 0 && mundo.tiempoAAcabado == false) {
							cola.ClienteSeVaDeCola();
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
