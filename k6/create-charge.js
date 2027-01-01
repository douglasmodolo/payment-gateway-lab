import http from 'k6/http';
import { check } from 'k6';

export const options = {
    vus: 1,
    duration: '10s',
    summaryTrendStats: ['avg', 'med', 'p(95)', 'p(99)', 'max'],
};

export default function () {
    const body = JSON.stringify({ "amountInCents": 5000, "customerName": "Ana", "description": "Book" });
    const params = { headers: { 'Content-Type': 'application/json' } };

    const res = http.post('http://localhost:8080/charges', body, params);

    check(res, { 'status is 201': (r) => r.status === 201 });
}