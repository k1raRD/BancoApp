import { TestBed, fakeAsync, tick } from '@angular/core/testing';
import { NotificationService } from './notification.service';

describe('NotificationService', () => {
  let service: NotificationService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [NotificationService]
    });
    service = TestBed.inject(NotificationService);
  });

  it('debe crearse', () => {
    expect(service).toBeTruthy();
  });

  it('debe agregar notificación de éxito', () => {
    service.success('Operación exitosa');
    service.notifications$.subscribe(notifs => {
      expect(notifs.length).toBe(1);
      expect(notifs[0].type).toBe('success');
      expect(notifs[0].message).toBe('Operación exitosa');
    });
  });

  it('debe agregar notificación de error', () => {
    service.error('Algo salió mal');
    service.notifications$.subscribe(notifs => {
      expect(notifs[0].type).toBe('error');
    });
  });

  it('debe remover notificación por id', () => {
    service.success('Test');
    service.notifications$.subscribe(notifs => {
      const id = notifs[0]?.id;
      if (id) {
        service.remove(id);
        service.notifications$.subscribe(updated => {
          expect(updated.length).toBe(0);
        });
      }
    });
  });

  it('debe auto-remover notificación después de 3500ms', fakeAsync(() => {
    service.success('Auto remove');
    tick(3500);
    service.notifications$.subscribe(notifs => {
      expect(notifs.length).toBe(0);
    });
  }));
});
