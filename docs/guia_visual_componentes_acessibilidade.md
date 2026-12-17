# EntregaJá — Guia visual e de componentes (Etapa 2)

## Identidade visual
- **Azul-marinho `#163A5F`**: confiança, estrutura e ações primárias.
- **Verde-petróleo `#0B6F69`**: marca e elementos positivos.
- **Âmbar `#A65300`**: avisos e atenção (não usar sozinho para comunicar estado).
- **Fundo `#F3F6F9` e superfícies brancas `#FFFFFF`**: separar áreas sem excesso de linhas.
- **Texto principal `#172B3A`; texto secundário `#506273`**.

## Tipografia e medidas
- Fonte sugerida: Inter; fallback Arial / sans-serif.
- Texto de corpo: 16 px; rótulos e tabelas: 14 px; texto auxiliar nunca abaixo de 12 px.
- Altura de campos: 44 px; botões: 42 px; área clicável recomendada: 44 × 44 px.
- Grade de 8 px; raio de 8–12 px.

## Componentes
- Botão primário: azul-marinho, texto branco, verbo + objeto (ex.: “Salvar cliente”).
- Botão secundário: fundo branco, contorno azul/cinza.
- Campo: rótulo persistente acima, exemplo/placeholder auxiliar, indicação textual de obrigatoriedade.
- Status: etiqueta com cor + texto; nunca apenas cor.
- Tabela: cabeçalho fixo, filtros no topo, ordenação compreensível e paginação com estado.
- Feedback: confirmação após salvar; erro junto ao campo, com instrução de correção.

## Regras de acessibilidade
1. Todas as ações disponíveis por teclado; ordem de Tab acompanha a leitura visual.
2. Foco claramente visível, não dependente somente de cor (contorno de 2 px).
3. Rótulos permanentes associados aos campos; não usar placeholder como único rótulo.
4. Contraste forte entre texto, fundo, controles e estados; status também descrito por texto/ícone.
5. Mensagens de validação simples, específicas e anunciáveis por tecnologia assistiva.
6. Não depender de hover; fornecer rótulo visível para ícones e atalhos.
7. Permitir ampliação de fonte e manter janela redimensionável; evitar informação somente visual.
8. Aplicar AccessibleName / AccessibleDescription nos componentes Swing e testar com leitor de tela do sistema.

## Navegação desktop
- Barra lateral persistente: Visão geral, Pedidos, Clientes, Produtos, Entregadores, Relatórios e Configurações.
- Topo da tela: título, descrição contextual e identidade do usuário/perfil.
- Caminho/breadcrumbs nas telas de formulário e detalhe.
- Uma ação primária por tela; ações secundárias em menor destaque.

## Importação no Figma
Os arquivos `*.svg` em `wireframes/svg` e `ui/svg` são vetoriais e podem ser importados diretamente para um arquivo Figma (arrastar o SVG para a página ou usar File → Place image). Cada tela é uma prancheta 1440 × 900 px; os elementos gráficos permanecem editáveis como vetores após a importação, embora textos e grupos possam precisar ser desagrupados.
