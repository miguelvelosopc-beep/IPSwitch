# IP Switch — Android

Cliente Android de túnel WireGuard. Preparado inicialmente para Android 8+ (minSdk 26), incluindo Android 12.

## Funcionalidades desta versão
- Interface em português.
- Importação local de perfil WireGuard `.conf`.
- Solicitação da autorização VPN oficial do Android.
- Conectar e desconectar pelo backend WireGuard.
- O perfil pode rotear IPv4 e IPv6; para túnel completo, o servidor precisa anunciar as rotas apropriadas (por exemplo, `AllowedIPs = 0.0.0.0/0, ::/0`).

## Requisitos
O aplicativo é apenas o cliente. Para alterar o IP público, é necessário ter acesso a um servidor VPN WireGuard e importar o perfil fornecido por esse servidor. Este projeto não fornece servidores, contas, chaves ou credenciais.

## Compilar
Abra o projeto no Android Studio com JDK 17, sincronize o Gradle e execute `app:assembleDebug`.

O workflow em `.github/workflows/android-build.yml` instala JDK 17, Android SDK Platform 35, Build Tools 35.0.0 e Gradle 8.9; em push/PR ou execução manual, tenta compilar e publica o APK de debug como artefato por 14 dias.

## Privacidade e segurança
- Não envie perfis `.conf` para este repositório. Eles normalmente contêm chaves privadas.
- O operador do servidor VPN pode observar metadados de conexão.
- VPN não significa anonimato total.
- O status do app não substitui testes de conectividade, DNS e IPv6.

## Estado do projeto
Protótipo inicial. O build automatizado e os testes em aparelho ainda precisam ser executados. Não distribua como versão estável antes de validar conexão, reconexão, DNS, IPv6 e execução em segundo plano.

Referências: https://www.wireguard.com/embedding/ e https://central.sonatype.com/artifact/com.wireguard.android/tunnel/1.0.20260102
