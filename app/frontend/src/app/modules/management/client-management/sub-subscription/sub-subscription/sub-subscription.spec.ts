import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SubSubscription } from './sub-subscription';

describe('SubSubscription', () => {
  let component: SubSubscription;
  let fixture: ComponentFixture<SubSubscription>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SubSubscription]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SubSubscription);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
