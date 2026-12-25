/**
 * SPI IT Club — Official App Configuration (v3.0)
 * Developed by Salman Sadik Siam (সালমান সাদিক সিয়াম)
 * Dept. of CST, Shariatpur Polytechnic Institute | Est. 2025
 *
 * Fill in your Firebase & Cloudinary credentials below, then commit to GitHub Pages / Netlify.
 * Note: Firebase Web API keys are public client identifiers — real security is enforced by
 * firestore.rules and database.rules.json. NEVER put admin secrets or Cloudinary API Secret here.
 */
window.SPI_CONFIG = {
  app: {
    clubName: "SPI IT Club",
    clubShort: "SPI IT",
    institute: "Shariatpur Polytechnic Institute",
    department: "Dept. of CST",
    established: "2025",
    currentSession: "2026-27",
    sessions: ["2026-27", "2025-26", "Alumni"],
    developerName: "Salman Sadik Siam",
    developerNameBn: "সালমান সাদিক সিয়াম",
    developerRole: "Vice President (2026–27) & Lead Developer",
    version: "3.0.0",
    // Leave empty to auto-detect current deployed URL for QR verification links
    verifyBaseUrl: ""
  },

  // Step 1: Firebase Console -> Project Settings -> Your Apps -> Web App -> firebaseConfig
  firebase: {
    apiKey: "",
    authDomain: "",
    databaseURL: "",       // Optional but recommended: enables live Online dots & Typing indicator
    projectId: "",
    storageBucket: "",
    messagingSenderId: "",
    appId: "",
    vapidKey: ""           // Optional: Cloud Messaging -> Web Push certificates key pair
  },

  // Step 2: Cloudinary Dashboard -> Settings -> Upload -> Add unsigned Upload Preset
  // Keeps Firestore & localStorage fast by storing only lightweight HTTPS image URLs!
  cloudinary: {
    cloudName: "",
    uploadPreset: "",
    folder: "spi-it-club"
  }
};
