RT PRO HEADSHOT VISUAL PANEL

এটি নতুন Android Studio project। HTML WebView-এর ভিতরে চলে এবং Native Android Service দিয়ে draggable RT bubble, FOV circle ও crosshair দেখায়।

Build:
1) ZIP Extract করুন।
2) Android Studio > Open > এই project folder নির্বাচন করুন।
3) Gradle Sync শেষ হতে দিন (Android Gradle Plugin 8.7.3, compileSdk 35)।
4) Build > Build APK(s)।
5) app/build/outputs/apk/debug/app-debug.apk ইনস্টল করুন।
6) অ্যাপ খুলে START FLOATING PANEL চাপুন।
7) Android-এর Display over other apps permission Allow করুন।
8) অ্যাপে ফিরে START আবার চাপুন। Free Fire-এ গিয়ে RT bubble ট্যাপ করুন।

গুরুত্বপূর্ণ সীমাবদ্ধতা:
- এটি FOV circle/crosshair-এর visual overlay; auto headshot বা aim-bot নয়।
- এটি enemy location বা game memory access করে না।
- Anti-ban bypass নেই; কোনো third-party tool ban থেকে নিরাপত্তা নিশ্চিত করতে পারে না।
- FPS/Ping গেমের private telemetry ছাড়া নির্ভরযোগ্যভাবে পড়া যায় না।
