# Run LoanFlow
Start in the repository root. Docker Desktop with Compose v2 or later, Bash and OpenSSL are required for the container workflow. Python 3 runs the supplied verification and demo scripts. The optional host build requires Java 21, Node 24 and npm 11. With only Docker MySQL running in host-development mode, the monitoring summary requires separately available Prometheus and Grafana instances. The full Compose setup supplies both. The Maven wrapper downloads the pinned distribution on first use. Allow adequate memory for seven JVMs, MySQL and the frontend build.

## From a checkout
After the repository has been published, clone it with `git clone https://github.com/Shobhit1307/ShobhitJindal_BajajProject.git`, then `cd ShobhitJindal_BajajProject`. The current local checkout can be used directly.
```bash
./scripts/setup.sh
docker compose config -q
docker compose up --build -d --wait
docker compose ps
curl --fail http://127.0.0.1:8080/actuator/health
curl --fail http://127.0.0.1:4200/api/v1/loan-products
python3 scripts/seed-demo.py
```
MySQL executes the user, schema and sample SQL scripts on a fresh named volume. Registry and MySQL start before services that depend on them. Eureka clients can take another minute to discover peers after container health turns green. The demo script waits for catalogue discovery.

Open [LoanFlow](http://127.0.0.1:4200) and follow the [demo guide](../demo-guide.md). Local passwords reside in .env and the demo seed writes a private, readable .local/demo-accounts.txt. Setup preserves existing files. The initial demo staff accounts are provisioned on Auth startup only when absent. Admins can create additional officers in the portal under **Officers**. Changing the environment later does not rotate existing database, staff or Grafana passwords.

## Host development with Docker MySQL
First stop the all-container stack to free the application ports. This preserves volumes.
```bash
docker compose down
./scripts/setup.sh
docker compose -f docker-compose.yml -f compose.dev.yml up -d --wait mysql
./mvnw -B -ntp package
```
Run each command below in its own terminal from the project root. Start registry first and wait for its health endpoint, then run the five domain services and gateway.
```bash
./scripts/run-service.sh service-registry
./scripts/run-service.sh auth-service
./scripts/run-service.sh customer-service
./scripts/run-service.sh loan-product-service
./scripts/run-service.sh loan-servicing-service
./scripts/run-service.sh loan-application-service
./scripts/run-service.sh api-gateway
```
Each service is also independently packageable with `./mvnw -f backend/auth-service/pom.xml package` (substitute the service folder). The helper script loads only local development configuration and supplies absolute signing key locations.
```bash
cd frontend/angular-app
npm ci
npm start
```
The dev server on port 4200 uses proxy.conf.json for /api/**. Nginx handles the equivalent route in Compose. Keep browser traffic same-origin. The meta tag named loanflow-api configures the API base for a different deployment. No wildcard CORS access is enabled.
Stop host processes with Ctrl+C, then run `docker compose -f docker-compose.yml -f compose.dev.yml down`.

## Tests and shutdown
```bash
./mvnw test
(cd frontend/angular-app && npm ci && npm test -- --watch=false && npm run build)
python3 scripts/verify.py
python3 scripts/verify-transactions.py
./scripts/check-database.sh
python3 scripts/monitoring-check.py
(cd frontend/angular-app && npx --no-install playwright test)
docker compose logs --tail=50 loan-application-service
docker compose down
```
Chrome is required for the browser suite. Run optional failure/restart checks only on the local training stack. `python3 scripts/verify.py --recovery` temporarily stops and restores servicing. `docker compose restart` followed by `python3 scripts/verify.py --persistence` checks the closed account from the latest API test. Run the rollback test after verify.py creates its private probe. None of the shutdown commands deletes volumes. Keep .env and the private keys alongside the volumes when returning to this data.
