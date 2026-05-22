import { Component } from '@angular/core';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
 public readonly menuItems = [
    { label: 'Clientes',    route: '/clientes' },
    { label: 'Cuentas',     route: '/cuentas' },
    { label: 'Movimientos', route: '/movimientos' },
    { label: 'Reportes',    route: '/reportes' }
  ];
}
