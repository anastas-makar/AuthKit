# AuthKit

Общая часть авторизации Android: локальная Auth-сессия, подпись запросов и хранение секрета, идентификатор устройства, сохранение персонального ключа и выход. Вход через конкретного провайдера реализуется отдельно (сейчас AuthVk). Google в эту версию не входит.

## Подключение

`pro.progr:auth-kit:0.1.0-alpha` из GitHub Packages:
`https://maven.pkg.github.com/anastas-makar/AuthKit`. Для чтения пакетов настройте GitHub Packages credentials в Gradle. Зависимости AuthApi, PersonalCrypto и Diagnostics находятся в отдельных репозиториях GitHub Packages.

В Composition Root создайте один экземпляр `pro.progr.authkit.Auth(context, diagnostics)` и передайте его как `AuthInterface` в сетевые клиенты и провайдер авторизации. `AuthSessionManager(auth, personalCrypto, diagnostics)` сохраняет результат обмена токена через `save(AuthSessionResult(...))`, проверяет согласованность локальной сессии и ключа через `normalizeLocalAuthorizationState()` и завершает сессию через `logout(SessionApi)`. Подписанный клиент создаётся через `SessionApiProvider.api(auth, authApiBaseUrl)`; адрес должен быть HTTPS и заканчиваться на `/`.

Вход, повторное подтверждение и удаление аккаунта остаются у провайдера. Очистку баз приложения выполняет хост после успешного удаления. Проверка привязки устройства к аккаунту остаётся на сервере.

## Сборка

JDK 17, Android SDK 36. Запустите `./gradlew :app:assembleRelease` (Windows: `gradlew.bat :app:assembleRelease`). Для публикации используйте `:app:publishReleasePublicationToGitHubPackagesRepository`. Укажите `gpr.user` и `gpr.token` в пользовательском Gradle properties либо `GITHUB_USERNAME` и `GITHUB_TOKEN` в окружении. Для доступа к другим приватным пакетам токен должен иметь права чтения этих пакетов. Не добавляйте токены в репозиторий.
