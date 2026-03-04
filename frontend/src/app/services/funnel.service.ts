import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { FunnelReport } from '../models/funnel.models';

@Injectable({
    providedIn: 'root'
})
export class FunnelService {

    private readonly http = inject(HttpClient);
    private readonly apiUrl = '/api/funnel-stats';

    getFunnelStats(): Observable<FunnelReport> {
        return this.http.get<FunnelReport>(this.apiUrl);
    }
}
