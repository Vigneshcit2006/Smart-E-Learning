/**
 * Firestore seed script for the Smart E-Learning app.
 *
 * Usage:
 *   1. npm install firebase-admin
 *   2. Download a service account key from Firebase Console
 *      (Project Settings -> Service Accounts -> Generate new private key)
 *      and save it as sample_data/serviceAccountKey.json (gitignored).
 *   3. (Optional) In notifications.json, replace "REPLACE_WITH_TEST_USER_UID"
 *      with a real Firebase Auth UID you've registered in the app so the
 *      Notifications screen has data to display for that test account.
 *   4. node seed.js
 */

const admin = require('firebase-admin');
const serviceAccount = require('./serviceAccountKey.json');

const categories = require('./categories.json');
const courses = require('./courses.json');
const lessons = require('./lessons.json');
const reviews = require('./reviews.json');
const notifications = require('./notifications.json');

admin.initializeApp({
  credential: admin.credential.cert(serviceAccount)
});

const db = admin.firestore();

async function seedCollection(collectionName, documents) {
  const batch = db.batch();
  documents.forEach((doc) => {
    const ref = db.collection(collectionName).doc(doc.id);
    batch.set(ref, doc, { merge: true });
  });
  await batch.commit();
  console.log(`Seeded ${documents.length} documents into "${collectionName}"`);
}

async function main() {
  await seedCollection('categories', categories);
  await seedCollection('courses', courses);
  await seedCollection('lessons', lessons);
  await seedCollection('reviews', reviews);
  await seedCollection('notifications', notifications);
  console.log('Seeding complete.');
  process.exit(0);
}

main().catch((error) => {
  console.error('Seeding failed:', error);
  process.exit(1);
});
