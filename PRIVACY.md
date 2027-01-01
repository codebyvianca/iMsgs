# Privacy Policy

**iMsgs** for Android · Last updated January 1, 2027

## Overview

iMsgs ("the App") is a private SMS, MMS, and on-device transaction client for Android (`com.msgs.ndev.app`). Your privacy is the core design constraint: everything runs locally on your phone.

## Data collection and processing

The App does **not** collect, transmit, or store any personal data on external servers. All message processing, categorization, OTP detection, scam warnings, and INR transaction parsing happen **entirely on your device**.

Texts and photo messages (MMS) that you send or receive travel only over your mobile carrier's network, as with any SMS app.

## Permissions

- **SMS and MMS (read, receive, send, write):** to show your inbox, receive new texts and photo messages, and send replies.
- **Contacts:** to display names and contact photos from your local address book.
- **Notifications:** to alert you to new messages with Quick Reply, Copy OTP, and async Mark Read actions.
- **Vibration:** for alerts and feedback.
- **Default SMS app:** required by Android to receive messages in the background, manage inbox read state, delete threads, and use the system block list.

Photos are selected through Android's system photo picker — no broad storage permission is requested.

## Local storage & backups

The App reads messages from Android's local SMS/MMS providers and stores lightweight preferences (theme, layout, pins, mutes, drafts) strictly in app-private storage with **`android:allowBackup="false"`** so nothing is opted into cloud backup.

## Third-party services

The App integrates no analytics, advertising, crash reporting, or tracking SDKs.

## Security

Your messages and financial summaries remain protected by your device's own encryption and lock screen.

## Changes to this policy

Updates to this policy will be committed directly to this file in the repository.

## Contact

Open an issue at [workbydivyanshu/Messages-FlutterApp](https://github.com/workbydivyanshu/Messages-FlutterApp/issues).
