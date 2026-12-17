# Mobile data switch 2.0

**[Download the signed APK](https://github.com/Nonmant/MobileDataSwitch/releases/download/v2.0/MobileDataSwitch-2.0.apk)** · [Release notes and checksum](https://github.com/Nonmant/MobileDataSwitch/releases/tag/v2.0) · [Build APK](https://github.com/Nonmant/MobileDataSwitch/actions/workflows/build-apk.yml)

One APK works across CPU architectures. You'll need to set up two Samsung routines once.

Turn mobile data on or off from Quick Settings without a confirmation dialog. The tile sends a silent notification to Samsung Modes and Routines, which changes the mobile data setting.

Tested on Galaxy S23 with One UI 8 and Modes and Routines 4.9.04.13, including after a reboot. The APK requires Android 12 or later and a Samsung phone with the **Notification received** condition and **Mobile data** action. The automatic Add button is available on Android 13 and later. The phone must allow APK installation.

## One-time setup

1. Open MobileDataSwitch-2.0.apk from Downloads, install and open **Mobile data switch**. Allow notifications. It posts a short silent signal when tapped.
2. Tap **Open Routines**, then **+**. Under **If**, choose **Notification received**. Samsung may request notification access for Modes and Routines. It lets Samsung read all notifications, including personal messages. Only proceed if you accept that access. Mobile data switch itself cannot read other apps' notifications.
3. Under **Apps**, select only **Mobile data switch**. Select **Notification with specific keyword**, type `DataOn`, press **+**, then **Done**. Under **Then**, choose **Connections → Mobile data → On**. Save as **Mobile data on**.
4. Repeat for `DataOff` and **Off**. Save as **Mobile data off**.
5. In Mobile data switch, tap **Add to Quick Settings → Add**. Use the pencil in Quick Settings to position the button or to add it manually. Samsung's original button still asks for confirmation.

Tap the new arrows to change mobile data. The icon reflects whether data is enabled for the default SIM. The **Enable button** switch disables the tile without changing the radio. Keep notifications enabled for this app.

To remove, delete the two routines and uninstall **Mobile data switch** through Settings → Apps. Revoke Samsung's notification access if you enabled it solely for these routines. No USB helper is required.

## GitHub Actions

[Build APK](https://github.com/Nonmant/MobileDataSwitch/actions/workflows/build-apk.yml) builds and verifies the app on pushes and pull requests to `main`, published releases, and manual runs. The `MobileDataSwitch-unsigned` artifact requires signing before installation. For a ready-to-install APK, use the [signed release](https://github.com/Nonmant/MobileDataSwitch/releases/download/v2.0/MobileDataSwitch-2.0.apk).

For a signed build, select **Run workflow** on `main` and download **MobileDataSwitch-release** under **Artifacts** in the completed run. GitHub requires sign-in for these ZIP downloads. Only manual runs on `main` can use the signing key in the restricted `release` environment. The signing job verifies the certificate before uploading the APK.

## Build and sign locally

Install Bash, zip, JDK 17, Android SDK Platform 34 and Build Tools 34.0.0. Set `JAVA_HOME` to the JDK directory and `ANDROID_HOME` to the SDK directory. Run `./build.sh` to create `out/MobileDataSwitch-unsigned.apk`.

Android requires a signed APK. For your first build, generate a signing key outside the repository. Keep the key and its password for future updates.

```bash
"$JAVA_HOME/bin/keytool" -genkeypair -keystore "$HOME/MobileDataSwitch.p12" \
  -alias mobiledata -keyalg RSA -keysize 3072 -validity 10000
```

Sign and verify each build with the same key. The signing tool prompts for the password.

```bash
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/build-tools/34.0.0:$PATH"
apksigner sign --ks "$HOME/MobileDataSwitch.p12" \
  --out out/MobileDataSwitch-2.0.apk out/MobileDataSwitch-unsigned.apk
apksigner verify out/MobileDataSwitch-2.0.apk
```

Transfer `out/MobileDataSwitch-2.0.apk` to the phone and follow the setup steps above. Android will reject updates signed with a different key.
