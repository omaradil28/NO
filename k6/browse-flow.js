// k6 browse flow: log in, then look at launches, bookings, one customer's bookings and the quiz.
// Run with the app already started:  k6 run k6/browse-flow.js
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

function named(name) {
    return { tags: { name: name } };
}

export default function () {
    // The account the app creates on startup (ManagerSetup).
    const login = http.post(`${BASE_URL}/login`,
        { email: 'manager@test.com', password: 'Passw0rd1' }, named('POST /login'));
    // A good login redirects to /profile; a bad one stays on /login with status 200.
    check(login, { 'login lands on profile': (r) => r.url.includes('/profile') });

    const launches = http.get(`${BASE_URL}/launches`, named('GET /launches'));
    check(launches, { 'launches are listed': (r) => r.body.includes('Falcon Rideshare 12') });

    const bookings = http.get(`${BASE_URL}/bookings`, named('GET /bookings'));
    check(bookings, { 'bookings page loads': (r) => r.body.includes('Reserve payload space') });

    const filtered = http.get(`${BASE_URL}/bookings?customer=Maxar`, named('GET /bookings?customer'));
    check(filtered, { 'filter finds Maxar': (r) => r.body.includes('<td>Maxar</td>') });

    const quiz = http.get(`${BASE_URL}/quiz`, named('GET /quiz'));
    check(quiz, { 'quiz is shown': (r) => r.body.includes('Apollo launch timeline quiz') });

    sleep(1);
}
