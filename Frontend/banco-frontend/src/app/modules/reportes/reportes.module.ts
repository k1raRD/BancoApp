import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { ReportesRoutingModule } from './reportes-routing.module';
import { ReportesListComponent } from './reportes-list/reportes-list.component';
import { SharedModule } from '../../shared/shared.module';


@NgModule({
  declarations: [
    ReportesListComponent
  ],
  imports: [
    SharedModule,
    ReportesRoutingModule
  ]
})
export class ReportesModule { }
