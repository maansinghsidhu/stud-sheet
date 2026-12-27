# गोपनीयता नीति — StudSheet (`com.northfield.studsheet`)

**प्र प्रभावी तिथि:** 27 दिसंबर, 2026  
**डेवलपर:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**पता:** 89 Queens Head Road, Birmingham, UK  
**ऑनलाइन नीति URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet

## 1. स्थानीय-प्रथम ऑफ़लाइन संचालन
StudSheet डिफ़ॉल्ट रूप से 100% ऑफ़लाइन काम करता है। सभी ड्राईवॉल शीट टेकऑफ़, रफ ओपनिंग्स, फ्रेमिंग गणना, यूनिट प्राइस बुक और जॉब इतिहास आपके डिवाइस पर Room SQLite और Android DataStore में स्थानीय रूप से संग्रहीत होते हैं। हमें खाता पंजीकरण की आवश्यकता नहीं है, और StudSheet में शून्य विज्ञापन SDK या तृतीय-पक्ष एनालिटिक्स ट्रैकर्स हैं।

## 2. वैकल्पिक Google साइन-इन & क्लाउड क्रू सिंक (Pro)
यदि आप उपकरणों में प्रोजेक्ट सिंक करने के लिए Google Credential Manager के माध्यम से साइन इन करना चुनते हैं, तो StudSheet Firebase Identity Platform (टेनेंट `stud-sheet-wo23f`) का उपयोग करके प्रमाणित करता है और Cloud Firestore (`stud-sheet`) में आपके निजी `users/{uid}` पथ के तहत केवल आपके सिंक किए गए टेकऑफ़ रिकॉर्ड संग्रहीत करता है। आप अपने स्थानीय डेटा को बरकरार रखते हुए किसी भी समय साइन आउट कर सकते हैं।

## 3. वैकल्पिक AI ब्लूप्रिंट & दीवार फोटो निष्कर्षण (Pro)
जब आप ज़ीरो-परमिशन Android फोटो पिकर (`PickVisualMedia`) के माध्यम से फ्लोरप्लान या फ़्रेमयुक्त दीवार की फोटो चुनते हैं, तो StudSheet कमरे के आयाम और रफ ओपनिंग्स निकालने के लिए केवल उस चयनित छवि को Firebase AI Logic (`gemini-2.5-flash`) को भेजता है। StudSheet व्यापक `READ_MEDIA_IMAGES` या `CAMERA` अनुमति का अनुरोध नहीं करता है।

## 4. Google Play बिलिंग
इन-ऐप सदस्यता और आजीवन अनलॉक विशेष रूप से Google Play बिलिंग द्वारा संसाधित किए जाते हैं। Northfield Software LTD कभी भी आपके भुगतान कार्ड का विवरण प्राप्त या संग्रहीत नहीं करता है।

## 5. संपर्क & डेटा विलोपन
सिंक किए गए क्लाउड डेटा को हटाने का अनुरोध करने या गोपनीयता प्रश्न पूछने के लिए, `maanindersinghsidhu@gmail.com` पर संपर्क करें।
