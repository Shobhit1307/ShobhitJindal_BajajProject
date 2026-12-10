#!/usr/bin/env python3
"""Set up a fictional customer, an open loan and a reviewable application via the gateway."""
import os
import secrets
from pathlib import Path
import verify

verify.ready()
email = "mira.demo@example.test"
local = verify.ROOT / ".local"
password_file = local / "demo-password"
if not password_file.exists():
    with os.fdopen(os.open(password_file, os.O_CREAT | os.O_EXCL | os.O_WRONLY, 0o600), "w") as f:
        f.write(secrets.token_urlsafe(16))
password = password_file.read_text().strip()
creds = dict(email=email,password=password)
try:
    customer = verify.login(**creds)
except AssertionError as e:
    if "received 401" not in str(e): raise
    verify.call("POST","/auth/register",creds,expected=201)
    customer = verify.login(**creds)
officer = verify.login("officer@example.test",verify.ENV["OFFICER_PASSWORD"])
try:
    verify.call("GET","/customers/me",token=customer)
except AssertionError as e:
    if "received 404" not in str(e): raise
    verify.call("PUT","/customers/me",dict(firstName="Mira",lastName="Demo",dateOfBirth="1996-03-12",phone="9000011111",
        addressLine="12 Example Lane",city="Pune",state="Maharashtra",postalCode="411001",employmentType="Salaried",monthlyIncome=80000),customer)
apps = verify.call("GET","/applications",token=customer)
if not any(a["productName"]=="Everyday Personal" for a in apps):
    p=verify.call("GET","/loan-products?q=Everyday")[0]
    app=verify.call("POST","/applications",dict(productId=p["id"],amount=60000,tenure=12),customer,201)
    path="/applications/"+str(app["id"])
    verify.call("POST",path+"/review",{},officer)
    verify.call("POST",path+"/approve",{"remarks":"Fictional demo account approved."},officer)
if not any(a["productName"]=="Learning Forward" for a in apps):
    p=verify.call("GET","/loan-products?q=Learning")[0]
    verify.call("POST","/applications",dict(productId=p["id"],amount=36000,tenure=12),customer,201)
guide=local/"demo-accounts.txt"
with os.fdopen(os.open(guide,os.O_CREAT|os.O_TRUNC|os.O_WRONLY,0o600),"w") as f:
    f.write("LoanFlow local demo accounts\nOpen http://127.0.0.1:4200/login\nKeep this file private. Do not include it in your submission.\n\n")
    for role,mail,pwd in [("Customer",email,password),("Loan officer","officer@example.test",verify.ENV["OFFICER_PASSWORD"]),("Administrator","admin@example.test",verify.ENV["ADMIN_PASSWORD"])]:
        f.write(f"{role}\n  Email     {mail}\n  Password  {pwd}\n\n")
print("Demo customer and two application scenarios are available. Sign-in details are in .local/demo-accounts.txt.")
