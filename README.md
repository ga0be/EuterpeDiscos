# EuterpeDiscos
SISTEMA DE LOJA DE DISCOS:

EUTERPEDISCS!

Entidades básicas: 1.Disco
                                  2. Funcionário 
                                  3. Cliente
                                  4.Compra

DISCOS

1. Cadastro de Disco: O sistema deve permitir que um funcionário cadastre um disco, incluindo título, artista, ano de lançamento, gênero musical, faixas, gravadora, formato (ex: Vinil, CD, K7, Digital), preço de custo, preço de venda e quantidade em estoque.

2. Edição de Disco: O sistema deve permitir que o funcionário edite os dados de um disco já cadastrado.

3. Exclusão de Disco: O sistema deve permitir que o funcionário remova um disco do catálogo (exclusão lógica para manter histórico).

4. Consulta de Disco: O sistema deve permitir que o funcionário consulte um disco por título, artista ou gênero musical.

5. Controle de Estoque: O sistema deve permitir que o funcionário ajuste manualmente a quantidade em estoque (entrada por compra, saída por venda, baixa por danificação ou perda).

CLIENTES

6. Cadastro de Cliente: O sistema deve permitir que o funcionário cadastre um cliente, incluindo nome, CPF, endereço, telefone, e-mail e data de nascimento.

7. Edição de Cliente: O sistema deve permitir que o funcionário edite os dados de um cliente já cadastrado.

8. Exclusão de Cliente: O sistema deve permitir que o funcionário remova um cliente do cadastro.

9. Consulta de Cliente: O sistema deve permitir que o funcionário consulte um cliente pelo nome ou CPF.

VENDA

10. Registro de Venda: O sistema deve permitir que o funcionário registre uma venda, associando um ou mais discos a um cliente, com cálculo automático do valor total, formas de pagamento (dinheiro, cartão, pix) e emissão de comprovante.

11. Cancelamento de Venda: O sistema deve permitir que o funcionário cancele uma venda, revertendo o impacto no estoque e registrando o cancelamento no histórico.

12. Controle de Caixa: O sistema deve permitir que o funcionário abra e feche o caixa diário, registrando o saldo inicial, o total de vendas, os meios de pagamento utilizados e eventuais retiradas ou suprimentos.

13. Histórico de Compras por Cliente: O sistema deve permitir que o funcionário consulte o histórico completo de compras de um cliente.

14. Consulta de Vendas por Período: O sistema deve permitir que o funcionário consulte todas as vendas realizadas em um período específico.

15. Relatório de Estoque Atual: Relatório com todos os discos em estoque, quantidade disponível, valor de custo total e valor de venda total.

16. Relatório de Produtos com Baixo Estoque: Relatório com discos cuja quantidade em estoque esteja abaixo de um limite mínimo configurável.

17. Relatório de Vendas por Período em PDF: Geração de PDF com todas as vendas realizadas em um período, incluindo valor total, itens vendidos e formas de pagamento.

18. Relatório de Discos Mais Vendidos: Relatório com os discos mais vendidos em um período, ordenados por quantidade ou valor total.

19. Relatório de Faturamento Diário/Mensal: Relatório consolidado com o faturamento bruto, lucro estimado e ticket médio por dia ou mês.

20. Relatório de Clientes com Maior Volume de Compras: Relatório com os clientes que mais compraram em valor ou frequência.

21. Relatório de Margem de Lucro por Produto: Relatório que calcula e exibe a margem de lucro de cada disco (preço de venda - preço de custo), destacando os mais e menos lucrativos.

22. Gráfico de Vendas por Período: O sistema deve exibir um gráfico (ex: linha ou barras) com o faturamento diário, semanal ou mensal para análise de desempenho.

23. Gráfico de Produtos Mais Vendidos: O sistema deve exibir um gráfico (ex: pizza ou barras) com os discos mais vendidos em quantidade.

24. Gráfico de Vendas por Formato: O sistema deve exibir um gráfico com a participação percentual de vendas por formato (Vinil, CD, K7).

25. Gráfico de Vendas por Gênero: O sistema deve exibir um gráfico com a distribuição de vendas por gênero musical.

26. Dashboard Gerencial: O sistema deve apresentar uma tela inicial com indicadores resumidos (faturamento do dia, produtos com baixo estoque, total de vendas no mês, ticket médio) e gráficos dinâmicos.

FUNCIONÁRIO

27. Consulta de Funcionário: O funcionário pode visualizar dados de outros funcionários.

28. Cadastro de Funcionário: O administrador pode cadastrar novos funcionários (nome, cargo, login, senha).

29. Autenticação de Funcionário: Login via login e senha.

30. Controle de Acesso: Diferentes níveis de permissão (ex: Administrador, Gerente, Atendente). Administrador e Gerente têm acesso aos relatórios financeiros e gráficos; Atendente acessa apenas vendas e consultas.

GERAIS

31. Política de Preços Diferenciados: O sistema deve permitir configurar preços promocionais por período ou condições especiais (ex: desconto para clientes frequentes, promoção de artista do mês).

32. Controle de Fornecedores: O sistema deve permitir cadastrar fornecedores de discos, com dados de contato e histórico de compras da loja.

33. Registro de Compra de Estoque: O sistema deve permitir registrar a entrada de novos discos no estoque oriundos de compras de fornecedores, associando nota fiscal, valores de custo e atualizando automaticamente a quantidade.

34. Baixa de Estoque por Danificação ou Perda: O sistema deve permitir registrar a baixa de discos por motivos como danificação, perda ou roubo, mantendo o histórico para auditoria.

37. Busca Avançada com Filtros: O sistema deve permitir busca de discos com filtros combinados (ex: artista, gênero, formato, faixa de preço).

38. Integração com API de Discos: Integração com API externa (ex: Discogs ou Spotify) para obter dados adicionais, como capas, faixas, críticas e prévias de áudio.

