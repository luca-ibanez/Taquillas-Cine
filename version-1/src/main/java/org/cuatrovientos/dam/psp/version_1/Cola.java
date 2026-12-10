package org.cuatrovientos.dam.psp.version_1;

public class Cola {
	
	public Cola() {
	}

	int cantidadDeClientesEnCola = 0;
	
	public void ClienteVieneACola() {
		cantidadDeClientesEnCola = cantidadDeClientesEnCola + 1;
	}
	
	public void ClienteSeVaDeCola() {
		cantidadDeClientesEnCola = cantidadDeClientesEnCola - 1;
		//Razon de porque no llama al Mundo desde aqui es que no le puedo dar la referencia al mundo al crearlo. (Al crear el Mundo se le pasa la cola)
	}
	
}
