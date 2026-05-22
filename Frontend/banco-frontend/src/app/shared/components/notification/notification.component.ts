import { Component, OnInit, OnDestroy } from '@angular/core';
import { Subscription } from 'rxjs';
import { Notification, NotificationService } from './notification.service';

@Component({
  selector: 'app-notification',
  templateUrl: './notification.component.html',
  styleUrls: ['./notification.component.css']
})
export class NotificationComponent implements OnInit, OnDestroy {
  notifications: Notification[] = [];
  private sub!: Subscription;

  constructor(private readonly notificationService: NotificationService) {}

  ngOnInit(): void {
    this.sub = this.notificationService.notifications$
      .subscribe(n => this.notifications = n);
  }

  ngOnDestroy(): void {
    this.sub.unsubscribe();
  }

  remove(id: number): void {
    this.notificationService.remove(id);
  }
}
