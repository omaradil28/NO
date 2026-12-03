# OrbitBook – Milestone 3 Performance Testing (k6)

## Flows tested

| Script | What one iteration does |
|---|---|
| `k6/money-flow.js` (money moves) | Get a quote, book (20% deposit charged), find the booking, pay the balance, cancel (refund) |
| `k6/browse-flow.js` | Log in, list launches, list all bookings, filter bookings by one customer, open the quiz |

Both use the same load profile: ramp to 10 virtual users over 30 s, hold for 1 minute, ramp down over 30 s, with a 1 s pause per iteration.

## Thresholds and results

| Metric | Threshold | Money flow | Browse flow |
|---|---|---|---|
| Median response time (p50) | – | 10.36 ms | 4.20 ms |
| 95th percentile (p95) | under 500 ms | 220.55 ms (pass) | 10.08 ms (pass) |
| Error rate | under 1% | 0.00% of 5499 requests (pass) | 0.00% of 5340 requests (pass) |
| Checks passed | over 99% | 3055 of 3055 (pass) | 4450 of 4450 (pass) |
| Requests per second | – | 45.3 | 44.4 |
| Iterations | – | 611 | 890 |
| Data received | – | 983 MB | 22 MB |

## CPU and RAM during the runs

| Measure | Money flow (average / max) | Browse flow (average / max) |
|---|---|---|
| App CPU (share of all 22 logical cores) | 11.6% / 24.8% | 1.0% / 1.9% |
| App memory (working set) | 537 MB / 644 MB | 266 MB / 284 MB |
| Whole machine CPU | 16.3% / 51.0% | 5.8% / 17.0% |
| Whole machine RAM used | 71.3% / 72.8% | 68.7% / 69.3% |

Test machine: Intel Core Ultra 9 185H (16 cores, 22 threads), 15.5 GB RAM, Windows 11, JDK 21, k6 2.4.0. The laptop was on battery, and k6 ran on the same machine as the app. The app was restarted before each flow so both started with the same data. Run on 2 December 2026.

## What the results mean

- All thresholds passed in both flows.
- In the money flow the median is low (10 ms) but the 95th percentile is about 20 times higher (221 ms). The likely cause is the bookings page: after a quote, booking, payment or cancellation the app redirects to `/bookings`, which lists **every** booking. Cancelled bookings stay in the list, so the page keeps growing during the run (611 bookings by the end). This is why the money flow received 983 MB and the browse flow only 22 MB.
- If the app were used for longer, this page would keep getting slower. Showing the bookings in pages, or only the current customer's bookings, would be the change to make. It was not made for this milestone.

## What each check means

The app reports a refused action as a message on a normal page (status 200), so a status code alone would not catch a failure. Each check reads the page.

| Check | Passes when |
|---|---|
| quote is shown | The page shows "Quote for" and this iteration's customer name |
| booking is created | The page shows "Booking created. 20% deposit charged." |
| booking row is found | The filtered list has a row for this customer, so its booking id can be read |
| balance is paid | The page shows "Balance paid." |
| booking is cancelled | The page shows "Booking cancelled." |
| login lands on profile | Logging in ends on `/profile` |
| launches are listed | The launch list contains "Falcon Rideshare 12" |
| bookings page loads | The page contains the "Reserve payload space" form |
| filter finds Maxar | The filtered list has a row for the seeded customer Maxar |
| quiz is shown | The page shows "Apollo launch timeline quiz" |

## How to run

Start the app (needs `JAVA_HOME` set to a JDK):

```powershell
.\mvnw.cmd spring-boot:run
```

In a second terminal, run one flow:

```powershell
k6 run k6/money-flow.js
```

To record CPU and RAM, start the sampler in a third terminal at the same time:

```powershell
.\k6\measure-cpu-ram.ps1 -Seconds 125 -OutFile cpu-ram.csv
```

Restart the app before running the other flow (`k6 run k6/browse-flow.js`). To test a different address, set `BASE_URL`, for example `k6 run -e BASE_URL=http://localhost:9090 k6/money-flow.js`.
