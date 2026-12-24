import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { BackendStatus } from './backend-status';

describe('BackendStatus', () => {
  let fixture: ComponentFixture<BackendStatus>;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClientTesting()] });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(BackendStatus);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  const text = () => (fixture.nativeElement as HTMLElement).textContent?.trim();

  it('shows that the check is in progress', () => {
    http.expectOne('/actuator/health');

    expect(text()).toBe('Checking backend…');
  });

  it('shows that the backend is up', async () => {
    http.expectOne('/actuator/health').flush({ status: 'UP' });
    await fixture.whenStable();

    expect(text()).toBe('Backend is up');
  });

  it('shows that the backend is unavailable when it reports DOWN', async () => {
    http
      .expectOne('/actuator/health')
      .flush({ status: 'DOWN' }, { status: 503, statusText: 'Service Unavailable' });
    await fixture.whenStable();

    expect(text()).toBe('Backend is unavailable');
  });

  it('shows that the backend is unavailable when it cannot be reached', async () => {
    http.expectOne('/actuator/health').error(new ProgressEvent('error'));
    await fixture.whenStable();

    expect(text()).toBe('Backend is unavailable');
  });
});
