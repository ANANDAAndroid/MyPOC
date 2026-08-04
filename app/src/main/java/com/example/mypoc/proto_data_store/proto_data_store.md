These are related but solve different problems. Here's a practical comparison for Android development.

| Feature               | Preferences DataStore | Proto DataStore     | JSON DataStore (custom)                |
| --------------------- | --------------------- | ------------------- | -------------------------------------- |
| Schema                | ❌ No                  | ✅ Yes (Proto file)  | ❌ No                                   |
| Type Safety           | ❌ String keys         | ✅ Compile-time safe | ⚠️ Depends on model                    |
| Performance           | ⭐⭐⭐⭐                  | ⭐⭐⭐⭐⭐               | ⭐⭐⭐                                    |
| Serialization         | Key-value             | Protocol Buffers    | JSON (Kotlin Serialization/Gson/Moshi) |
| File Size             | Small                 | Very small          | Larger                                 |
| Readability           | No                    | No (binary)         | Yes                                    |
| Migration             | Easy                  | Easy                | Manual                                 |
| Recommended by Google | ✅                     | ✅                   | ❌ (not official)                       |

---

# 1. Preferences DataStore

Think of it as a better `SharedPreferences`.

Instead of

```kotlin
sharedPreferences.getString("name", "")
```

you write

```kotlin
val NAME = stringPreferencesKey("name")
```

and save

```kotlin
dataStore.edit {
    it[NAME] = "Ananda"
}
```

### File

```
preferences_pb
```

Although the file ends with `_pb`, it is **not Proto DataStore**. It's an internal binary format that DataStore uses for key-value preferences.

### Advantages

* Easy to use
* Good replacement for SharedPreferences
* No schema to maintain

### Disadvantages

* Uses string keys
* Can accidentally use the wrong key
* No nested objects
* No compile-time checking

Best for:

* Theme
* Language
* First launch
* Notification enabled
* Boolean flags

---

# 2. Proto DataStore

Proto DataStore stores a **strongly typed object**.

First you define a schema.

```proto
syntax = "proto3";

message User {

    string name = 1;

    int32 age = 2;

    bool premium = 3;

}
```

Android Studio generates Kotlin/Java classes automatically.

Then you use

```kotlin
dataStore.updateData {
    it.toBuilder()
        .setName("Ananda")
        .setAge(25)
        .build()
}
```

Notice there are **no string keys**.

Everything is generated.

### Advantages

* Type safe
* Compile-time validation
* Nested objects
* Smaller file size
* Faster serialization
* Great for complex settings

### Disadvantages

* Need to maintain a `.proto` schema
* Learning curve

Best for:

* User profile
* Authentication state
* Complex app settings
* Offline configuration

---

# 3. JSON DataStore

Google doesn't provide a "JSON DataStore." This usually means storing a JSON string yourself, often in a file or inside Preferences DataStore.

For example:

```kotlin
@Serializable
data class User(
    val name: String,
    val age: Int
)
```

Save it:

```kotlin
Json.encodeToString(user)
```

Read it:

```kotlin
Json.decodeFromString<User>(json)
```

### Advantages

* Human readable
* Easy to debug
* Flexible

### Disadvantages

* Larger than binary
* Slower than Proto
* Manual serialization
* Easier to break compatibility

Best for:

* Import/export
* Debugging
* Local cache
* APIs

Not ideal for app preferences.

---

# Performance Comparison

Imagine this object:

```kotlin
User(
    name = "Ananda",
    age = 25,
    premium = true
)
```

Approximate storage size:

| Format                  | Size      |
| ----------------------- | --------- |
| JSON                    | ~60 bytes |
| Proto                   | ~18 bytes |
| XML (SharedPreferences) | ~90 bytes |

Proto is much more compact because it stores data in a binary format.

---

# What is Protocol Buffers (Protobuf)?

Protocol Buffers (often called **Protobuf**) is Google's binary serialization format.

Think of it as a faster, smaller alternative to JSON or XML.

JSON:

```json
{
  "name": "Ananda",
  "age": 25
}
```

Proto schema:

```proto
message User {

  string name = 1;

  int32 age = 2;

}
```

Stored internally as binary (not human-readable), which makes it:

* Smaller
* Faster
* Safer

Google uses Protobuf extensively in products like Android, Google Maps, Gmail, and gRPC.

---

# Why the numbers (`= 1`, `= 2`)?

```proto
message User {

    string name = 1;

    int32 age = 2;

}
```

Those are **field numbers**, not indexes.

They identify each field in the binary format.

Changing them after release can break compatibility, so they should remain stable.

---

# What is Google Tink?

**Google Tink** is an open-source cryptography library created by Google.

Instead of dealing directly with low-level APIs like `Cipher`, `SecretKey`, `IvParameterSpec`, and `KeyStore`, Tink provides a simpler, safer interface.

Without Tink:

```kotlin
Cipher
SecretKey
GCMParameterSpec
IV
Base64
KeyGenerator
AndroidKeyStore
```

With Tink:

```kotlin
val ciphertext = aead.encrypt(
    plaintext.toByteArray(),
    null
)

val plaintext = aead.decrypt(
    ciphertext,
    null
)
```

Tink manages many cryptographic details for you while using modern algorithms.

---

# Why use Tink instead of `Cipher`?

Writing encryption correctly with the Android cryptography APIs can be error-prone.

You need to handle:

* IV generation
* AES mode
* Padding
* Key rotation
* Key storage
* Encoding
* Authentication

Tink reduces the chances of making security mistakes by providing safe defaults.

---

# Relationship Between Them

```text
                Your Data
                    │
                    ▼
        Encrypt? (Optional)
                    │
        ┌───────────┴───────────┐
        │                       │
        ▼                       ▼
 Android Keystore          Google Tink
        │                       │
        └───────────┬───────────┘
                    ▼
             Proto DataStore
                    │
                    ▼
             Binary File (.pb)
```

* **DataStore** is responsible for storing data.
* **Protobuf** defines the structure of the data and serializes it efficiently.
* **Google Tink** encrypts and decrypts data before it is stored or after it is read.
* **Android Keystore** securely stores or protects cryptographic keys.

### Which should you choose?

* **Preferences DataStore**: Simple key-value settings like theme, language, or onboarding.
* **Proto DataStore**: Complex or structured application settings and user state where type safety matters.
* **JSON**: Import/export, debugging, or interoperating with APIs—not the preferred format for app preferences.
* **Google Tink**: Use alongside DataStore when the stored data is sensitive (such as access tokens or refresh tokens), as DataStore itself does not provide encryption.
