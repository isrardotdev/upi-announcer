# 💸 UPI Announcer

**UPI Announcer** is a lightweight Android app that turns any smartphone into a *free UPI soundbox* — no monthly rentals, no hardware needed.

When a payment SMS arrives from your bank, the app parses the amount and **speaks it aloud** using Text-to-Speech (TTS).  
Perfect for small shops or stalls where you want instant audio confirmation of received UPI payments.

---

## 🚀 Features

- 🔊 **Instant Voice Alerts** — Announces received payments using the phone’s speaker.  
- 📩 **SMS-Based Detection** — Works entirely offline; no API or internet required.  
- 🧠 **Smart Parsing** — Ignores debit or outgoing messages, only announces credited amounts.  
- 🏦 **Configurable Sender ID** — You can set the exact bank sender ID (e.g. `VD-IDFC-S`, `ID-CANARABANK-DS`, etc.).  
- 🔐 **Privacy-Friendly** — Doesn’t upload data anywhere. Everything happens locally on the device.  
- 🧰 **No Root / No Ads** — 100% free and open source.

---

## 📱 How It Works

1. The app listens for incoming SMS messages.  
2. When a message arrives, it checks if the sender matches your saved **bank SMS ID**.  
3. It analyses the text — if it detects words like `credited`, `payment received`, etc.  
4. It extracts the amount (₹/INR/Rs.) and announces it via Android’s **Text-to-Speech** engine.
