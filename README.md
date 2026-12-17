# Sage Personal Finance (Android)

A private, offline-first personal income and expense tracker for Android, built with Kotlin and Jetpack Compose.

**This is an independent personal-finance app inspired by ERP workflows. It is not affiliated with or endorsed by Sage.**

## Features

- Animated premium loading / splash screen.
- First-launch personal profile setup (full name, phone, email), editable later from the home screen.
- Profile information is saved locally on the device.
- Arabic right-to-left interface.
- Track income and expenses in Moroccan dirhams (MAD).
- Automatic totals and current balance.
- Filter transactions by all / income / expenses.
- Add and delete transactions.
- Attach images and documents to transactions.
- Preview image attachments and open other files with a compatible Android app.
- Local on-device storage; no account, server, or cloud sync.

## Tech stack

- Kotlin
- Jetpack Compose and Material 3
- Android SDK 35
- Android Gradle Plugin 8.7.3
- Gradle 8.9
- JDK 17

## Build

1. Install Android Studio and JDK 17.
2. Clone this repository:
   ```bash
   git clone https://github.com/YOUR_USERNAME/SagePersonalFinance.git
   cd SagePersonalFinance
   ```
3. Open the folder in Android Studio and allow Gradle sync.
4. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

The debug APK is normally generated at:

`app/build/outputs/apk/debug/app-debug.apk`

You can also build from a terminal with Gradle 8.9:

```bash
gradle assembleDebug
```

## Privacy and data

Transaction data is stored locally on the device. The app does not currently send data to a remote server. Attachments are selected through Android's system document picker and their URI is associated with the transaction.

**Important:** This early version does not yet provide encrypted storage, cloud sync, or a backup/restore feature. Uninstalling the app or clearing its data may remove saved transactions. Export/backup should be added before relying on the app for important records.

## Current limitations

- No built-in PDF, Word, or Excel document parser yet; non-image files are opened by a compatible app installed on Android.
- No OCR / automatic invoice data extraction yet.
- No edit-transaction screen or export to PDF/Excel yet.
- No authentication or multi-user support.

## Roadmap

- [ ] Edit transactions
- [ ] Categories and monthly budgets
- [ ] Search and date filters
- [ ] Backup and restore
- [ ] CSV / Excel / PDF reports
- [ ] OCR for receipts and invoices
- [ ] Built-in PDF and spreadsheet reading

## License

MIT. See [LICENSE](LICENSE).
