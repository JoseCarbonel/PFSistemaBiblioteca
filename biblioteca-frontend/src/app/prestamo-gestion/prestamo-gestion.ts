import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Biblioteca, Prestamo, Usuario } from '../servicios/biblioteca';

@Component({
  selector: 'app-prestamo-gestion',
  imports: [FormsModule],
  templateUrl: './prestamo-gestion.html'
})
export class PrestamoGestion implements OnInit {
  private servicio = inject(Biblioteca);

  usuarios = signal<Usuario[]>([]);
  prestamos = signal<Prestamo[]>([]);
  usuarioId: number | null = null;

  mensaje = signal('');
  esError = signal(false);

  ngOnInit() {
    this.servicio.getUsuarios().subscribe((data) => this.usuarios.set(data));
  }

  consultar() {
    this.servicio.getPrestamos(this.usuarioId!).subscribe({
      next: (data) => this.prestamos.set(data),
      error: () => this.mostrar('No se pudo conectar con el servidor', true)
    });
  }

  devolver(p: Prestamo) {
    this.servicio.devolverPrestamo(p.id).subscribe({
      next: (res) => {
        if (res.multa > 0) {
          this.mostrar(`Libro devuelto con una multa de S/ ${res.multa.toFixed(2)}`, true);
        } else {
          this.mostrar('Libro devuelto sin multa', false);
        }
        this.consultar(); // refresca la tabla
      },
      error: (err) => this.mostrar(err.error?.message ?? 'No se pudo devolver', true)
    });
  }

  private mostrar(texto: string, error: boolean) {
    this.mensaje.set(texto);
    this.esError.set(error);
  }
}