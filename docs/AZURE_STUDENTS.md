# Azure for Students — optional portfolio hosting plan

Prepared 2026-12-13. **No subscription changes, resources, spending, domains, DNS records or deployment were performed.** Verify student eligibility, region/quota and current pricing before deciding to proceed.

Azure for Students currently advertises **USD100 for 12 months** to eligible students; renewal/eligible services follow the offer terms, not this repository. It is not a guarantee that a chosen VM/database is always free. [Microsoft offer terms](https://azure.microsoft.com/en-us/pricing/offers/ms-azr-0170p/), [education FAQ](https://learn.microsoft.com/en-us/azure/education-hub/faq).

## Small, understandable starting design

One approved Linux x86-64 VM runs the three Compose services described in [deployment](DEPLOYMENT.md): Nginx/React, Spring Boot and MySQL with persistent storage. Avoid Kubernetes, paid registries, managed AI, gateways and extra recurring services for a portfolio demo. This is a single-node demonstration, not high availability or a commercial resilience claim.

| Item | Planning allocation |
|---|---|
| CPU/RAM | B2s-class 2 vCPU / 4 GiB; B-series CPU credits can throttle sustained work |
| Containers | Backend limit 1 GiB, MySQL 1 GiB, frontend 128 MiB; reserve room for OS/cache |
| Disk | 32–64 GiB persistent OS/data storage, plus privately retained encrypted backups |
| Network | Only 80/443 public; SSH restricted to operator IP; never expose 3306/8080 |
| Builds | Prefer local builds and approved private transfer; no automatic registry publication |

The [B-family documentation](https://learn.microsoft.com/en-us/azure/virtual-machines/sizes/general-purpose/b-family) explains CPU-credit behavior. Capacity estimates need load testing; image build peaks can exceed runtime allocations.

## Credit estimate and controls

The [Azure Retail Prices API](https://learn.microsoft.com/en-us/rest/api/cost-management/retail-prices/azure-retail-prices) was queried for East US Linux Standard_B2s consumption on 2026-12-13: **USD0.0416/hour** (listed rate effective 2025-10-01). This is a dated retail estimate, not a quote, account bill or guaranteed student allocation.

- 60 demonstration hours: about **USD2.50 compute**.
- 730 hours/month: about **USD30.37 compute**.
- USD100 covers about 2,404 such compute-hours **before** disks, public IP/network, backups, taxes, region/offer differences or other resources. Do not plan a year of always-on operation from this credit.
- Price disks, public IPv4, outbound bandwidth and any chosen backup storage separately in the [Azure calculator](https://azure.microsoft.com/en-us/pricing/calculator/). Persistent resources can consume credit while the VM is deallocated. Do not enable paid upgrades automatically.

Before provisioning, establish a small monthly budget and 50/80/100% credit alerts, resource-group tags, an owner shutdown schedule and a deletion/recovery plan. [Budgets notify; they are not a hard spending cap](https://learn.microsoft.com/en-us/azure/cost-management-billing/costs/tutorial-acm-create-budgets). Keep the subscription spending limit where applicable. An OS shutdown is not equivalent to Azure **Stop (deallocate)**; [allocated stopped VMs remain compute-billable](https://learn.microsoft.com/en-us/azure/virtual-machines/states-billing). Disk/network resources can still incur charges. Review usage after each demo and avoid leaving unattached disks/IPs/snapshots.

## Owner-executed sequence after separate approval

1. Confirm release gates, Docker acceptance and backup/recovery drill. Create a dedicated tagged resource group and approved VM size/region only after reviewing estimated total cost and remaining credit.
2. Use SSH keys, current OS patches, supported Docker/Compose, and NSG/firewall rules restricted as above. Mount persistent data on durable storage; never copy the working `dump` database. Do not store secrets in VM user-data, Git or image layers.
3. Transfer a reviewed sanitized source candidate or locally built images privately. Generate **independent** deployment credentials/keys and protect files. Do not reuse the historically exposed administrator password or local DPAPI material. Initialize an empty database with the prepared CRUD-only runtime account.
4. If the owner already controls a domain, add an A record to the approved public IPv4 (AAAA only if configured), review TTL and open only required validation ports. Domain registration, Azure DNS hosting and extra IPs may cost money; no purchase is required for local verification.
5. Obtain an authorized HTTPS certificate through the owner's chosen process; point Nginx to its full chain/key, configure exact HTTPS origin and trusted proxy network. Redirect HTTP, test CSRF/cookie/session behavior, and configure certificate renewal. Never disable global TLS verification or leave development cookies on a public host.
6. Enable only verified modules, run the acceptance checklist, verify volume persistence and an encrypted restoration drill, and record shutdown/renewal ownership. Budget alerts do not replace monitoring costs.

For a no-domain demo, keep local HTTPS or an approved private tunnel; do not promise publicly trusted HTTPS for an arbitrary IP. No public upload, email, registry push, DNS change or Azure provisioning is performed by these instructions.
