# LwSpawn

[![Paper](https://img.shields.io/badge/Paper-1.21-2f6fb3?style=flat-square)](https://papermc.io/)
![Minecraft](https://img.shields.io/badge/Minecraft-1.21-3fa34d?style=flat-square)
![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square)
![Version](https://img.shields.io/badge/version-1.0.0-blue?style=flat-square)

Красивый спавн с градиентами, тёплым телепортом и правами LuckPerms

[Скачать последний релиз](https://github.com/InkVortexOff/LwSpawn/releases/latest) · [Все релизы](https://github.com/InkVortexOff/LwSpawn/releases) · [Сообщить о проблеме](https://github.com/InkVortexOff/LwSpawn/issues)

## Возможности

- **Красивый спавн с градиентами, тёплым телепортом и правами LuckPerms**
- Команда `/spawn` — Телепортирует на спавн
- Команда `/setspawn` — Устанавливает точку спавна
- Команда `/spawnreload` — Перезагружает конфигурацию LwSpawn
- Гибкая конфигурация (`config.yml`): разделы `settings`, `messages`.
- Необязательные интеграции: LuckPerms.

## Команды

| Команда | Описание |
| --- | --- |
| `/spawn` | Телепортирует на спавн · `/spawn [название|игрок]` |
| `/setspawn` | Устанавливает точку спавна · `/setspawn [название] [-w]` |
| `/spawnreload` | Перезагружает конфигурацию LwSpawn · `/spawnreload` |

## Права

| Право | Назначение |
| --- | --- |
| `lwspawn.use` | Базовый доступ к команде /spawn |
| `lwspawn.setspawn` | Доступ к команде /setspawn |
| `lwspawn.others` | Телепортация других игроков на спавн |
| `lwspawn.reload` | Перезагрузка конфигурации |
| `lwspawn.bypass.cooldown` | Игнорировать кулдаун телепорта |
| `lwspawn.bypass.warmup` | Игнорировать задержку телепорта |
| `lwspawn.admin` | Все административные права LwSpawn |

## Установка

1. Скачайте `LwSpawn-1.0.0.jar` со страницы релизов.
2. Положите jar в папку `plugins/` сервера Paper.
3. Запустите сервер — конфигурация появится в `plugins/LwSpawn/config.yml`.

## Сборка из исходников

```bash
mvn clean package
```

## Автор

Разработано студией **InkVortexOff**.

## Лицензия

MIT — см. файл [LICENSE](LICENSE).
