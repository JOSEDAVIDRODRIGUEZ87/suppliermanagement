import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ManualForm } from './manual-form';

describe('ManualForm', () => {
  let component: ManualForm;
  let fixture: ComponentFixture<ManualForm>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ManualForm],
    }).compileComponents();

    fixture = TestBed.createComponent(ManualForm);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
