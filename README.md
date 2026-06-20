# Alerta Severo Killer

App Android simples para lembrar, apos reiniciar o celular, de conferir se os alertas de emergencia sem fio foram reativados.

O app nao altera a configuracao sozinho. Ele mostra uma notificacao depois do boot e, ao tocar nela, tenta abrir a tela de Alertas de Emergencia sem Fio usando rotas conhecidas do Android/CellBroadcast e fallbacks para Configuracoes.

## Como compilar

```powershell
.\gradlew.bat assembleDebug
```

O APK debug fica em:

```text
app\build\outputs\apk\debug\app-debug.apk
```

## Como usar

1. Instale o APK no celular.
2. Abra o app uma vez.
3. Permita notificacoes quando o Android pedir.
4. Use o botao "Enviar lembrete agora" para testar a notificacao sem reiniciar.

Depois de um reboot, o Android envia `LOCKED_BOOT_COMPLETED` e/ou `BOOT_COMPLETED`; o app usa esses eventos para mostrar o lembrete.
