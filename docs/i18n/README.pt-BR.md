# EquityTaper

**EquityTaper** é uma ferramenta de nível profissional para amortização de hipotecas, abates quinzenais e análise de ponto de equilíbrio de refinanciamento, desenvolvida pela **Northfield Software LTD**.

## Visão Geral

O EquityTaper foi concebido para proprietários de imóveis que desejam cortar anos de seu cronograma de amortização hipotecária, modelar recortes de principal global (lump-sum), rastrear a remoção de PMI e calcular pontos exatos de ponto de equilíbrio de refinanciamento — tudo localmente com privacidade completa e sem necessidade de credenciais bancárias.

## Principais Recursos

- **Motor de Amortização ao Centavo Exato**: Modelagem precisa de cronograma de amortização BigDecimal para hipotecas de taxa fixa e ajustável.
- **Simulador Quinzenal e Global**: Modele reduções quinzenais e aportes extraordinários de principal com amortizações de pagamento opcionais para ver telemetria imediata de meses reduzidos e juros economizados.
- **Remoção Automática de PMI**: Rastreamento automático e notificação de limites de 78% e 80% LTV para remoção do Seguro Hipotecário Privado.
- **Analisador NPV de Ponto de Equilíbrio de Refinanciamento**: Calcule horizontes reais de ponto de equilíbrio de valor presente líquido considerando custos de fechamento, pontos de desconto e novas APRs.
- **Analisador de Documentos Gemini 2.5 Flash**: Análise com inteligência artificial de estimativas de empréstimo (Loan Estimates) e divulgações de fechamento diretamente em entradas de amortização estruturadas.
- **Widgets e Atalhos Glance**: Widgets de tela inicial e atalhos de aplicativos para acesso instantâneo a calculadoras de amortização.
- **Privacidade em Primeiro Lugar**: Execução 100% offline com zero login obrigatório e sincronização segura opcional entre múltiplos dispositivos via Firebase.
- **Sem Anúncios**: Experiência de ferramentas prosumer limpa e livre de distrações.

## Tabela de Recursos

| Recurso | Nível Gratuito | Nível Pro |
| :--- | :---: | :---: |
| Amortização ao Centavo Exato e Calculadora Quinzenal | ✅ | ✅ |
| Gráfico de Curva Dupla Principal vs. Juros | ✅ | ✅ |
| Recorte Global de Empréstimo Único e Estimador de PMI | ✅ | ✅ |
| Exportação CSV de Amortização Mensal de 30 Anos | ✅ | ✅ |
| Analisador Gemini 2.5 Flash Loan Estimate & Closing Disclosure | ❌ | ✅ |
| Sincronización Segura em Nuvem Multidispositivo (Firebase Auth + Firestore) | ❌ | ✅ |
| Matriz de Refinanciamento Multicredor e Ponto de Equilíbrio de Pontos | ❌ | ✅ |
| Exportação de Cronograma PDF com Marca de Cliente/Corretor | ❌ | ✅ |

## Política de Privacidade

Para detalhes sobre coleta de dados e privacidade, consulte a [Política de Privacidade](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#equity-taper).

## Instruções de Construção

Para compilar o APK de depuração localmente:

`ash
./gradlew assembleDebug
`

## Licença

Copyright © 2026 Northfield Software LTD. Licenciado sob a Licença Apache-2.0.
