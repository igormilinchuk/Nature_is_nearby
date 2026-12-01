# Природа поруч

Android-застосунок, що показує свіжі спостереження тварин, птахів, комах, рослин і грибів поблизу вас з [iNaturalist](https://www.inaturalist.org/) і дозволяє зібрати власну добірку.

<p>
  <img src="docs/screenshots/01-catalog.png" width="200" alt="Каталог">
  <img src="docs/screenshots/02-detail.png" width="200" alt="Деталі спостереження">
  <img src="docs/screenshots/03-catalog-dark.png" width="200" alt="Каталог у темній темі">
  <img src="docs/screenshots/04-favorites.png" width="200" alt="Моя добірка">
  <img src="docs/screenshots/05-settings.png" width="200" alt="Налаштування">
</p>

## Можливості

- **Каталог** — останні спостереження в радіусі 50 км від Києва або, з дозволу на геолокацію, від вас; фільтр за групами (ссавці, птахи, комахи, рослини, гриби) з лічильниками; пошук за українською чи латинською назвою; «потягнути вниз» для оновлення.
- **Деталі** — фото, назви виду, дата, місце, координати, статус визначення й посилання на iNaturalist та Вікіпедію.
- **Моя добірка** — спостереження, позначені сердечком; зберігається на пристрої й переживає перезапуск.
- **Налаштування** — світла, темна чи системна тема; наукові назви першими.
- Окремі стани для завантаження, порожнього результату, «нічого не знайдено» й помилок мережі з кнопкою повтору.

Дані — [iNaturalist API v1](https://api.inaturalist.org/v1/docs/), ключ не потрібен. На пристрої зберігаються лише id спостережень у добірці та налаштування.

## Стек

Kotlin · Jetpack Compose · Material 3 · Navigation Compose · ViewModel + StateFlow · Kotlin Coroutines · DataStore Preferences · Retrofit + kotlinx.serialization · Coil 3 · Core SplashScreen · R8 · Gradle Kotlin DSL + version catalog. Іконки — [Lucide](https://lucide.dev) (ISC). Макет — у Figma.

- `minSdk` 24 (Android 7.0), `targetSdk` / `compileSdk` 37.
- Власна тема без динамічного кольору: `ui/theme` (кольори, типографіка, форми, відступи), спільні компоненти — `ui/common`.
- Історія розробки по лабораторних — [docs/labs.md](docs/labs.md), матеріали для Google Play — [docs/store-listing.md](docs/store-listing.md).

## Як зібрати

Потрібні Android Studio (з вбудованим JDK) і Android SDK Platform 37.

```bash
git clone https://github.com/igormilinchuk/Nature_is_nearby.git
cd Nature_is_nearby
./gradlew assembleDebug        # debug-APK: app/build/outputs/apk/debug/
./gradlew test                 # unit-тести
```

### `local.properties`

Файл не потрапляє в git. Android Studio створює його сама з рядком `sdk.dir`; для підписаного release додайте ще чотири:

```properties
# шлях до Android SDK (Android Studio додає автоматично)
sdk.dir=C\:\\Users\\<ім'я>\\AppData\\Local\\Android\\Sdk

# підпис release — keystore лежить ПОЗА репозиторієм
RELEASE_STORE_FILE=C:/Users/<ім'я>/keystores/nature-release.jks
RELEASE_STORE_PASSWORD=<пароль keystore>
RELEASE_KEY_ALIAS=nature
RELEASE_KEY_PASSWORD=<пароль ключа>
```

Ті самі значення можна передати змінними середовища з такими ж іменами (зручно для CI). Без них release збереться непідписаним.

### Ключ підпису

Створюється один раз і зберігається поза репозиторієм (термін дії 10 000 днів ≈ 27 років):

```powershell
mkdir $env:USERPROFILE\keystores
& "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -genkeypair -v `
  -keystore "$env:USERPROFILE\keystores\nature-release.jks" `
  -alias nature -keyalg RSA -keysize 4096 -validity 10000 `
  -dname "CN=<Ім'я Прізвище>, O=<організація>, C=UA"
```

Ключ, який хоч раз потрапив у публічний репозиторій, вважається скомпрометованим — тоді генеруйте новий.

### Release

```bash
./gradlew collectRelease
```

Збирає мінімізовані R8 підписані APK і AAB і кладе їх у `dist/<версія>/` разом із `mapping.txt` — файлом відповідності імен. Його треба зберігати для кожного випуску: без нього стектрейс із release не прочитати (Android Studio → *Analyze Stack Trace* або `retrace`).

Встановлення на пристрій:

```bash
adb install -r dist/1.0.0/priroda-poruch-1.0.0-app-release.apk
```
