# Try LoanFlow in the browser
Use only fictional information. No real money moves. All screens are reachable from [the local portal](http://127.0.0.1:4200).

## A five-minute walkthrough with prepared data
1. Run `python3 scripts/seed-demo.py` once the stack is ready. It preserves existing demo records. Open `.local/demo-accounts.txt` locally for all three passwords. Do not photograph or upload this file.
2. Sign in as **mira.demo@example.test**. Open **Profile** to inspect Mira Demo's fictional details. Open **Loans → View schedule** on Everyday Personal. The initial loan has ₹60,000 principal, 12% annual interest and 12 installments.
3. Click **Simulate payment** for installment 1 and confirm. Its status becomes paid, one receipt appears, and outstanding principal falls by that row's principal component. Refresh to check persistence.
4. Sign out and sign in as **officer@example.test**. Open **Applications**, search for **Mira Demo**, filter by **submitted**, then open the Learning Forward case for ₹36,000 over 12 months. Choose **Start review**. Enter “Fictional profile and product limits checked.” Click **Approve application** and confirm. Verify the history ends in approved. A pending activation can be retried from the same case.
5. Return as Mira. **Loans** now includes the education account. Open the schedule to see its installments. Create a new case from the catalogue if a previous run has already reviewed the seeded one.
6. Sign in as **admin@example.test**. Open **Products** and create a fictional product with code **DEMO_TRIAL_01**, name **Weekend Course**, category **Education Loan**, description **Illustrative short course**, rate **6**, amount limits **10000–50000**, tenure limits **3–12**, and active checked. Find it in the public catalogue. Return to **Products**, edit the rate to **7**, then delete it while unused. Choose a fresh code if you repeat this step.
7. Open **Admin profile → Refresh status** in the portal to see the current monitoring snapshot. For operator tools, show the [registry](http://127.0.0.1:8761), [Prometheus targets](http://127.0.0.1:9090/targets) and [Grafana dashboard](http://127.0.0.1:3000/d/loanflow/loanflow-operations). Grafana uses username `admin` and the local `GRAFANA_PASSWORD` from .env.

## Hire and test a new loan officer
1. Sign in as admin@example.test with the local administrator password. Choose **Officers**.
2. Enter an unused fictional email such as **reviewer02@example.test** and a new password of 10–72 characters (at most 72 UTF-8 bytes). Confirm the same password and select **Create officer**.
3. Wait for the creation confirmation, then sign out. Use the officer email as the login ID and the password you just chose. The password cannot be retrieved from the confirmation screen.
4. Open **Applications**, filter for **submitted**, and open your test case. Choose **Start review**, enter remarks and approve. Use a second submitted case to try rejection. Check the decision history for the officer's actor ID. The officer has no access to the staff creation form.
5. Each account requires a unique email. Using an existing customer or officer email leaves that account unchanged. Public registration continues to create customers only.

## Start with a new customer instead
Register an unused address such as **ravi.training01@example.test** and choose a fictional password of at least 10 characters. Registration signs you in and opens profile completion. Fill the required fields and save this profile.

| Field | Example |
|---|---|
| Name | Ravi Example |
| Date of birth | 1996-03-12 |
| Phone | 9000011111 |
| Address | 12 Example Lane |
| City, state, postal code | Pune, Maharashtra, 411001 |
| Employment, monthly income | Full-time, ₹80,000 |

Choose **Catalogue → Everyday Personal → Explore terms**. Enter ₹30,000 and 3 months, then select **Calculate estimate**. At the seeded 12% annual rate the estimate is **₹10,200.66**. Submit the application and approve it as the officer. Return as the customer and pay once. The first payment has ₹300.00 interest and ₹9,900.66 principal, leaving **₹20,099.34** outstanding. The final installment is ₹10,200.67.

## Show an error without changing real data
Enter an amount outside the product limits, try to submit before completing a new profile, or try rejecting a case without remarks. For an authorization example, open /manage as a customer. The UI sends you to your overview. The API independently rejects the corresponding admin write.

## Before sharing
Review the screenshots, test report, known limitations and AI disclosure. Use only the public repository contents. Keep .env, .local, test credentials and signing keys on your own computer.
