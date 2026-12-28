# KitSheet — Console de Maletas, Diárias OT e Call Sheets

**KitSheet** (`com.northfield.kitsheet`) é um console de campo nativo para Android desenvolvido para diretores de fotografia, 1st ACs, gaffers, técnicos de som e operadores de equipamentos audiovisuais. Rastreie maletas Pelican e bandejas de espuma aninhadas com números de série e valores de substituição, verifique a carga versus o fechamento com alertas de itens faltantes, calcule horas extras e taxas de kit em tempo real, e gere ordens de serviço limpas sem conexão.

## Principais Recursos
- **Árvore de Maletas e Bandejas Aninhadas**: Organize estojos rígidos com pesos (`lbs`), valores de substituição (`$`), status próprio ou sublocado, e controles rápidos de Carga / Fechamento.
- **Canvas Interativo de Carga e Linha do Tempo OT**: Medidor de verificação de maletas com alerta de fechamento acoplado a um controle tátil de horas extras de 10h/12h em incrementos de `0.25h` (`1.5x` horas 9–10, `2.0x` horas 11+).
- **Scanner CameraX e Tile de Configuração Rápida**: Lanterna de estúdio para ambientes escuros + captura de séries e um Atalho rápido para o modo Wrap-Check.
- **Gerador de Call Sheets e Exportações**: Exportação de manifestos em CSV e texto (Grátis), além de extração de briefs com Gemini 2.5 Flash, PDFs profissionais de Carnet de Seguro e Call Sheets, e Sincronización Cloud opcional com Google (Pro).
- **Funcionamiento 100% Offline e Sem Anúncios**: Listas de verificação, cálculos de diárias e criação de ordens operam sem internet nem cadastro obrigatório.

## Compilação a partir do Código Fonte
```bash
./gradlew assembleDebug
```
