GPS Server for OpenCPN (Free)
Use your Android phone as the GPS for OpenCPN on your laptop, over Wi-Fi. No USB GPS puck needed.

The phone sends its position, speed and course to OpenCPN once per second, also with the screen locked. Several laptops can use the same phone.

Free version: everything works, but each session lasts 2 hours and you can start another one any time. GPS Server for OpenCPN (Pro) has no time limit.

How to connect
1. Open the app, allow location and the battery exemption, tap Start, note the IP address.
2. OpenCPN: Options > Connections > Add Connection > Network, TCP, the phone's IP, port 10110, tick Receive Input.

Installing
Requires Android 8.0 or newer. Coming soon to Google Play; until then you install the APK file. Android will show an "unrecognized app" / Play Protect warning and ask you to allow installs from this source the first time. That is normal for apps installed outside Google Play.

For coders: open source (MIT), github.com/Trozovka/gps-server-for-opencpn-free

Made by John Winsome Munar, Master Mariner.

Note: A backup and practice GPS source. Not a certified navigation input; do not make it your only means of fixing the position. An independent app, not made by the OpenCPN project.
