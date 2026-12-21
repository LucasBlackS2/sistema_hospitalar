# Prontuário Único – sistema hospitalar (MVP)

Protótipo de um sistema hospitalar com **um prontuário único** que passa por todos os setores. Feito para apresentação, com dados de exemplo.

## Como abrir

Abra o arquivo `index.html` no navegador. Não precisa instalar nada.

Na primeira vez, o sistema pede para criar o **acesso master**, que fica escondido e serve para dar suporte. Depois, entre com um dos logins de exemplo (senha `1234`):

| Login | Setor |
| --- | --- |
| ana | Recepção |
| carla | Enfermagem (triagem e internação) |
| paulo, fernanda | Médicos (consultório, internação, laboratório) |
| ricardo | Farmácia e estoque |
| diretoria | Gestão |
| maria | Celular da paciente |
| joao | Celular da família |

## O que tem

- **Recepção:** busca por nome, CPF ou SUS, cadastro, pulseira com código de barras e alerta de retorno em menos de 3 dias.
- **Triagem:** pressão, glicemia, temperatura, alergias, cirurgias, remédio controlado e classificação de risco por cor.
- **Consultório:** fila por cor de risco, prontuário compartilhado e assinado, receita com bloqueio por alergia, pedido de exames e atestado.
- **Atestado:** data de entrada e de emissão gravadas pelo sistema, sem edição, com código de verificação e 2ª via com a data original.
- **Laboratório:** lançamento de resultados.
- **Farmácia e estoque:** aplicação e entrega de remédios, baixa automática no estoque, alerta de estoque mínimo e de validade.
- **Internação:** mapa de leitos e checagem de cada dose pela enfermagem, com resumo de alta.
- **Gestão:** painel com os números do dia.
- **Celular:** a paciente marca "Tomei" ou "Não tomei" e a família recebe o aviso.
- **Acesso e senhas:** login por setor, acesso master escondido com registro de tudo o que aconteceu, troca de senha e recuperação por código no telefone.

## Limites do MVP

- Os dados ficam salvos só no navegador de quem usa (localStorage). Use apenas dados de exemplo, nunca dados reais de pacientes.
- A proteção das senhas é só para demonstração.
- Próximos passos: back-end em Spring Boot com PostgreSQL e app nativo em Expo.
