#!/usr/bin/env python3
"""Exercise the public gateway with fresh fictional records. Run from the repository root."""
import argparse
import concurrent.futures
import json
import os
import secrets
import subprocess
import time
from decimal import Decimal
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen

ROOT = Path(__file__).resolve().parents[1]
ENV = dict(line.split("=", 1) for line in (ROOT / ".env").read_text().splitlines() if "=" in line)
BASE = os.environ.get("LOANFLOW_API", "http://127.0.0.1:8080/api/v1")
STATE = ROOT / ".local/verification.json"


def call(method, path, body=None, token=None, expected=200):
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    req = Request(BASE + path, method=method, headers=headers, data=None if body is None else json.dumps(body).encode())
    try:
        with urlopen(req, timeout=25) as r:
            code, raw = r.status, r.read()
    except HTTPError as e:
        code, raw = e.code, e.read()
    if code != expected:
        raise AssertionError(f"{method} {path}: expected {expected}, received {code}: {raw[:350]!r}")
    return json.loads(raw) if raw else None


def login(email, password):
    return call("POST", "/auth/login", {"email": email, "password": password})["accessToken"]


def ready():
    for _ in range(90):
        try:
            if call("GET", "/loan-products"):
                return
        except (URLError, AssertionError, ConnectionError):
            time.sleep(2)
    raise RuntimeError("Gateway discovery did not become ready")


def verify(recovery):
    ready()
    key = secrets.token_hex(6)
    email, password = f"case-{key}@example.test", secrets.token_urlsafe(18)
    credentials = dict(email=email, password=password)
    call("POST", "/auth/register", {**credentials, "role": "ADMIN"}, expected=400)
    assert call("POST", "/auth/register", credentials, expected=201)["role"] == "CUSTOMER"
    call("POST", "/auth/register", credentials, expected=409)
    customer = login(email, password)
    officer = login("officer@example.test", ENV["OFFICER_PASSWORD"])
    admin = login("admin@example.test", ENV["ADMIN_PASSWORD"])
    print("API-01 PASS registration, duplicate email, role control and three logins", flush=True)
    p = call("GET", "/loan-products?q=Everyday")[0]
    body = {"productId": p["id"], "amount": 30000, "tenure": 3}
    call("POST", "/applications", body, customer, 422)
    profile = dict(firstName="Asha", lastName="Example", dateOfBirth="1995-04-08", phone="9999900000",
                   addressLine="1 Example Lane", city="Demo City", state="Demo State", postalCode="400001",
                   employmentType="Salaried", monthlyIncome=70000)
    call("PUT", "/customers/me", {**profile, "monthlyIncome": -1}, customer, 400)
    first = call("PUT", "/customers/me", profile, customer)
    assert call("PUT", "/customers/me", profile, customer)["id"] == first["id"]
    call("GET", "/customers/summary", token=customer, expected=403)
    assert call("GET", "/customers/summary", token=admin)
    print("API-02 PASS profile completeness, validation, ownership and unique update", flush=True)
    product = {k: p[k] for k in ("productName","category","description","annualInterestRate","minAmount","maxAmount","minTenureMonths","maxTenureMonths","active")}
    product.update(productCode="QA_"+key.upper(), productName="Verification "+key)
    new = call("POST","/loan-products",product,admin,201)
    product["active"] = False
    call("PUT", f"/loan-products/{new['id']}", product, admin)
    assert not call("GET", "/loan-products?q=Verification%20"+key)
    call("DELETE", f"/loan-products/{new['id']}", token=admin, expected=204)
    app = call("POST","/applications",body,customer,201)
    path = "/applications/"+str(app["id"])
    call("DELETE",f"/loan-products/{p['id']}",token=admin,expected=409)
    call("POST",path+"/approve",{"remarks":"Test"},officer,409)
    call("POST",path+"/review",{},officer)
    call("POST",path+"/reject",{"remarks":""},officer,400)
    print("API-03 PASS catalogue CRUD, reservation, submission and invalid decisions", flush=True)
    if recovery:
        subprocess.run(["docker","compose","stop","loan-servicing-service"],cwd=ROOT,check=True)
        try:
            pending = call("POST",path+"/approve",{"remarks":"Fictional approval"},officer,202)
            assert pending["status"] == "APPROVED_PENDING_ACTIVATION"
        finally:
            subprocess.run(["docker","compose","start","loan-servicing-service"],cwd=ROOT,check=True)
        for _ in range(75):
            time.sleep(2)
            if call("GET",path,token=officer)["application"]["status"] == "APPROVED":
                break
            try:
                call("POST",path+"/retry",{},officer)
            except AssertionError as e:
                if "received 202" not in str(e): raise
        print("API-04 PASS pending activation persisted during servicing outage", flush=True)
    else:
        call("POST",path+"/approve",{"remarks":"Fictional approval"},officer)
    detail = call("GET",path,token=customer)
    assert [h["status"] for h in detail["history"]] == ["SUBMITTED","UNDER_REVIEW","APPROVED_PENDING_ACTIVATION","APPROVED"]
    loans=call("GET","/loans",token=customer)
    assert len(loans)==1 and loans[0]["applicationId"]==app["id"]
    lp="/loans/"+str(loans[0]["id"]); ledger=call("GET",lp,token=customer)
    due=ledger["installments"][0]
    assert len(ledger["installments"])==3
    assert sum(Decimal(str(x["principal"])) for x in ledger["installments"])==30000
    payment={"installmentId":due["id"],"amount":due["amount"],"idempotencyKey":secrets.token_hex(12)}
    call("POST",lp+"/payments",{**payment,"amount":1},customer,409)
    assert call("GET",lp,token=customer)["payments"]==[]
    with concurrent.futures.ThreadPoolExecutor(2) as executor:
        results=list(executor.map(lambda _:call("POST",lp+"/payments",payment,customer),range(2)))
    assert results[0]["reference"]==results[1]["reference"]
    updated=call("GET",lp,token=customer)
    assert len(updated["payments"])==1
    assert Decimal(str(updated["loan"]["outstanding"]))==30000-Decimal(str(due["principal"]))
    second={"email":f"other-{key}@example.test","password":password}
    call("POST","/auth/register",second,expected=201)
    other=login(**second)
    call("GET",lp,token=other,expected=404)
    call("GET",path,token=other,expected=404)
    for row in updated["installments"][1:]:
        call("POST",lp+"/payments",dict(installmentId=row["id"],amount=row["amount"],idempotencyKey=secrets.token_hex(12)),customer)
    closed=call("GET",lp,token=customer)
    assert closed["loan"]["outstanding"]==0 and closed["loan"]["status"]=="CLOSED"
    print("API-05 PASS activation, schedule, concurrent replay, balance, ownership and closure",flush=True)
    STATE.touch(mode=0o600,exist_ok=True)
    STATE.write_text(json.dumps(dict(email=email,password=password,loan=lp,reference=results[0]["reference"])))
    print("Saved private restart probe in .local/.",flush=True)


def persistence():
    ready()
    s=json.loads(STATE.read_text())
    token=login(s["email"],s["password"])
    l=call("GET",s["loan"],token=token)
    assert len(l["payments"])==3 and l["loan"]["outstanding"]==0 and s["reference"] in [p["reference"] for p in l["payments"]]
    print("DB-01 PASS original customer, loan balance and payment reference survived restart")


if __name__=="__main__":
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--recovery",action="store_true",help="Temporarily stop and restore the local servicing container")
    parser.add_argument("--persistence",action="store_true",help="Check saved proof after restarting the stack")
    args=parser.parse_args()
    persistence() if args.persistence else verify(args.recovery)
