import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-simple-page',
  standalone: true,
  templateUrl: './simple-page.component.html'
})
export class SimplePageComponent {
  private readonly route = inject(ActivatedRoute);

  get title(): string {
    return (this.route.snapshot.data['title'] as string | undefined) ?? 'Page';
  }

  get description(): string {
    return (this.route.snapshot.data['description'] as string | undefined) ?? 'This section is being prepared.';
  }
}
