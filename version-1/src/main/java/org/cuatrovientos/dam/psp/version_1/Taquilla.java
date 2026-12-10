package org.cuatrovientos.dam.psp.version_1;

import java.util.Random;
import java.util.concurrent.Semaphore;

public class Taquilla implements Runnable{
	Random rnd = new Random();
	Cola cola;
	Mundo mundo;
	Semaphore semaforo;

	public Taquilla(Cola colaAUsar, Mundo mundoAUsar, Semaphore semaforoAUsar) {
		cola = colaAUsar;
		mundo = mundoAUsar;
		semaforo = semaforoAUsar;
	}

	@Override
	public void run() {
		try {
			while (mundo.tiempoAAcabado == false) {
				semaforo.acquire();
				if (mundo.quedanTickets() == false) {
					break;
				}
				if (cola.cantidadDeClientesEnCola > 0) {
					try {
						Thread.sleep(rnd.nextInt(Configuracion.tiempoMinVender, Configuracion.tiempoMaxVender + 1));
						cola.ClienteSeVaDeCola();
						mundo.ticketDado();
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
				semaforo.release();
			}
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
}
