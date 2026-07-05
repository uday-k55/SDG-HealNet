import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CardDoctor } from './card-doctor';

describe('CardDoctor', () => {
  let component: CardDoctor;
  let fixture: ComponentFixture<CardDoctor>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CardDoctor],
    }).compileComponents();

    fixture = TestBed.createComponent(CardDoctor);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
