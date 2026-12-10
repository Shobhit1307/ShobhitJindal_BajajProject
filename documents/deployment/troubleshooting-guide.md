# Troubleshooting
| Symptom | Check | Recovery |
|---|---|---|
| Compose reports a missing variable | Confirm .env exists at the root | Run scripts/setup.sh before starting Compose |
| Gateway returns 503 just after start | Inspect registry registrations and health | Allow a registry refresh cycle. Check all five service logs if it persists. |
| Portal loads but catalogue fails | Request /api/v1/loan-products through ports 4200 and 8080 | Check Nginx logs and gateway health. The container uses Docker DNS with a five-second cache. |
| Login rejected | Check role-specific email, current local password and clock | Staff passwords are set on first provisioning. Reuse the .env that initialized the volume. |
| Profile or application returns 422 | Check profile, age, product and EMI relative to monthly income | Complete a fictional adult profile, choose active terms and lower the requested payment |
| Approval stays pending | Inspect servicing health, Eureka and logs | Restore servicing and click Retry activation. Reuse the existing case. |
| Referenced product cannot be deleted | Inspect the reservation flag | Deactivate the product instead. Reservations persist even after a later eligibility failure. |
| No metrics on a rate panel | Check target health and dashboard time range | Generate API traffic, wait for scrapes, then refresh |
| Build or startup fails | Check Docker disk, memory, port use and image download access | Free the needed port or resources without deleting volumes. Run docker compose logs for the affected service. |
| A schema edit does not appear on restart | MySQL only runs initialization on a new volume | Use a deliberate migration or an isolated fresh project. Back up existing data first. |
