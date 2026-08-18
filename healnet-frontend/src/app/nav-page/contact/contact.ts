import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ToastService } from '../../service/toast';

@Component({
  selector: 'app-contact',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './contact.html',
  styleUrl: './contact.css',
})
export class Contact {
  formEmail: string = '';
  formMessage: string = '';

  constructor(private toastService: ToastService) {}

  onSubmitForm(event: Event): void {
    event.preventDefault();
    if (!this.formEmail || !this.formMessage) {
      this.toastService.warning('Please enter your email and message.');
      return;
    }
    this.toastService.success('Thank you! Your message has been sent successfully.');
    this.formEmail = '';
    this.formMessage = '';
  }
}
