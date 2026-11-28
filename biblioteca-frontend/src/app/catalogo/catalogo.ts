import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Biblioteca, Libro } from '../servicios/biblioteca';

@Component({
  selector: 'app-catalogo',
  imports: [FormsModule],
  templateUrl: './catalogo.html'
})
export class Catalogo implements OnInit {
  private servicio = inject(Biblioteca);

  titulo = '';
  libros = signal<Libro[]>([]);
  error = signal('');

  // Al abrir la pantalla se carga todo el catalogo
  ngOnInit() {
    this.consultar();
  }

  consultar() {
    this.error.set('');
    this.servicio.getLibros(this.titulo).subscribe({
      next: (data) => this.libros.set(data),
      error: () => this.error.set('No se pudo conectar con el servidor')
    });
  }
}