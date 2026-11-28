import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Biblioteca, Libro, Reserva, Usuario } from '../servicios/biblioteca';

@Component({
  selector: 'app-reservas',
  imports: [FormsModule],
  templateUrl: './reservas.html'
})
export class Reservas implements OnInit {
  private servicio = inject(Biblioteca);

  usuarios = signal<Usuario[]>([]);
  libros = signal<Libro[]>([]);
  reservas = signal<Reserva[]>([]);

  usuarioId: number | null = null;
  libroId: number | null = null;

  mensaje = signal('');
  esError = signal(false);

  ngOnInit() {
    this.servicio.getUsuarios().subscribe((data) => this.usuarios.set(data));
    this.servicio.getLibros('').subscribe((data) => this.libros.set(data));
  }

  // Se llama al elegir un usuario y despues de cada accion
  cargarReservas() {
    if (this.usuarioId == null) return;
    this.servicio.getReservas(this.usuarioId).subscribe((data) => this.reservas.set(data));
  }

  reservar() {
    this.servicio.crearReserva(this.usuarioId!, this.libroId!).subscribe({
      next: (r) => {
        this.mostrar(`Reserva #${r.id} registrada. Está en cola de espera.`, false);
        this.cargarReservas();
      },
      error: (err) => this.mostrar(err.error?.message ?? 'No se pudo conectar con el servidor', true)
    });
  }

  cancelar(r: Reserva) {
    this.servicio.cancelarReserva(r.id).subscribe({
      next: () => {
        this.mostrar('Reserva cancelada', false);
        this.cargarReservas();
      },
      error: (err) => this.mostrar(err.error?.message ?? 'No se pudo cancelar', true)
    });
  }

  private mostrar(texto: string, error: boolean) {
    this.mensaje.set(texto);
    this.esError.set(error);
  }
}