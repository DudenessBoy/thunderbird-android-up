# A simple script to poll the email server(s)
# on a set interval, and if a new email exists,
# tell ntfy, which can use UnifiedPush to give
# Thunderbird the notification.

import imaplib
import requests
import json
import time
import os

ACCOUNTS = [
    {
        "name": "personal",
        "server": "imap.example.com",
        "port": 993,
        "email": "user@example.com",
        "password": "password1"
    },
    {
        "name": "school",
        "server": "imap.school.com",
        "port": 993,
        "email": "student@school.com",
        "password": "password2"
    }
]

NTFY_URL = "https://push.moyers.men/upGS6y4mqdBJ0a"
STATE_FILE = "state.json"
CHECK_INTERVAL = 30


def loadState():
    if os.path.exists(STATE_FILE):
        with open(STATE_FILE, "r") as file:
            return json.load(file)
    return {}


def saveState(state):
    with open(STATE_FILE, "w") as file:
        json.dump(state, file, indent=4)


def sendNotification(account, uid):
    requests.post(
        NTFY_URL,
        data=account["email"],
        headers={"Content-Type": "application/json"},
        timeout=15
    ).raise_for_status()


def checkAccount(account, state):
    mail = imaplib.IMAP4_SSL(
        account["server"], account["port"]
    )

    try:
        mail.login(account["email"], account["password"])
        mail.select("INBOX")

        validityResponse = mail.response("UIDVALIDITY")
        uidValidity = int(validityResponse[1][0])

        accountState = state.get(account["name"])

        # First run or mailbox UID reset
        if (
            accountState is None
            or accountState["uid_validity"] != uidValidity
        ):
            status, data = mail.uid("search", None, "ALL")

            if status == "OK":
                uids = [int(uid) for uid in data[0].split()]
                lastUid = max(uids, default=0)

                state[account["name"]] = {
                    "uid_validity": uidValidity,
                    "last_uid": lastUid
                }
                saveState(state)

            return

        lastUid = accountState["last_uid"]

        status, data = mail.uid(
            "search", None, "UID", f"{lastUid + 1}:*"
        )

        if status != "OK":
            raise RuntimeError("IMAP search failed")

        newUids = sorted(
            int(uid) for uid in data[0].split()
        )

        for uid in newUids:
            sendNotification(account, uid)

            # Only advance after successful notification
            accountState["last_uid"] = uid
            saveState(state)

    finally:
        try:
            mail.logout()
        except Exception:
            pass


def main():
    state = loadState()

    while True:
        for account in ACCOUNTS:
            try:
                checkAccount(account, state)
            except Exception as error:
                print(f"[{account['name']}] Error: {error}")

        time.sleep(CHECK_INTERVAL)


if __name__ == "__main__":
    main()
