import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-card-doctor',
  imports: [CommonModule],
  templateUrl: './card-doctor.html',
  styleUrl: './card-doctor.css',
})
export class CardDoctor {
  @Input() doctors: any[] = [];
}
