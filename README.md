# Filmi Duniya Rewards

यह शुरुआती Android project है। इसमें Home, Bollywood/Hollywood/South Indian quiz, सही जवाब पर 10 in-app coins और wallet है।

## मोबाइल से APK बनाने का तरीका
1. इस ZIP को extract करें।
2. GitHub में नया repository बनाकर इसके सभी files upload करें।
3. GitHub में Actions tab खोलें। `Build Android APK` workflow चलने दें।
4. सफल build के बाद workflow run के नीचे Artifacts से `Filmi-Duniya-Rewards-debug` डाउनलोड करें।
5. ZIP artifact खोलकर `app-debug.apk` इंस्टॉल करें।

यह अभी शुरुआती demo APK project है, production release नहीं। इसमें अभी AdMob, server/database, login, leaderboard और real quiz content management शामिल नहीं हैं। AdMob test ads बाद में जोड़ेंगे; live ads से पहले policy-compliant setup और testing जरूरी है.
