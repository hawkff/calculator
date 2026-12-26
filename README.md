# Calculator

An offline calculator for Android with an iPhone-style keypad.

[Download the APK][release] · [Add to Obtainium][obtainium] · Android 7.0+

<p align="center">
  <img src="docs/screenshots/calculator.png" width="23%"
       alt="Basic keypad showing 120 plus a 15% tip, for a total of 138">
  <img src="docs/screenshots/liquid-glass.png" width="23%"
       alt="Scientific keypad with Liquid Glass keys showing 2¹⁰ = 1,024">
  <img src="docs/screenshots/converter.png" width="23%"
       alt="Unit Converter showing 42.195 kilometers as 26.219 miles">
  <img src="docs/screenshots/math-notes.png" width="23%"
       alt="Math Notes splitting a dinner bill and plotting y = x² − 4">
</p>

## Keypad and history

Swipe across the display to delete a digit. Tap **C** to clear the current
number or **AC** to start over. Holding **C** or **⌫** clears the expression.

Drag the display down to see your history. Tap an expression or its answer to
use it again. Tap **…** next to an entry to give it a label.

Turn your phone sideways to see the scientific keys. In portrait, tap the
calculator icon in the upper right and choose **Scientific**. Tap **2nd** for
inverse functions. Turn on **Liquid Glass** in **Settings > Display**.

## Math Notes

Open **Math Notes** from the calculator icon. To split a $120 dinner bill
four ways with a 15% tip, type these lines in a new note:

```text
bill = 120
tip = bill * 15%
(bill + tip) / 4 =
```

End a line with `=` to see its value. Here, each person owes $34.50.

Change `bill` to `160`. Math Notes updates the tip and shows the new share
of $46 per person.

To draw a graph, type `y = x^2 - 4` on its own line without a trailing `=`.

## Conversions and other tools

**Unit Converter** covers 405 units in 23 groups. Search by name or symbol
and star the units you use most. Feet and inches have separate fields, as do
pounds and ounces.

In **Date Calculator**, count the days between two dates or work out a
deadline. The **Duration** tab accepts expressions like `2h 30m / 3` and
shows the answer as `50m`.

**Programmer** supports bitwise operations, shifts and different word sizes.
The menu also has tools for time zones, body mass, price comparison, compound
interest and dice probability.

Hide tools in **Settings > Tools in Menu**. Choose which one opens first in
**Settings > Start Screen**.

## Home screen widgets

Use the **Calculator** keypad right on your home screen. For a shortcut to a
conversion, add the **Unit Converter** widget. Tap **+**, choose a pair such
as Celsius and Fahrenheit, then tap **Add** and **Done**. Tap the pair to
open the converter with both units selected.

Each widget has its own appearance settings.

1. Long-press the widget and choose **Settings**.
2. For the converter, tap the palette icon in **Unit Pairs**.
3. Choose a background color and text size. Set **Opacity** to **0%** for a
   transparent background.

## Privacy and backups

Calculator has no internet permission. It opts out of Android's cloud backup
and device-to-device transfer.

Before switching phones, go to **Settings > Backup > Back Up**. Choose a
password and save the encrypted file. It includes your history, notes,
favorites, time zones and settings. **Keep the password.** Calculator can't
recover it.

On the new phone, choose **Settings > Backup > Restore**, select the file and
enter your password. Restoring replaces the app's current data and settings.

Turn on **Automatic Backups** to save the first copy right away. After that,
Calculator saves a copy when you leave the app if the last backup is at least
24 hours old. It keeps the seven newest automatic backups in your folder.

<details>
<summary>Permissions and backup encryption</summary>

Calculator uses `VIBRATE` for key taps. The widgets use WorkManager,
which adds `ACCESS_NETWORK_STATE`, `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED` and
`FOREGROUND_SERVICE`. The [manifest](androidApp/src/main/AndroidManifest.xml)
removes `INTERNET` even if a dependency requests it. Release builds strip the
app's debug logs.

The app derives a key from your password with a random salt and 600,000 rounds
of PBKDF2-HMAC-SHA256. It uses AES-256-GCM to encrypt the backup and verify
both the contents and the file header.

For automatic backups, the app encrypts the derived key with a key in Android
Keystore. It never saves your password. Turning off automatic backups deletes
both keys. Your password still works with existing backups.

</details>

## License

[GNU GPL v3 or later](LICENSE) · [Copyright notices](COPYRIGHT)

[release]: https://github.com/hawkff/calculator/releases/latest
[obtainium]: https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/hawkff/calculator
