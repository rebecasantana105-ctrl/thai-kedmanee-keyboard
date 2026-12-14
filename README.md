# Thai Kedmanee + Romanização (protótipo Android)

Teclado IME nativo para Android, com disposição Kedmanee em quatro fileiras QWERTY, camada Shift e legenda romanizada acima do caractere tailandês. Inclui alternância TH/EN, espaço, apagar e Enter.

## Gerar o APK sem instalar Android Studio (GitHub Actions)

1. Crie um repositório no GitHub (pode ser privado).
2. Envie **todo o conteúdo desta pasta** para a raiz do repositório, incluindo a pasta oculta `.github`.
3. Abra a aba **Actions** do repositório e habilite os workflows, se o GitHub pedir.
4. Selecione **Build Thai Kedmanee APK** e clique em **Run workflow** (ou faça um commit para iniciar a compilação automaticamente).
5. Aguarde o job ficar verde. Abra a execução concluída e, em **Artifacts**, baixe `thai-kedmanee-debug-apk`.
6. Extraia o ZIP baixado: dentro estará `app-debug.apk`.
7. Transfira o APK para o Android e instale. O Android poderá pedir autorização para instalar apps dessa origem; só habilite se estiver usando o arquivo que você mesma gerou no seu repositório.

## Ativar no Android

1. Abra o app instalado e toque em **Ativar teclado**.
2. Nas configurações do Android, habilite **Thai Kedmanee + Romanização**.
3. Volte ao app, toque em **Selecionar teclado** e escolha-o.
4. Em um campo de texto, use o seletor de teclado do Android para alternar para o novo teclado.

## Observações desta primeira versão

- Este é um protótipo de código-fonte, não um APK pronto para instalar.
- A disposição segue o Kedmanee de computador (camada normal e Shift), adaptada para tela de celular.
- A romanização é uma legenda didática simplificada e precisa ser revisada com o sistema adotado pela professora. Símbolos, vogais e sinais usam rótulos auxiliares, não uma transcrição fonética completa.
- O protótipo não coleta nem envia o texto digitado para a internet.
- Teste em aparelho real antes do uso diário; a implementação inicial ainda pode precisar de ajustes de acessibilidade, composição e compatibilidade com diferentes tamanhos de tela.
