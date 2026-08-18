import { Component, OnInit, OnDestroy, ViewChild, ElementRef, AfterViewChecked } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ChatService } from '../../service/chat';
import { UserService } from '../../service/user';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-chat',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './chat.html',
  styleUrl: './chat.css',
})
export class Chat implements OnInit, OnDestroy, AfterViewChecked {
  @ViewChild('messagesContainer') private messagesContainer!: ElementRef;

  prescriptionId!: number;
  messages: any[] = [];
  newMessage = '';
  isSending = false;
  isLoading = true;
  currentUserRole: string = '';
  currentUserName: string = '';
  otherPartyName: string = '';

  private pollInterval: any;
  private lastTimestamp: string = '';
  private shouldScroll = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private chatService: ChatService,
    private userService: UserService
  ) {}

  ngOnInit(): void {
    this.currentUserRole = this.userService.getRole() || '';
    this.currentUserName = this.userService.getFirstName() || 'You';

    const paramId = this.route.snapshot.paramMap.get('appointmentId') || this.route.snapshot.paramMap.get('prescriptionId');
    this.prescriptionId = paramId ? +paramId : 0;

    this.loadMessages();

    // Poll for new messages every 3 seconds
    this.pollInterval = setInterval(() => {
      this.pollNewMessages();
    }, 3000);
  }

  ngOnDestroy(): void {
    if (this.pollInterval) {
      clearInterval(this.pollInterval);
    }
  }

  ngAfterViewChecked(): void {
    if (this.shouldScroll) {
      this.scrollToBottom();
      this.shouldScroll = false;
    }
  }

  loadMessages() {
    this.isLoading = true;
    this.chatService.getMessages(this.prescriptionId).subscribe({
      next: (data) => {
        this.messages = data;
        this.isLoading = false;
        this.shouldScroll = true;

        if (data.length > 0) {
          this.lastTimestamp = data[data.length - 1].sentAt;
          this.setOtherPartyName(data);
        }
      },
      error: (err) => {
        console.error('Failed to load messages', err);
        this.isLoading = false;
      }
    });
  }

  pollNewMessages() {
    if (!this.lastTimestamp) {
      // No messages yet, just reload all
      this.chatService.getMessages(this.prescriptionId).subscribe({
        next: (data) => {
          if (data.length > this.messages.length) {
            this.messages = data;
            this.lastTimestamp = data[data.length - 1].sentAt;
            this.shouldScroll = true;
            this.setOtherPartyName(data);
          }
        }
      });
      return;
    }

    this.chatService.getNewMessages(this.prescriptionId, this.lastTimestamp).subscribe({
      next: (newMsgs) => {
        if (newMsgs.length > 0) {
          this.messages.push(...newMsgs);
          this.lastTimestamp = newMsgs[newMsgs.length - 1].sentAt;
          this.shouldScroll = true;
        }
      }
    });
  }

  sendMessage() {
    if (!this.newMessage.trim()) return;

    this.isSending = true;
    const content = this.newMessage.trim();
    this.newMessage = '';

    this.chatService.sendMessage(this.prescriptionId, content).subscribe({
      next: (msg) => {
        this.messages.push(msg);
        this.lastTimestamp = msg.sentAt;
        this.isSending = false;
        this.shouldScroll = true;
      },
      error: (err) => {
        console.error('Failed to send message', err);
        this.newMessage = content; // restore the message
        this.isSending = false;
      }
    });
  }

  onKeyDown(event: KeyboardEvent) {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault();
      this.sendMessage();
    }
  }

  isMyMessage(msg: any): boolean {
    return msg.senderRole === this.currentUserRole;
  }

  getSenderDisplayName(msg: any): string {
    if (!msg.sender) return 'Unknown';
    if (msg.senderRole === 'DOCTOR') {
      return `Dr. ${msg.sender.firstName} ${msg.sender.lastName}`;
    }
    return `${msg.sender.firstName} ${msg.sender.lastName}`;
  }

  formatTime(dateStr: string): string {
    const date = new Date(dateStr);
    return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  }

  formatDate(dateStr: string): string {
    const date = new Date(dateStr);
    const today = new Date();
    const yesterday = new Date(today);
    yesterday.setDate(yesterday.getDate() - 1);

    if (date.toDateString() === today.toDateString()) return 'Today';
    if (date.toDateString() === yesterday.toDateString()) return 'Yesterday';
    return date.toLocaleDateString([], { month: 'short', day: 'numeric', year: 'numeric' });
  }

  shouldShowDateSeparator(index: number): boolean {
    if (index === 0) return true;
    const prevDate = new Date(this.messages[index - 1].sentAt).toDateString();
    const currDate = new Date(this.messages[index].sentAt).toDateString();
    return prevDate !== currDate;
  }

  goBack() {
    const role = this.currentUserRole;
    if (role === 'PATIENT') {
      this.router.navigate(['/dashboard/patient']);
    } else if (role === 'DOCTOR') {
      this.router.navigate(['/dashboard/doctor']);
    } else {
      this.router.navigate(['/']);
    }
  }

  private setOtherPartyName(messages: any[]) {
    for (const msg of messages) {
      if (msg.senderRole !== this.currentUserRole && msg.sender) {
        if (msg.senderRole === 'DOCTOR') {
          this.otherPartyName = `Dr. ${msg.sender.firstName} ${msg.sender.lastName}`;
        } else {
          this.otherPartyName = `${msg.sender.firstName} ${msg.sender.lastName}`;
        }
        return;
      }
    }
    // Fallback: use appointment or prescription info
    if (messages.length > 0) {
      const firstMsg = messages[0];
      if (this.currentUserRole === 'PATIENT') {
        const doc = firstMsg.appointment?.doctor || firstMsg.prescription?.doctor;
        if (doc) this.otherPartyName = `Dr. ${doc.firstName} ${doc.lastName}`;
      } else if (this.currentUserRole === 'DOCTOR') {
        const pat = firstMsg.appointment?.patient || firstMsg.prescription?.patient;
        if (pat) this.otherPartyName = `${pat.firstName} ${pat.lastName}`;
      }
    }
  }

  private scrollToBottom(): void {
    try {
      if (this.messagesContainer) {
        this.messagesContainer.nativeElement.scrollTop = this.messagesContainer.nativeElement.scrollHeight;
      }
    } catch (err) {}
  }
}
