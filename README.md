# Farmers-App: A Comprehensive Agriculture Digital Platform

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.22-blue.svg)](https://kotlinlang.org/)
[![Gradle](https://img.shields.io/badge/Gradle-8.7-green.svg)](https://gradle.org/)
[![Android SDK](https://img.shields.io/badge/Min%20SDK-21-orange.svg)](https://developer.android.com/about/dashboards)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM-lightgrey.svg)](https://developer.android.com/jetpack/guide)

Farmers-App is a full-featured Android application designed to empower farmers with modern digital tools. It provides a centralized platform for e-commerce, real-time market data, weather forecasting, and social knowledge sharing.

---

## 🌟 Key Features

### 🛒 E-Commerce & Marketplace
- **Product Catalog**: Browse agricultural tools, fertilizers, and machinery.
- **Cart Management**: Real-time cart updates synced with Firebase Realtime Database.
- **Secure Payments**: Integrated **RazorPay** gateway for safe and fast transactions.
- **Order Tracking**: Comprehensive history of past orders with delivery status.

### 🌤 Live Weather Forecasting
- **Dynamic Updates**: Accurate 5-day weather forecasts using the **OpenWeather API**.
- **Location Awareness**: Automatic local weather detection using **Fused Location Services**.
- **Detailed Metrics**: Humidity, wind speed, and temperature trends.

### 📊 APMC Market Statistics
- **Market Data**: Daily pricing updates for commodities across various Indian states and districts.
- **Filtering**: State and district-wise filtering to find local market rates.

### 📱 Social Knowledge Sharing
- **Community Posts**: Create and share knowledge via text, images, and videos.
- **Real-time Feed**: Interactive social wall powered by **Firebase Firestore**.
- **Media Support**: Seamless media uploading via **Firebase Storage**.

### 📖 Educational Resources
- **Krishi Yojna**: Detailed information on government schemes and eligibility.
- **Farming Articles**: Curated guides on crops, machinery, and modern farming techniques.

---

## 🛠 Tech Stack

- **Language**: Kotlin
- **Architecture**: MVVM (Model-View-ViewModel)
- **UI Components**: ViewBinding, Material Design 3, Fragment Navigation
- **Networking**: Retrofit, Gson, OkHttp
- **Database**: Firebase (Auth, Firestore, Realtime DB, Storage)
- **Async Processing**: Kotlin Coroutines
- **Image Loading**: Glide, Picasso
- **Dependency Injection**: Kodein
- **Payments**: RazorPay SDK

---

## 🚀 Modernization & Refactoring (2026 Update)

This project underwent a major architectural overhaul to meet 2026 Android standards:
- **Build System**: Upgraded from Gradle 6.0 to **Gradle 8.7** and AGP 8.2.2.
- **View Layer**: Migrated the entire codebase from deprecated *Kotlin Android Extensions (Synthetics)* to **ViewBinding** for improved safety and performance.
- **Compatibility**: Added support for **Android 14 (API 34)**, including mandatory `android:exported` manifest updates.
- **JVM**: Updated to **Java 17/21** toolchain support.

---

## 📸 Screenshots

| Login | Dashboard | E-Commerce | Weather |
|---|---|---|---|
| ![Login](https://via.placeholder.com/200x400?text=Login) | ![Dashboard](https://via.placeholder.com/200x400?text=Dashboard) | ![E-comm](https://via.placeholder.com/200x400?text=E-Commerce) | ![Weather](https://via.placeholder.com/200x400?text=Weather) |

---

## ⚙️ Setup & Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/NarasimhaReddyVinay/Farmers-app.git
   ```
2. Place your `google-services.json` file in the `app/` directory.
3. Add your OpenWeather API key and RazorPay keys to `res/values/strings.xml`.
4. Open the project in Android Studio (Iguana or newer).
5. Build and run on an emulator or physical device (API 21+).

---

## 👨‍💻 Author
**Narasimha Reddy Vinay**
- [GitHub](https://github.com/NarasimhaReddyVinay)
- [LinkedIn](https://www.linkedin.com/in/YOUR_LINKEDIN_PROFILE)
