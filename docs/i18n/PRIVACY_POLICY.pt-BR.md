# Política de Privacidade do EquityTaper

**Data de Vigência:** 27 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contato:** maanindersinghsidhu@gmail.com

## 1. Arquitetura Central de Privacidade (Offline-First)
O EquityTaper foi desenvolvido como uma **ferramenta offline-first de amortização de hipotecas, abatimento de principal e ponto de equilíbrio de refinanciamento**. Os cálculos financeiros centrais, cronogramas de amortização, abates globais, projeções de remoção de PMI, exportações CSV e relatórios PDF personalizados executam **100% localmente no seu dispositivo**.

- Nós **não** exigimos criação de conta ou credenciais bancárias para usar o EquityTaper.
- Todos os perfis de hipoteca, eventos de principal global e cenários de refinanciamento são armazenados de forma privada no seu dispositivo dentro de um banco de dados local criptografado Room e preferências do Jetpack DataStore.
- O Backup Automático do Android não criptografado exclui seu banco de dados Room de hipotecas local.

## 2. Recursos Opcionais em Nuvem e Serviços de Terceiros
As solicitações de rede ocorrem **somente** quando você invoca explicitamente um recurso online opcional:

1. **Sincronização Opcional em Nuvem Multidispositivo (Pro):** Se você optar por fazer login com o Google Credential Manager (Google Sign-In) e tocar em **Sincronizar Cloud**, o EquityTaper se autentica por meio de um locatário isolado do Firebase Identity Platform (equity-taper-56ejh) e armazena seu documento JSON de hipoteca criptografado com escopo de usuário dentro do nosso banco de dados Cloud Firestore nomeado (equity-taper). Apenas sua conta autenticada pode ler ou excluir seus registros isolados por locatário.
2. **Analisador Opcional Gemini 2.5 Flash Closing Disclosure (Pro):** Se você tocar em **Extrair Termos** ou **Escolher Foto**, o texto ou a imagem selecionada é transmitido via TLS por meio do Firebase AI Logic para o modelo Gemini 2.5 Flash da Google exclusivamente para analisar valores estruturados de principal, APR, conta escrow, PMI, originação e custos de fechamento de volta ao seu dispositivo.
3. **Google Play Billing:** Assinaturas no aplicativo (equitytaper_pro_monthly, equitytaper_pro_yearly) e o desbloqueio vitalício (equitytaper_pro_lifetime) são processados estritamente pelo Google Play Billing. A Northfield Software LTD nunca recebe ou armazena os detalhes do seu cartão de pagamento.

## 3. Zero Anúncios e Zero Rastreamento Comportamental
O EquityTaper contém **zero SDKs de publicidade de terceiros**, zero identificadores de rastreamento entre aplicativos e zero coletores de telemetria ocultos.

## 4. Exportação, Retenção e Exclusão de Dados
- **Exportação:** Você pode exportar seus cronogramas de amortização para CSV/PDF ou fazer backup de seu espaço de trabalho em JSON local a qualquer momento.
- **Exclusão:** Excluir um empréstimo localmente remove seu cronograma e cotações de refinanciamento imediatamente. Desinstalar o EquityTaper apaga todos os dados locais do Room e DataStore. Para solicitar a exclusão de registros de Sincronização em Nuvem opcionais, envie um e-mail para maanindersinghsidhu@gmail.com.

## 5. Contate-Nos
Se você tiver dúvidas sobre privacidade, entre em contato com a **Northfield Software LTD**, 89 Queens Head Road, Birmingham, UK, em maanindersinghsidhu@gmail.com.
