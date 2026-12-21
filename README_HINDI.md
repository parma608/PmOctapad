# Parma SPD-20Pro — Android Source Project

यह Android Studio का शुरुआती native Kotlin प्रोजेक्ट है। यह अभी install करने योग्य APK नहीं है।

## अभी मौजूद सुविधाएँ
- Landscape स्क्रीन और बिना विज्ञापन वाला बेसिक इंटरफेस
- 10 टच पैड
- हर पैड पर अधिकतम 4 WAV sample slots
- ZIP से WAV निकालकर पहले 40 samples को 10 × 4 slots में लगाना
- अलग WAV चुनकर किसी पैड/लेयर में लगाना
- Pitch और Master Volume के बेसिक कंट्रोल
- 3 बेसिक थीम
- Android के document picker से फाइल चुनना; इंटरनेट की जरूरत नहीं

## APK बनाने के लिए
1. कंप्यूटर पर Android Studio इंस्टॉल करें।
2. इस ZIP को extract करें।
3. Android Studio में `ParmaSPD20Pro` फोल्डर खोलें।
4. Gradle sync पूरा होने दें और मांगे गए Android SDK components इंस्टॉल करें।
5. `Build > Build Bundle(s) / APK(s) > Build APK(s)` चुनें।
6. Debug APK आम तौर पर `app/build/outputs/apk/debug/app-debug.apk` में बनेगा।
7. APK को Android 12 मोबाइल में भेजकर इंस्टॉल करें। Unknown app install permission की जरूरत पड़ सकती है।

## महत्वपूर्ण सीमाएँ
यह alpha starter है, पूर्ण Roland SPD-20 PRO-स्तर का उत्पाद नहीं। Advanced FX Send, Pan, Decay, Reverb/Delay DSP, patch save/load library, robust unlimited patch management, velocity layers, audio latency tuning और अलग-अलग Android डिवाइस पर testing अभी बाकी हैं। ZIP import अभी WAV files को क्रम से पहले 40 slots में लगाता है; यह Roland के proprietary patch format को नहीं पढ़ता।

4 GB RAM वाले फोन पर बड़े sample packs को एक साथ memory में load करना सीमित करना होगा। वास्तविक unlimited patch count फोन की खाली storage और memory पर निर्भर होगा।
