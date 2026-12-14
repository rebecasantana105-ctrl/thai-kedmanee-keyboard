# Thai Kedmanee + Romanização (protótipo Android)

Teclado IME nativo para Android com disposição Kedmanee, camada Shift, alternância TH/EN e visual lilás.

## Melhorias nesta versão

- Barra **Letras**: ao tocar em uma tecla tailandesa, a barra mostra o nome tradicional da consoante, romanização simplificada e classe tonal (alta, média ou baixa). Para vogais, mostra uma indicação de pronúncia e duração quando aplicável.
- Barra **Frases**: quatro sugestões iniciais. Toque em uma frase para inseri-la no campo de texto: สวัสดี, ขอบคุณ, ขอโทษ e ไม่เป็นไร.
- As teclas continuam inserindo os caracteres normalmente; Shift e TH/EN continuam disponíveis.

## Gerar o APK pelo GitHub Actions

1. Envie o conteúdo desta pasta para a raiz do repositório, incluindo `.github`.
2. Abra **Actions** e execute **Build Thai Kedmanee APK** (ou faça um commit para iniciar o fluxo).
3. Quando a execução terminar, baixe o artefato `thai-kedmanee-debug-apk`.
4. Extraia o ZIP e instale `app-debug.apk` no Android.

## Ativar no Android

1. Abra o app e toque em **Ativar teclado**.
2. Nas configurações do Android, habilite **Thai Kedmanee + Romanização**.
3. Volte ao app, toque em **Selecionar teclado** e escolha-o.
4. Em um campo de texto, use o seletor de teclado do Android para alternar para ele.

## Observações importantes

- As romanizações exibidas são aproximações didáticas, não uma transcrição fonética completa.
- As classes indicadas são as classes consonantais tradicionais. A classe, sozinha, não determina o tom de uma sílaba: também entram a marca de tom, o tipo de sílaba e a duração/qualidade da vogal.
- As indicações de vogais são rótulos de estudo para os caracteres individuais; a pronúncia final depende da combinação escrita e da sílaba.
- As quatro frases são sugestões iniciais, não um curso de pronúncia. Vale conferir a pronúncia com a professora/material da disciplina.
- O protótipo não envia o texto digitado para a internet. Teste em aparelho real antes do uso diário.
