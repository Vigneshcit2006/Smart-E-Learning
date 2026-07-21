/**
 * One-off helper: finds the first registered user in Firebase Auth and rewrites the seeded
 * notifications' userId field to that real uid, so the Notifications screen has data for
 * whichever account you registered in the app.
 */
const admin = require('firebase-admin');
const serviceAccount = require('./serviceAccountKey.json');

admin.initializeApp({ credential: admin.credential.cert(serviceAccount) });

const auth = admin.auth();
const db = admin.firestore();

async function main() {
  const result = await auth.listUsers(10);
  if (result.users.length === 0) {
    console.error('No registered users found. Register an account in the app first, then re-run this script.');
    process.exit(1);
  }

  result.users.forEach((u) => console.log(`Found user: ${u.email || '(no email)'} -> ${u.uid}`));

  const targetUid = result.users[0].uid;
  console.log(`\nUsing uid: ${targetUid} (${result.users[0].email})`);

  const snapshot = await db.collection('notifications').get();
  const batch = db.batch();
  snapshot.forEach((doc) => {
    batch.update(doc.ref, { userId: targetUid });
  });
  await batch.commit();

  console.log(`Updated ${snapshot.size} notification documents to userId=${targetUid}`);
  process.exit(0);
}

main().catch((error) => {
  console.error('Failed:', error);
  process.exit(1);
});
