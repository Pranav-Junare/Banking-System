# Banking System Frontend

A simple React frontend for the Spring Boot banking API. Customers can sign up and sign in, view accounts and transaction history, open accounts, deposit, withdraw, and transfer money to other customers using the recipient account ID shown below the accounts list. Customers can copy and share this ID with the sender. Admins can sign in and credit a customer's account.

## Start the frontend

1. Start the backend in `Banking_System_BackEnd` on `http://localhost:8080`.
2. From this folder, run:

```powershell
npm install
npm run dev
```

3. Visit `http://localhost:5173`.

Vite forwards `/api` calls to the backend. The admin top-up form needs the account ID. For this student demo, JWTs are kept in browser local storage.




## Live concurrency demo

On the customer dashboard, the Concurrency demo panel sends 2–20 transfer requests to the backend at the same time. It reports how many succeeded and refreshes balances and transaction history afterward. These are real transfers in the local demo database, so use test accounts and a small amount.
