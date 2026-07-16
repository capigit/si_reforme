import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatCardModule } from '@angular/material/card';
import { AuditService } from '../audit.service';
import { AuditLogItem } from '../../../core/models/audit.model';

@Component({
  selector: 'app-audit-list',
  imports: [DatePipe, MatTableModule, MatPaginatorModule, MatProgressSpinnerModule, MatCardModule],
  templateUrl: './audit-list.html',
  styleUrl: './audit-list.scss',
})
export class AuditList implements OnInit {
  private readonly auditService = inject(AuditService);

  readonly displayedColumns = ['dateAction', 'action', 'entite', 'utilisateurId', 'details', 'adresseIp'];
  readonly loading = signal(true);
  readonly logs = signal<AuditLogItem[]>([]);
  readonly totalElements = signal(0);
  readonly pageIndex = signal(0);
  readonly pageSize = signal(25);

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.auditService.list(this.pageIndex(), this.pageSize()).subscribe((page) => {
      this.logs.set(page.content);
      this.totalElements.set(page.totalElements);
      this.loading.set(false);
    });
  }

  onPage(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.load();
  }
}
