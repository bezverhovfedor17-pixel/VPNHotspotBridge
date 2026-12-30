# VPN Hotspot Bridge (starter repository)

Android gateway + Windows TUN client. This is a **buildable project scaffold**, not a certified
production VPN. The transport path is:

Windows apps -> sing-box TUN -> SOCKS5 TCP/UDP -> Android Xray SOCKS inbound
             -> Xray VLESS/VMess outbound -> remote server -> Internet

## Important limitations

* Android does not expose a universal, reliable API for detecting every Wi-Fi hotspot client
  on every Realme/realme UI release. The Android app therefore runs a foreground bridge service
  and listens for authenticated Windows hello/health-check messages. The user must open the app
  once and grant notification/background permissions as required by the device.
* Android background-start restrictions mean a Windows connection cannot silently obtain VPN
  consent or always start a stopped foreground service. Use the app's **Arm bridge** action once.
* SOCKS5 UDP must be tested against the exact Xray build and phone firmware. UDP ASSOCIATE is
  implemented here by Xray; the Windows client must use a sing-box SOCKS outbound with UDP enabled.
* This project does not promise that every protocol/transport in every subscription is supported.
  Import links are parsed by the Xray core; test VLESS/VMess, TLS/REALITY, WS/gRPC and transport
  options against the bundled core version.
* Keep the Android SOCKS listener private to the hotspot network. The sample uses password auth,
  but production builds should additionally restrict peer IPs to the hotspot subnet and use a
  per-pairing random secret. Do not expose port 20808 to the public internet.

## Requirements

* Android Studio Ladybug or newer, JDK 17, Android SDK 35.
* Windows 10/11 x64, .NET 8 SDK, and administrator rights for TUN setup.
* sing-box Windows binary and Wintun runtime from their official releases. Do not download
  binaries from unofficial mirrors.
* An Xray-core Android-compatible build. This scaffold deliberately leaves the core adapter
  behind an interface: integrate a maintained Android Xray wrapper/library and pin its version.
  The Xray executable is not assumed to be runnable directly on Android.

## Build

Android:
1. Open `android/` in Android Studio.
2. Add a maintained Android Xray-core binding implementing `XrayEngine`.
3. Put your tested core configuration into the app's private storage (the UI accepts a VLESS/
   VMess URI, but parsing and profile-to-core conversion must be implemented by the adapter).
4. Build > Build APK(s). The output is under `android/app/build/outputs/apk/`.

Windows:
1. Install .NET 8 SDK.
2. Place official `sing-box.exe` and Wintun files in `windows/VpnBridge/Runtime/`.
3. Run `dotnet publish windows/VpnBridge/VpnBridge.csproj -c Release -r win-x64 --self-contained true`.
4. Run the resulting app as Administrator. The sample UI writes a sing-box config and starts
   sing-box; it does not install a Windows service or an MSI/EXE installer.

## Pairing / addresses

The Android app displays its current Wi-Fi address and listens on TCP 20808 for SOCKS5.
The Windows client currently uses `192.168.43.1` as a placeholder. Replace it with the address
shown by Android, or implement discovery/pairing. Realme hotspot gateway addresses can differ.

## Security / production checklist

* Pairing QR containing endpoint + random credential; rotate credentials.
* Restrict inbound peer address to active hotspot subnet.
* TLS-authenticated control channel; SOCKS5 credentials alone are not encrypted over Wi-Fi.
* Robust URI parser and subscription refresh with explicit user consent.
* Route exclusions for the local hotspot gateway to prevent tunnel recursion.
* DNS leak tests, IPv4/IPv6 tests, UDP/QUIC/WebRTC tests, sleep/resume, Wi-Fi changes.
* Kill switch and recovery path before enabling strict routing.
* Do not claim "all traffic" until packet-capture and leak tests pass.
