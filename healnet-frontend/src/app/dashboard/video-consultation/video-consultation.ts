import { Component, OnInit, OnDestroy } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { AppointmentService } from '../../service/appointment';
import { UserService } from '../../service/user';
import { CommonModule } from '@angular/common';

declare var JitsiMeetExternalAPI: any;

@Component({
  selector: 'app-video-consultation',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './video-consultation.html',
  styleUrl: './video-consultation.css'
})
export class VideoConsultation implements OnInit, OnDestroy {
  appointmentId!: number;
  appointment: any = null;
  loading = true;
  errorMsg = '';
  currentUserRole = '';
  currentUserName = '';
  jitsiApi: any = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private appointmentService: AppointmentService,
    private userService: UserService
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('appointmentId');
    if (!idParam) {
      this.errorMsg = 'Invalid appointment ID.';
      this.loading = false;
      return;
    }
    this.appointmentId = +idParam;
    this.currentUserRole = this.userService.getRole() || '';
    this.currentUserName = this.userService.getFirstName() || 'User';

    this.loadAppointmentDetails();
  }

  loadAppointmentDetails(): void {
    const fetchObs = this.currentUserRole === 'DOCTOR' 
      ? this.appointmentService.getDoctorAppointments()
      : this.appointmentService.getPatientAppointments();

    fetchObs.subscribe({
      next: (appts) => {
        this.appointment = appts.find(a => a.id === this.appointmentId);
        if (!this.appointment) {
          this.errorMsg = 'Appointment not found or you are not authorized to view it.';
          this.loading = false;
          return;
        }

        if (this.appointment.status !== 'CONFIRMED' && this.appointment.status !== 'PAID') {
          this.errorMsg = `Cannot join video call. Appointment status is: ${this.appointment.status}`;
          this.loading = false;
          return;
        }

        if (!this.appointment.meetingRoomName) {
          this.errorMsg = 'Meeting room not generated yet.';
          this.loading = false;
          return;
        }

        this.loading = false;
        setTimeout(() => {
          this.initializeJitsi();
        }, 100);
      },
      error: (err) => {
        this.errorMsg = 'Failed to load appointment details.';
        this.loading = false;
      }
    });
  }

  initializeJitsi(): void {
    try {
      const domain = 'meet.jit.si';
      const options = {
        roomName: this.appointment.meetingRoomName,
        width: '100%',
        height: '100%',
        parentNode: document.querySelector('#jitsi-container'),
        userInfo: {
          displayName: this.currentUserName
        },
        configOverwrite: {
          startWithAudioMuted: false,
          startWithVideoMuted: false,
          prejoinPageEnabled: false
        },
        interfaceConfigOverwrite: {
          TOOLBAR_BUTTONS: [
            'microphone', 'camera', 'closedcaptions', 'desktop', 'embedmeeting', 'fullscreen',
            'fodeviceselection', 'hangup', 'profile', 'chat', 'recording',
            'livestreaming', 'etherpad', 'sharedvideo', 'settings', 'raisehand',
            'videoquality', 'filmstrip', 'invite', 'feedback', 'stats', 'shortcuts',
            'tileview', 'videobackgroundblur', 'download', 'help', 'mute-everyone',
            'security'
          ]
        }
      };

      this.jitsiApi = new JitsiMeetExternalAPI(domain, options);

      this.jitsiApi.addEventListener('videoConferenceLeft', () => {
        this.leaveCall();
      });
    } catch (e) {
      console.error('Failed to load Jitsi API', e);
      this.errorMsg = 'Could not load the Jitsi Meet video interface. Please verify you are online.';
    }
  }

  openExternalCall(): void {
    if (this.appointment?.meetingRoomName) {
      window.open(`https://meet.jit.si/${this.appointment.meetingRoomName}`, '_blank');
    }
  }

  leaveCall(): void {
    if (this.jitsiApi) {
      this.jitsiApi.dispose();
    }
    const dashboard = this.currentUserRole === 'DOCTOR' ? '/dashboard/doctor' : '/dashboard/patient';
    this.router.navigate([dashboard]);
  }

  ngOnDestroy(): void {
    if (this.jitsiApi) {
      this.jitsiApi.dispose();
    }
  }
}
