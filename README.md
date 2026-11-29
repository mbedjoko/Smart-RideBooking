# 🚖 Smart Ride Booking App

A smart transportation and ride booking solution for rural, semi-urban, and urban communities in Cameroon.
It helps users find available vehicles (bikes, taxis, buses), check seat availability, pricing, and book rides in real-time.

---

## 📱 Features

* 🗺️ Live map with GPS tracking
* 📍 Pickup and drop-off location selection
* 🚗 Real-time vehicle availability and status
* 💬 Ride request and confirmation
* 🔐 User authentication and profile management
* 📊 Booking history and trip summary

---

## 🛠️ Tech Stack

* **Language:** Java
* **IDE:** Android Studio
* **Backend:** Firebase (Authentication & Cloud Firestore)
* **APIs:** Google Maps API, OpenRouteService
* **UI:** Material Design

---

## 🚀 Getting Started

1. Clone the repo:

   ```bash
   git clone https://github.com/mbedjoko/Smart-RideBooking.git
   ```

2. Open the project in **Android Studio**.

3. Create a `secrets.properties` file in the project root (it is git-ignored) with your Google Cloud keys:

   ```properties
   MAPS_API_KEY=your_maps_key
   PLACES_API_KEY=your_places_key
   ```

   Without it the app still builds using the placeholders in `local.defaults.properties`, but maps won't load. Firebase is configured through `app/google-services.json`.

4. Run the app on your emulator or Android device.

---

## 📷 Screenshots (optional)

*Add screenshots of your app's UI here for visual context.*

---

## 🤝 Contributing

Pull requests are welcome. For major changes, please open an issue first to discuss what you’d like to change.

---

## 📩 Contact

Made with ❤️ by **Mike Bedjoks**
📧 Email: `m.mekeme@yahoo.com`
🌍 GitHub: [@MikeBedjoks](https://github.com/mbedjoko)


