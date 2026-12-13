# Meu Controle Financeiro

Aplicativo Android independente para registrar receitas, despesas e acompanhar o saldo automaticamente.

## Recursos
- Cadastro e login local por e-mail e senha.
- Receitas: salário, férias, 13º, adicional de feriado e outras receitas.
- Despesas: casa, gasolina, despesas pessoais e passagens de ida e volta.
- Cálculo automático de receitas, despesas e saldo.
- Valores guardados no próprio aparelho.

## Build do APK
O workflow em `.github/workflows/build-apk.yml` compila o APK de depuração pelo GitHub Actions. Execute manualmente em **Actions → Build Meu Controle Financeiro APK → Run workflow** ou faça push de alterações na pasta do projeto.

O APK ficará disponível como artefato da execução do workflow.

## Observações
Os valores iniciais são apenas estimativas editáveis e devem ser conferidos pelo usuário. A conta e os dados são locais; não há servidor, sincronização ou recuperação de senha. Não use a versão inicial para armazenar informações financeiras sensíveis.
