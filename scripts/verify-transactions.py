#!/usr/bin/env python3
"""Local MySQL rollback and account replay checks on a newly created fictional application."""
import concurrent.futures
import json
import subprocess
import uuid
import verify


def sql(statement):
    cmd=["docker","compose","exec","-T","mysql","sh","-c",
         'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql -uroot -N -B loanflow_servicing_db']
    return subprocess.run(cmd,input=statement,text=True,capture_output=True,check=True).stdout.strip()


def main():
    probe=json.loads(verify.STATE.read_text())
    customer=verify.login(probe["email"],probe["password"])
    officer=verify.login("officer@example.test",verify.ENV["OFFICER_PASSWORD"])
    product=verify.call("GET","/loan-products?q=Everyday")[0]
    app=verify.call("POST","/applications",dict(productId=product["id"],amount=30000,tenure=3),customer,201)
    aid=int(app["id"])
    path=f"/applications/{aid}"
    verify.call("POST",path+"/review",{},officer)
    trigger="lf_test_"+uuid.uuid4().hex[:16]
    sql(f"""DELIMITER //
CREATE TRIGGER {trigger} BEFORE INSERT ON installments FOR EACH ROW
BEGIN
  IF NEW.installment_number=2 AND EXISTS(SELECT 1 FROM loan_accounts WHERE id=NEW.loan_id AND application_id={aid}) THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Controlled LoanFlow transaction test';
  END IF;
END//
DELIMITER ;
""")
    try:
        pending=verify.call("POST",path+"/approve",dict(remarks="Local transaction verification"),officer,202)
        assert pending["status"]=="APPROVED_PENDING_ACTIVATION"
        assert sql(f"SELECT COUNT(*) FROM loan_accounts WHERE application_id={aid}")== "0"
        print("TX-01 PASS MySQL rejected installment two and rolled back the new loan and schedule")
    finally:
        sql(f"DROP TRIGGER {trigger}")
    active=verify.call("POST",path+"/retry",{},officer)
    assert active["status"]=="APPROVED"
    payload={k:active[k] for k in ["userId","customerId","productId","productName","amount","annualInterestRate","tenure"]}
    def replay(_):
        cmd=["docker","compose","exec","-T","loan-servicing-service","sh","-c",
             'curl -fsS -X PUT -H "Content-Type: application/json" -H "X-Service-Token: $INTERNAL_TOKEN" --data-binary @- "http://localhost:8085/internal/accounts/$1"',"sh",str(aid)]
        r=subprocess.run(cmd,input=json.dumps(payload),text=True,capture_output=True,check=True)
        return json.loads(r.stdout)["id"]
    with concurrent.futures.ThreadPoolExecutor(max_workers=2) as pool:
        assert list(pool.map(replay,range(2)))==[active["accountId"]]*2
    assert sql(f"SELECT COUNT(*) FROM installments i JOIN loan_accounts l ON l.id=i.loan_id WHERE l.application_id={aid}")=="3"
    print("TX-02 PASS two concurrent account replays returned the confirmed account with one schedule")


if __name__=="__main__":
    main()
