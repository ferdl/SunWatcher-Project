import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { Kindergarten } from './kindergarten';

describe('Kindergarten', () => {
  let component: Kindergarten;
  let fixture: ComponentFixture<Kindergarten>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Kindergarten],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Kindergarten);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
