# Política de Privacidade — KitSheet

**Desenvolvedor:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Endereço:** 89 Queens Head Road, Birmingham, Reino Unido  
**Pacote:** `com.northfield.kitsheet`  
**Data de Vigência:** 28 de dezembro de 2026

## 1. Armazenamento Offline
O KitSheet armazena seus inventários de maletas Pelican, números de série, tarifas base e ordens de serviço localmente no seu dispositivo usando Android Room e DataStore. Nenhuma conta ou login é necessário para usar os recursos principais.

## 2. Permissão de Câmera
`android.permission.CAMERA` é usada exclusivamente quando você abre o Scanner de Séries e Maletas para fotografar etiquetas de equipamentos ou conteúdos de maletas. As fotos nunca são enviadas a menos que você acione explicitamente a análise por Gemini AI no modo Pro.

## 3. Sincronização Cloud e Gemini AI (Pro)
Se você optar por entrar com o Google nas configurações Pro, seus dados são autenticados via Firebase Identity Platform (`kit-sheet-mjbgx`) e sincronizados exclusivamente com o seu registro de usuário privado no Cloud Firestore (`kit-sheet`). Ao usar o extrator de briefs ou auditoria de fotos por Gemini AI, os textos ou imagens enviados são processados através do Firebase AI Logic (`gemini-2.5-flash`) estritamente para retornar os dados estruturados.

## 4. Compras e Publicidade
Assinaturas e desbloqueios vitalícios no aplicativo são processados com segurança através do Google Play Billing. O KitSheet contém **zero SDKs de anúncios de terceiros** e **zero rastreamento comportamental**.

## 5. Contato e Exclusão de Dados
Para solicitar a exclusão de registros sincronizados na nuvem ou tirar dúvidas sobre privacidade, envie um e-mail para `maanindersinghsidhu@gmail.com`.
