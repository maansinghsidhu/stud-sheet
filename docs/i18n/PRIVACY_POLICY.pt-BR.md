# Política de Privacidade — StudSheet (`com.northfield.studsheet`)

**Data de Vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Endereço:** 89 Queens Head Road, Birmingham, Reino Unido  
**URL da Política Online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stud-sheet

## 1. Operação Offline Local-First
O StudSheet funciona 100% offline por padrão. Todos os orçamentos de drywall, aberturas, cálculos de estrutura, tabelas de preços unitários e históricos de obras são armazenados localmente no seu dispositivo no Room SQLite e Android DataStore. Não exigimos registro de conta e o StudSheet não contém SDKs de publicidade ou rastreadores analíticos de terceiros.

## 2. Login Opcional com o Google e Sincronização em Nuvem (Pro)
Se você optar por fazer login via Google Credential Manager para sincronizar projetos entre dispositivos, o StudSheet se autentica usando a Firebase Identity Platform (inquilino `stud-sheet-wo23f`) e armazena apenas os registros de orçamentos sincronizados sob o seu caminho privado `users/{uid}` no Cloud Firestore (`stud-sheet`). Você pode sair a qualquer momento, mantendo seus dados locais intactos.

## 3. Extração Opcional de Plantas e Fotos de Paredes com IA (Pro)
Quando você seleciona uma planta ou foto de parede estruturada através do seletor de fotos do Android sem permissões (`PickVisualMedia`), o StudSheet envia apenas essa imagem selecionada para o Firebase AI Logic (`gemini-2.5-flash`) para extrair as dimensões dos cômodos e aberturas. O StudSheet não solicita permissões amplas de `READ_MEDIA_IMAGES` ou `CÂMARA`.

## 4. Faturamento do Google Play
Assinaturas no aplicativo e compras vitalícias são processadas exclusivamente pelo Google Play Billing. A Northfield Software LTD nunca recebe ou armazena os dados do seu cartão de pagamento.

## 5. Contato e Exclusão de Dados
Para solicitar a exclusão de dados sincronizados na nuvem ou tirar dúvidas sobre privacidade, entre em contato com `maanindersinghsidhu@gmail.com`.
