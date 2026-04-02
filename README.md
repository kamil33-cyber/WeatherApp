# Weather App

Modern Android Weather Application using Jetpack Compose, Kotlin, MVVM, and Open-Meteo API.

## Features
- Current Weather
- Hourly & 7-Day Forecast
- Search and Add Cities
- Dark/Light Theme Support
- Material 3 Design
- Offline Caching (Repository Pattern)

## Prerequisites
- Android Studio Iguana (or newer recommended)
- Android SDK 34
- Kotlin 1.9.22
- AGP 8.2.2

## Installation
1. Open Android Studio.
2. Select "Open Project" and choose this directory (`C:\Users\kamil\.gemini\antigravity\scratch\WeatherApp`).
3. Click "Sync Project with Gradle Files" (elephant icon).
4. Run the application on an emulator or physical device.

## Telefonunuzda (Fiziksel Cihazda) Test Etme
Uygulamayı kendi Android telefonunuzda test etmek için şu adımları izleyin:
1. **Geliştirici Seçeneklerini Açın:** Telefonunuzda *Ayarlar > Telefon Hakkında (veya Yazılım Bilgileri)* menüsüne gidin ve **Yapı Numarası (Build Number)** üzerine arka arkaya 7 kere dokunun.
2. **USB Hata Ayıklamayı (USB Debugging) Etkinleştirin:** *Ayarlar > Geliştirici Seçenekleri* menüsüne gidin ve **USB Hata Ayıklama** seçeneğini açık hale getirin.
3. **Cihazı Bilgisayara Bağlayın:** Telefonunuzu bir USB kablosu ile bilgisayarınıza bağlayın. Telefon ekranında "USB Hata Ayıklamasına izin verilsin mi?" şeklinde bir uyarı çıkarsa onaylayın.
4. **Android Studio'dan Çalıştırın:** Android Studio'nun üst menüsünde (Run butonunun solunda) kendi cihazınızın adını göreceksiniz. Onu seçin ve yeşil **Run (Play)** butonuna basarak uygulamayı telefonunuza yükleyin.

## Technologies Used
- Jetpack Compose
- Kotlin Coroutines & Flow
- Retrofit & Gson
- ViewModel
- Material 3
