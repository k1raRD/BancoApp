import { NgModule } from '@angular/core';

import { MovimientosRoutingModule } from './movimientos-routing.module';
import { MovimientosListComponent } from './movimientos-list/movimientos-list.component';
import { MovimientosFormComponent } from './movimientos-form/movimientos-form.component';
import { SharedModule } from '../../shared/shared.module';


@NgModule({
  declarations: [
    MovimientosListComponent,
    MovimientosFormComponent
  ],
  imports: [
    SharedModule,
    MovimientosRoutingModule
  ]
})
export class MovimientosModule { }
