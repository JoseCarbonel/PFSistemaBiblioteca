import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Biblioteca, Libro, Usuario } from '../servicios/biblioteca';

@Component({
  selector: 'app-prestamo-nuevo',
  imports: [FormsModule],
  templateUrl: './prestamo-nuevo.html'
})
export class PrestamoNuevo implements OnInit {
  private servicio = inject(Biblioteca);

  usuarios = signal<Usuario[]>([]);
  libros = signal<Libro[]>([]);

  // Valores del formulario
  usuarioId: number | null = null;
  libroId: number | null = null;
  dias = 7;

  mensaje = signal('');
  esError = signal(false);

  ngOnInit() {
    this.servicio.getUsuarios().subscribe((data) => this.usuarios.set(data));
    this.cargarLibros();
  }

  cargarLibros() {
    this.servicio.getLibros('').subscribe((data) => this.libros.set(data));
  }

  solicitar() {
    this.servicio.solicitarPrestamo(this.usuarioId!, this.libroId!, this.dias).subscribe({
      next: (p) => {
        this.esError.set(false);
        this.mensaje.set(`Préstamo #${p.id} registrado. Debe devolverlo el ${p.fechaVencimiento}.`);
        this.cargarLibros(); // para ver el stock actualizado en la lista
      },
      error: (err) => {
        this.esError.set(true);
        // err.error.message es el texto que envia el backend (ManejadorErrores)
        this.mensaje.set(err.error?.message ?? 'No se pudo conectar con el servidor');
      }
    });
  }
}