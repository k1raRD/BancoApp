import {
  Component, Input, Output, EventEmitter
} from '@angular/core';

@Component({
  selector: 'app-confirmation-dialog',
  templateUrl: './confirmation-dialog.component.html',
  styleUrls: ['./confirmation-dialog.component.css']
})
export class ConfirmationDialogComponent {
  @Input() title   = '¿Estás seguro?';
  @Input() message = '¿Deseas continuar con esta acción?';
  @Input() confirmText = 'Eliminar';
  @Input() cancelText  = 'Cancelar';
  @Input() visible = false;

  @Output() confirmed = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  confirm(): void {
    this.confirmed.emit();
  }

  cancel(): void {
    this.cancelled.emit();
  }
}
