import { httpResource } from '@angular/common/http';
import { Component, computed } from '@angular/core';

interface Health {
  status: string;
}

@Component({
  selector: 'app-backend-status',
  templateUrl: './backend-status.html',
  styleUrl: './backend-status.scss',
})
export class BackendStatus {
  private readonly health = httpResource<Health>(() => '/actuator/health');

  protected readonly status = computed(() => {
    if (this.health.isLoading()) {
      return 'checking';
    }
    // hasValue() must come first: reading value() after a failed request throws.
    return this.health.hasValue() && this.health.value().status === 'UP' ? 'up' : 'unavailable';
  });
}
