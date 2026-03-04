export interface FunnelStepStats {
    stepName: string;
    uniqueSessions: number;
    dropOffPercentage: number;
}

export interface DropOffDetail {
    sessionId: string;
    lastStep: string;
    deviceType: string;
    timestamp: string;
}

export interface FunnelReport {
    totalStarted: number;
    totalCompleted: number;
    conversionRate: number;
    steps: FunnelStepStats[];
    recentDropOffs: DropOffDetail[];
}
