# RIO RISE ESP — PURPLE EDITION

Aplicativo Android independente de demonstração visual. Esta versão inicial apresenta alvos fictícios desenhados localmente para validar a interface e os controles.

## Escopo desta versão
- Interface roxo-neon independente.
- Prévia local com caixas, nomes, linhas e distâncias simuladas.
- Controles para ligar/desligar cada elemento.
- Compilação de APK Debug pelo GitHub Actions.

## Limites técnicos
O app não se conecta ao Rio Rise, não lê ou altera memória de outro aplicativo, não injeta código e não interage com mecanismos anti-cheat. Os alvos exibidos são dados fictícios para teste de UI.

## Compilar
O workflow **Android APK** executa em cada push na branch `main` e também pode ser iniciado manualmente em **Actions → Android APK → Run workflow**.

O APK fica disponível em **Actions → execução concluída → Artifacts → rio-rise-esp-purple-debug**.

## Requisitos locais
- JDK 17
- Gradle 8.9
- Android SDK Platform 35
