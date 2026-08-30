import { Component, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Navbar } from "./component/navbar/navbar";
import { Footer } from "./component/footer/footer";
import { ToastComponent } from './component/toast/toast';
import { LoadingService } from './service/loading';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, Navbar, Footer, ToastComponent],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  protected readonly title = signal('HealNet');

  constructor(public loadingService: LoadingService) {}
}
