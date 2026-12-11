#!/usr/bin/env python3
"""Check live target health, time series, dashboard provisioning and Grafana's datasource proxy."""
import base64
import json
from pathlib import Path
from urllib.parse import urlencode
from urllib.request import Request, urlopen

env=dict(x.split("=",1) for x in Path(".env").read_text().splitlines() if "=" in x)
auth="Basic "+base64.b64encode(("admin:"+env["GRAFANA_PASSWORD"]).encode()).decode()
def read(url, grafana=False):
    with urlopen(Request(url,headers={"Authorization":auth} if grafana else {}),timeout=15) as r: return json.load(r)
targets=read("http://127.0.0.1:3000/api/datasources/proxy/uid/loanflow-prom/api/v1/targets",True)["data"]["activeTargets"]
assert len(targets)==7 and all(x["health"]=="up" for x in targets), "Expected seven healthy targets"
print("MON-01 PASS seven fresh Prometheus scrape targets")
dash=read("http://127.0.0.1:3000/api/dashboards/uid/loanflow",True)["dashboard"]
assert len(dash["panels"])==7
for panel in dash["panels"]:
    q=panel["targets"][0]["expr"]
    result=read("http://127.0.0.1:3000/api/datasources/proxy/uid/loanflow-prom/api/v1/query?"+urlencode({"query":q}),True)
    assert result["status"]=="success"
    if "errors" not in panel["title"]: assert result["data"]["result"],panel["title"]
    print("MON-02 query OK",panel["title"],len(result["data"]["result"]),"series")
