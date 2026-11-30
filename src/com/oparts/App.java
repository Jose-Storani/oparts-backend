package com.oparts;

import com.oparts.model.Estadistica;
import com.oparts.model.Personaje;
import com.oparts.repository.PersonajeRepository;
import com.oparts.service.PersonajeService;
import com.oparts.ui.MenuPersonaje;


public class App {
  public static void main(String[] args) {
    PersonajeRepository repo = new PersonajeRepository();
    PersonajeService servicio = new PersonajeService(repo);
    MenuPersonaje menu = new MenuPersonaje(servicio);
    menu.iniciar();

}
}
