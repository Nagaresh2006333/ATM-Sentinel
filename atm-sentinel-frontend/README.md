# ATM Sentinel Frontend

React + Vite frontend for the ATM Sentinel educational ATM simulation.

## Run locally
1. Install Node.js 18+.
2. Extract this ZIP and open the folder in IntelliJ IDEA or VS Code.
3. Copy `.env.example` to `.env` if you need to change the API address.
4. Open a terminal in this folder and run:

```bash
npm install
npm run dev
```

5. Open `http://localhost:5173`.

Build for production with `npm run build`.

## Backend
Default API URL: `http://localhost:8080`.

Set `VITE_API_BASE_URL` in `.env` to change it. The frontend connects to the backend routes used during the ATM Sentinel tests: admin/customer login, admin dashboard, ATM list, transactions, fraud alerts, failure events, audit logs, customers, reports, ATM refill, customer accounts, withdrawal, deposit and transfer.

If the browser reports a CORS error, allow `http://localhost:5173` in Spring Boot CORS configuration.

## Notes
- Customer login is manual 16-digit card number + 4-digit PIN. No physical card reader is assumed.
- This is a local educational simulation, not connected to real banking systems or ATM hardware.
- Customer transaction-history endpoint was not confirmed in the current backend details, so that feature is not presented as implemented.
- Some DTO response field names may differ; check the backend response and adjust table columns if needed.


## Portal improvements in this update
- Admin pages now show a dedicated loading state instead of rendering an empty table while requests are still in progress.
- Refresh controls are available on record pages and recent dashboard transactions.
- Request errors are cleared when a retry begins, and stale data is cleared if a request fails.
- Status values are displayed as readable status badges.
- Customer home keeps account balances masked until the customer selects Balance enquiry.
- Customer home services include Balance enquiry, Cash withdrawal, Cash deposit, and Transaction history / Mini statement.
- The mini statement displays up to the latest 10 transactions using `GET /api/transactions/history`.

The balance masking here is a frontend display safeguard. The existing accounts API still returns the balance to the authenticated customer frontend; this update does not change backend authorization or API response fields.
