// k6 money flow: quote -> book (20% deposit) -> pay the balance -> cancel (refund).
// Run with the app already started:  k6 run k6/money-flow.js
import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

export const options = {
    stages: [
        { duration: '30s', target: 10 },
        { duration: '1m', target: 10 },
        { duration: '30s', target: 0 },
    ],
    thresholds: {
        http_req_duration: ['p(95)<500'],
        http_req_failed: ['rate<0.01'],
        checks: ['rate>0.99'],
    },
    summaryTrendStats: ['avg', 'med', 'p(90)', 'p(95)', 'max'],
};

// "name" groups requests in the k6 output, so every booking id is not listed separately.
function named(name) {
    return { tags: { name: name } };
}

export default function () {
    // A new customer every time, so each iteration only touches its own booking.
    const customer = `k6-${__VU}-${__ITER}-${Math.floor(Math.random() * 100000)}`;
    // Launch 1 is Falcon Rideshare 12 (500 kg, more than 90 days away).
    const form = { customerName: customer, launchId: '1', massKg: '1', sizeUnits: '1', orbit: 'LEO' };

    // The app reports errors as a message on the page with status 200 after a redirect,
    // so every check reads the page text and not only the status code.
    const quote = http.post(`${BASE_URL}/bookings/quote`, form, named('POST /bookings/quote'));
    check(quote, { 'quote is shown': (r) => r.body.includes(`Quote for ${customer}`) });

    const created = http.post(`${BASE_URL}/bookings/create`, form, named('POST /bookings/create'));
    check(created, { 'booking is created': (r) => r.body.includes('Booking created. 20% deposit charged.') });

    // The booking id is in the table cell right before the customer name.
    const list = http.get(`${BASE_URL}/bookings?customer=${customer}`, named('GET /bookings?customer'));
    const match = list.body.match(new RegExp(`<td>(\\d+)</td>\\s*<td>${customer}</td>`));
    const found = check(list, { 'booking row is found': () => match !== null });
    if (!found) {
        sleep(1);
        return;
    }
    const id = match[1];

    const paid = http.post(`${BASE_URL}/bookings/${id}/pay`, null, named('POST /bookings/{id}/pay'));
    check(paid, { 'balance is paid': (r) => r.body.includes('Balance paid.') });

    // Cancelling frees the capacity, so the launch does not fill up during the run.
    const cancelled = http.post(`${BASE_URL}/bookings/${id}/cancel`, null, named('POST /bookings/{id}/cancel'));
    check(cancelled, { 'booking is cancelled': (r) => r.body.includes('Booking cancelled.') });

    sleep(1);
}
