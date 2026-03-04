import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration, ChartData } from 'chart.js';
import { Chart, registerables } from 'chart.js';
import { FunnelService } from '../services/funnel.service';
import { FunnelReport, DropOffDetail, FunnelStepStats } from '../models/funnel.models';

Chart.register(...registerables);

const STEP_LABELS: Record<string, string> = {
    'KYC_STARTED': 'KYC Started',
    'SCORING_APPROVED': 'Scoring Approved',
    'SIGNATURE_PENDING': 'Signature Pending',
    'COMPLETED': 'Completed'
};

@Component({
    selector: 'app-dashboard',
    standalone: true,
    imports: [CommonModule, BaseChartDirective],
    templateUrl: './dashboard.html',
})
export class DashboardComponent implements OnInit {

    private readonly funnelService = inject(FunnelService);

    report = signal<FunnelReport | null>(null);
    loading = signal(true);
    error = signal<string | null>(null);

    chartData = signal<ChartData<'bar'>>({ labels: [], datasets: [] });
    chartOptions: ChartConfiguration<'bar'>['options'] = {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
            legend: { display: false },
            tooltip: {
                backgroundColor: 'rgba(255, 255, 255, 0.95)',
                titleColor: '#1e293b',
                bodyColor: '#475569',
                borderColor: 'rgba(99, 102, 241, 0.1)',
                borderWidth: 1,
                cornerRadius: 8,
                padding: 12,
                callbacks: {
                    label: (ctx) => `${ctx.parsed.y} sessions`
                }
            }
        },
        scales: {
            y: {
                beginAtZero: true,
                grid: { color: 'rgba(148, 163, 184, 0.1)' },
                ticks: { color: '#64748b' }
            },
            x: {
                grid: { display: false },
                ticks: { color: '#64748b' }
            }
        }
    };

    ngOnInit(): void {
        this.funnelService.getFunnelStats().subscribe({
            next: (data) => {
                this.report.set(data);
                this.buildChart(data.steps);
                this.loading.set(false);
            },
            error: (err) => {
                this.error.set('Failed to load funnel data. Is the backend running?');
                this.loading.set(false);
                console.error(err);
            }
        });
    }

    formatStepName(step: string): string {
        return STEP_LABELS[step] ?? step.replace(/_/g, ' ');
    }

    getDropOffColor(percentage: number): string {
        if (percentage >= 30) return 'text-red-400';
        if (percentage >= 15) return 'text-amber-400';
        return 'text-emerald-400';
    }

    getDeviceIcon(device: string): string {
        switch (device?.toUpperCase()) {
            case 'MOBILE': return '📱';
            case 'TABLET': return '📟';
            default: return '💻';
        }
    }

    private buildChart(steps: FunnelStepStats[]): void {
        const labels = steps.map(s => this.formatStepName(s.stepName));
        const data = steps.map(s => s.uniqueSessions);

        const gradient = [
            'rgba(99, 102, 241, 0.8)',
            'rgba(139, 92, 246, 0.8)',
            'rgba(236, 72, 153, 0.8)',
            'rgba(244, 114, 182, 0.8)',
        ];

        this.chartData.set({
            labels,
            datasets: [{
                data,
                backgroundColor: gradient.slice(0, data.length),
                borderColor: gradient.map(c => c.replace('0.8', '1')),
                borderWidth: 2,
                borderRadius: 8,
                borderSkipped: false,
            }]
        });
    }
}
