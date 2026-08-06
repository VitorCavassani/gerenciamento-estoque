package trabalhoFinal;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

public class ProgramaPrincipal {

    // --- armazenamento em memória
    static ArrayList<Produto> produtos = new ArrayList<>();
    static ArrayList<Movimentacao> movimentacoes = new ArrayList<>();
    static ArrayList<Usuario> usuarios = new ArrayList<>();

    // --- utilitários
    static Scanner sc = new Scanner(System.in);
    static DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // --- nomes de arquivos
    static String ARQ_PRODUTOS = "produtos.txt";
    static String ARQ_MOVS = "movimentacoes.txt";
    static String ARQ_USUARIOS = "usuarios.txt";

    // usuário logado
    static Usuario usuarioLogado = null;

    public static void main(String[] args) {
        carregarUsuarios();
        carregarProdutos();
        carregarMovimentacoes();

        if (!login(3)) {
            System.out.println("Não foi possível autenticar. Encerrando.");
            return;
        }

        menuPrincipal();
        salvarProdutos();
        salvarMovimentacoes();
        salvarUsuarios();

        System.out.println("Aplicação finalizada. Até logo!");
    }

    // -------------------- LOGIN --------------------
    private static boolean login(int maxTentativas) {
        System.out.println("\n=== LOGIN ===");
        int t = 0;
        while (t < maxTentativas) {
            System.out.print("Login: ");
            String login = sc.nextLine().trim();
            System.out.print("Senha: ");
            String senha = sc.nextLine().trim();

            for (Usuario u : usuarios) {
                if (u.getLogin().equals(login) && u.getSenha().equals(senha)) {
                    usuarioLogado = u;
                    System.out.println("Bem-vindo, " + u.getLogin() + " (" + u.getTipo() + ")");
                    return true;
                }
            }
            t++;
            System.out.println("Credenciais inválidas. Tentativa " + t + "/" + maxTentativas);
        }
        return false;
    }

    // -------------------- MENU PRINCIPAL  --------------------
    private static void menuPrincipal() {
        while (true) {
            System.out.println("\n=== SISTEMA DE ESTOQUE (MENU PRINCIPAL) ===");
            System.out.println("Usuário: " + usuarioLogado.getLogin() + " | Perfil: " + usuarioLogado.getTipo());
            System.out.println("1) Produtos (lista / busca)");
            if (temPermissaoEscrita()) {
                System.out.println("2) Cadastrar produto");
                System.out.println("3) Editar produto");
                System.out.println("4) Remover produto");
            }
            if (temPermissaoMovimentacao()) {
                System.out.println("5) Registrar ENTRADA");
                System.out.println("6) Registrar SAÍDA");
            }
            System.out.println("7) Relatórios");
            System.out.println("8) Mostrar valor total do estoque");
            if (temPermissaoEscrita()) {
            	System.out.println("9) Administração de usuários");
            }
            System.out.println("0) Sair");
            System.out.print("Escolha: ");

            String opt = sc.nextLine().trim();
            switch (opt) {
                case "1":
                    subMenuProdutos();
                    break;
                case "2":
                    if (temPermissaoEscrita()) cadastrarProduto();
                    else noPermission();
                    break;
                case "3":
                    if (temPermissaoEscrita()) editarProduto();
                    else noPermission();
                    break;
                case "4":
                    if (temPermissaoEscrita()) removerProduto();
                    else noPermission();
                    break;
                case "5":
                    if (temPermissaoMovimentacao()) registrarEntrada();
                    else noPermission();
                    break;
                case "6":
                    if (temPermissaoMovimentacao()) registrarSaida();
                    else noPermission();
                    break;
                case "7":
                    subMenuRelatorios();
                    break;
                case "8":
                    mostrarValorTotal();
                    break;
                case "9":
                    if (temPermissaoEscrita()) subMenuUsuarios();
                    else noPermission();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Opção inválida.");
                    break;
            }
        }
    }

    private static void noPermission() {
        System.out.println("Ação negada: seu perfil não possui permissão para isso.");
    }

    private static boolean temPermissaoEscrita() {
        // usa getTipo() existente e normaliza para uppercase
        String t = usuarioLogado.getTipo().toUpperCase();
        return t.equals("ADMINISTRADOR");
    }

    private static boolean temPermissaoMovimentacao() {
        String t = usuarioLogado.getTipo().toUpperCase();
        return t.equals("ADMINISTRADOR") || t.equals("FUNCIONARIO");
    }

    // -------------------- SUBMENUS --------------------
    private static void subMenuProdutos() {
        while (true) {
            System.out.println("\n--- PRODUTOS ---");
            System.out.println("1) Listar todos");
            System.out.println("2) Buscar por código");
            System.out.println("3) Buscar por nome"); 
            System.out.println("4) Voltar");
            System.out.print("Escolha: ");
            String o = sc.nextLine().trim();

            switch (o) {
                case "1":
                    listarProdutos();
                    break;
                case "2":
                    buscarProduto();  // busca por código
                    break;
                case "3":
                    buscarProdutoPorNome();
                    break;
                case "4":
                    return;
                default:
                    System.out.println("Opção inválida.");
                    break;
            }
        }
    }

    private static void subMenuRelatorios() {
        while (true) {
            System.out.println("\n--- RELATÓRIOS ---");
            System.out.println("1) Relatório semanal de movimentações");
            System.out.println("2) Lista de produtos");
            System.out.println("3) Movimentações (todas)");
            System.out.println("4) Produtos com estoque abaixo do mínimo");
            System.out.println("5) Voltar");
            System.out.print("Escolha: ");
            String o = sc.nextLine().trim();
            switch (o) {
                case "1":
                    new Relatorio().gerarRelatorioSemanal(produtos, movimentacoes);
                    break;
                case "2":
                    Relatorio.listarProdutos(produtos);
                    break;
                case "3":
                    Relatorio.listarMovimentacoes(movimentacoes);
                    break;
                case "4":
                    Relatorio.produtosAbaixoDoMinimo(produtos);
                    break;
                case "5":
                    return;
                default:
                    System.out.println("Opção inválida.");
                    break;
            }
        }
    }
    
    private static void subMenuUsuarios() {
        while (true) {
            System.out.println("\n--- ADMINISTRAÇÃO DE USUÁRIOS ---");
            System.out.println("1) Listar usuários");
            System.out.println("2) Criar novo usuário");
            System.out.println("3) Editar usuário");
            System.out.println("4) Remover usuário");
            System.out.println("5) Voltar");
            System.out.print("Escolha: ");
            String o = sc.nextLine().trim();

            switch (o) {
                case "1":
                    listarUsuarios();
                    break;
                case "2":
                    criarUsuario();
                    break;
                case "3":
                    editarUsuario();
                    break;
                case "4":
                    removerUsuario();
                    break;
                case "5":
                    return;
                default:
                    System.out.println("Opção inválida.");
                    break;
            }
        }
    }

    // -------------------- PRODUTO: --------------------
    private static void cadastrarProduto() {
        System.out.println("\n=== CADASTRAR PRODUTO ===");
        String nome = lerTextoNaoVazio("Nome: ");
        int codigo;
        while (true) {
            codigo = lerInt("Código (número inteiro): ");
            if (buscarPorCodigo(codigo) == null) break;
            System.out.println("Código já existe. Escolha outro.");
        }
        int quantidade = lerInt("Quantidade inicial: ");
        int estoqueMinimo = lerInt("Estoque mínimo: ");
        double preco = lerDouble("Preço unitário (use ponto): ");
        LocalDate dataEntrada = lerDataOpcional("Data de entrada (dd/MM/yyyy) ou Enter para hoje: ");
        if (dataEntrada == null) dataEntrada = LocalDate.now();
        String fornecedor = lerTextoOpcional("Fornecedor (ou Enter para vazio): ");

        Produto p = new Produto(nome, codigo, quantidade, dataEntrada, fornecedor, preco, estoqueMinimo);
        produtos.add(p);

        verificarAlertaEstoque(p);
        System.out.println("Produto cadastrado com sucesso.");
        salvarProdutos();
    }

    private static void editarProduto() {
        System.out.println("\n=== EDITAR PRODUTO ===");
        int cod = lerInt("Código do produto: ");
        Produto p = buscarPorCodigo(cod);
        if (p == null) { System.out.println("Produto não encontrado."); return; }

        System.out.println("Deixe em branco para manter o valor atual.");
        String nome = lerTextoOpcional("Nome (" + p.getNome() + "): ");
        if (!nome.isEmpty()) p.setNome(nome);

        String qtdS = lerTextoOpcional("Quantidade (" + p.getQuantidade() + "): ");
        if (!qtdS.isEmpty()) p.setQuantidade(Integer.parseInt(qtdS));

        String estoqueMinS = lerTextoOpcional("Estoque mínimo (" + p.getEstoqueMinimo() + "): ");
        if (!estoqueMinS.isEmpty()) p.setEstoqueMinimo(Integer.parseInt(estoqueMinS));

        String precoS = lerTextoOpcional("Preço unitário (" + String.format("%.2f", p.getPrecoUnitario()) + "): ");
        if (!precoS.isEmpty()) p.setPrecoUnitario(Double.parseDouble(precoS));

        LocalDate dt = lerDataOpcional("Data entrada (" + p.getDataFormatada() + ") - dd/MM/yyyy ou Enter para manter: ");
        if (dt != null) p.setDataEntrada(dt);

        String forn = lerTextoOpcional("Fornecedor (" + p.getFornecedor() + "): ");
        if (!forn.isEmpty()) p.setFornecedor(forn);

        verificarAlertaEstoque(p);
        System.out.println("Produto atualizado.");
        salvarProdutos();
    }

    private static void removerProduto() {
        System.out.println("\n=== REMOVER PRODUTO ===");
        int cod = lerInt("Código do produto: ");
        Produto p = buscarPorCodigo(cod);
        if (p == null) { System.out.println("Produto não encontrado."); return; }

        System.out.print("Confirmar remoção de '" + p.getNome() + "'? (S/N): ");
        String c = sc.nextLine().trim().toUpperCase();
        if (c.equals("S") || c.equals("SIM")) {
            produtos.remove(p);
            System.out.println("Produto removido.");
            salvarProdutos();
        } else {
            System.out.println("Remoção cancelada.");
        }
    }

    // -------------------- MOVIMENTAÇÕES --------------------
    private static void registrarEntrada() {
        System.out.println("\n=== REGISTRAR ENTRADA ===");
        int cod = lerInt("Código do produto: ");
        Produto p = buscarPorCodigo(cod);
        if (p == null) { System.out.println("Produto não encontrado."); return; }

        int qtd = lerInt("Quantidade a entrar: ");
        if (qtd <= 0) { System.out.println("Quantidade inválida."); return; }

        p.setQuantidade(p.getQuantidade() + qtd);
        movimentacoes.add(new Movimentacao(cod, "ENTRADA", qtd, LocalDate.now()));

        verificarAlertaEstoque(p);
        System.out.println("Entrada registrada.");
        salvarProdutos();
        salvarMovimentacoes();
    }

    private static void registrarSaida() {
        System.out.println("\n=== REGISTRAR SAÍDA ===");
        int cod = lerInt("Código do produto: ");
        Produto p = buscarPorCodigo(cod);
        if (p == null) { System.out.println("Produto não encontrado."); return; }

        int qtd = lerInt("Quantidade a sair: ");
        if (qtd <= 0) { System.out.println("Quantidade inválida."); return; }
        if (qtd > p.getQuantidade()) { System.out.println("Estoque insuficiente."); return; }

        p.setQuantidade(p.getQuantidade() - qtd);
        movimentacoes.add(new Movimentacao(cod, "SAIDA", qtd, LocalDate.now()));

        verificarAlertaEstoque(p);
        System.out.println("Saída registrada.");
        salvarProdutos();
        salvarMovimentacoes();
    }

    // -------------------- BUSCAR / LISTAR --------------------
    public static void listarProdutos() {
        System.out.println("\n=== LISTA DE PRODUTOS ===");
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
            return;
        }
        for (Produto p : produtos) {
            System.out.println(p);
        }
    }

    public static void buscarProduto() {
        System.out.println("\n=== BUSCAR PRODUTO POR CÓDIGO ===");
        System.out.print("\nDigite o código: ");
        int cod = lerInt();
        Produto p = buscarPorCodigo(cod);
        if (p != null) {
            System.out.println("\nProduto encontrado:");
            System.out.println(p);
        } else {
            System.out.println("Produto não encontrado.");
        }
    }

    private static Produto buscarPorCodigo(int codigo) {
        for (Produto p : produtos) if (p.getCodigo() == codigo) return p;
        return null;
    }

    
    public static void buscarProdutoPorNome() {
        System.out.println("\n=== BUSCAR PRODUTO POR NOME ===");
        System.out.print("\nDigite o nome do produto: ");
        String nome = sc.nextLine().trim().toLowerCase();

        boolean encontrado = false;

        for (Produto p : produtos) {
            if (p.getNome().toLowerCase().contains(nome)) {
                if (!encontrado) {
                    System.out.println("\nProdutos encontrados:\n");
                }
                System.out.println(p);
                encontrado = true;
            }
        }

        if (!encontrado) {
            System.out.println("Nenhum produto encontrado.");
        }
    }
    
    // -------------------- ALERTA --------------------
    private static void verificarAlertaEstoque(Produto p) {
        if (p.getQuantidade() <= p.getEstoqueMinimo()) {
            System.out.println("⚠ ALERTA: Produto '" + p.getNome() + "' está no nível mínimo ou abaixo. (" +
                    p.getQuantidade() + " <= " + p.getEstoqueMinimo() + ")");
        }
    }

    // -------------------- RELATÓRIOS / VALORES --------------------
    private static void mostrarValorTotal() {
        double soma = 0.0;
        for (Produto p : produtos) soma += p.getValorTotal();
        System.out.printf("Valor total em estoque: R$ %.2f%n", soma);
    }

    // -------------------- USUÁRIOS --------------------
    private static void listarUsuarios() {
        System.out.println("\n=== USUÁRIOS CADASTRADOS ===");
        for (Usuario u : usuarios) {
            System.out.println("Login: " + u.getLogin() + " | Tipo: " + u.getTipo());
        }
    }
    
    private static void criarUsuario() {
        System.out.println("\n=== CRIAR NOVO USUÁRIO ===");

        String login;
        while (true) {
            login = lerTextoNaoVazio("Novo login: ");
            if (buscarUsuario(login) == null) break;
            System.out.println("Esse login já existe! Tente outro.");
        }

        String senha = lerTextoNaoVazio("Senha: ");
        String tipo;

        while (true) {
            tipo = lerTextoNaoVazio("Tipo (ADMINISTRADOR / FUNCIONARIO / VISUALIZADOR): ").toUpperCase();
            if (tipo.equals("ADMINISTRADOR") || tipo.equals("FUNCIONARIO") || tipo.equals("VISUALIZADOR"))
                break;
            System.out.println("Tipo inválido!");
        }

        usuarios.add(new Usuario(login, senha, tipo));
        salvarUsuarios();

        System.out.println("Usuário criado com sucesso.");
    }
    
    private static void editarUsuario() {
        System.out.println("\n=== EDITAR USUÁRIO ===");
        String login = lerTextoNaoVazio("Login do usuário: ");

        Usuario u = buscarUsuario(login);
        if (u == null) {
            System.out.println("Usuário não encontrado.");
            return;
        }

        System.out.println("Deixe vazio para manter.");

        String novaSenha = lerTextoOpcional("Nova senha (" + u.getSenha() + "): ");
        if (!novaSenha.isEmpty()) u.setSenha(novaSenha);

        String novoTipo = lerTextoOpcional("Novo tipo (" + u.getTipo() + "): ").toUpperCase();
        if (!novoTipo.isEmpty()) u.setTipo(novoTipo);

        salvarUsuarios();
        System.out.println("Usuário atualizado.");
    }
    
    private static void removerUsuario() {
        System.out.println("\n=== REMOVER USUÁRIO ===");
        String login = lerTextoNaoVazio("Login do usuário: ");

        Usuario u = buscarUsuario(login);
        if (u == null) {
            System.out.println("Usuário não encontrado.");
            return;
        }

        if (u == usuarioLogado) {
            System.out.println("Você não pode remover o próprio usuário logado!");
            return;
        }

        System.out.print("Confirmar remoção? (S/N): ");
        String r = sc.nextLine().trim().toUpperCase();
        if (r.equals("S") || r.equals("SIM")) {
            usuarios.remove(u);
            salvarUsuarios();
            System.out.println("Usuário removido.");
        } else {
            System.out.println("Cancelado.");
        }
    }
    
    private static Usuario buscarUsuario(String login) {
        for (Usuario u : usuarios) {
            if (u.getLogin().equalsIgnoreCase(login))
                return u;
        }
        return null;
    }
    
    // -------------------- UTILITÁRIOS - leitura/parse --------------------
    private static String lerTextoNaoVazio(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Entrada vazia. Tente novamente.");
        }
    }

    private static String lerTextoOpcional(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static int lerInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try { return Integer.parseInt(s); }
            catch (Exception e) { System.out.println("Valor inválido. Digite um inteiro."); }
        }
    }

    private static int lerInt() {
        return lerInt(">> ");
    }

    private static double lerDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try { return Double.parseDouble(s); }
            catch (Exception e) { System.out.println("Valor inválido. Digite um número (use ponto)."); }
        }
    }


    /**
     * Tenta ler data em dd/MM/yyyy ou yyyy-MM-dd. Se o usuário apenas pressionar Enter,
     * retorna null (usa hoje).
     */
    private static LocalDate lerDataOpcional(String prompt) {
        System.out.print(prompt);
        String s = sc.nextLine().trim();
        if (s.isEmpty()) return null;

        // tenta dd/MM/yyyy
        try {
            return LocalDate.parse(s, FMT);
        } catch (Exception ignored) {}

        // tenta ISO yyyy-MM-dd
        try {
            return LocalDate.parse(s);
        } catch (Exception ex) {
            System.out.println("Formato de data inválido. Use dd/MM/yyyy ou yyyy-MM-dd.");
            return lerDataOpcional(prompt);
        }
    }

    // -------------------- SALVAR / CARREGAR ARQUIVOS --------------------
    public static void salvarProdutos() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARQ_PRODUTOS))) {
            for (Produto p : produtos) {
                // grava em formato: nome;codigo;quantidade;dd/MM/yyyy;fornecedor;preco;estoqueMin
                String data = (p.getDataEntrada() != null) ? p.getDataEntrada().format(FMT) : "";
                bw.write(p.getNome() + ";" + p.getCodigo() + ";" + p.getQuantidade() + ";" +
                        data + ";" + p.getFornecedor() + ";" + p.getPrecoUnitario() + ";" + p.getEstoqueMinimo());
                bw.newLine();
            }
        } catch (Exception e) {
            System.out.println("Erro ao salvar produtos: " + e.getMessage());
        }
    }

    public static void carregarProdutos() {
        File f = new File(ARQ_PRODUTOS);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] d = linha.split(";", -1);
                if (d.length < 7) continue; // linha inválida
                String nome = d[0];
                int codigo = parseIntSafe(d[1], 0);
                int quantidade = parseIntSafe(d[2], 0);
                LocalDate data = parseDataFlexible(d[3]);
                String fornecedor = d[4];
                double preco = parseDoubleSafe(d[5], 0.0);
                int estoqueMin = parseIntSafe(d[6], 0);

                Produto p = new Produto(nome, codigo, quantidade, data, fornecedor, preco, estoqueMin);
                produtos.add(p);
            }
        } catch (Exception e) {
            System.out.println("Erro ao carregar produtos: " + e.getMessage());
        }
    }

    public static void salvarMovimentacoes() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARQ_MOVS))) {
            for (Movimentacao m : movimentacoes) {
                String data = (m.getData() != null) ? m.getData().format(FMT) : "";
                bw.write(m.getCodigoProduto() + ";" + m.getTipo() + ";" + m.getQuantidade() + ";" + data);
                bw.newLine();
            }
        } catch (Exception e) {
            System.out.println("Erro ao salvar movimentações: " + e.getMessage());
        }
    }

    public static void carregarMovimentacoes() {
        File f = new File(ARQ_MOVS);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] d = linha.split(";", -1);
                if (d.length < 4) continue;
                int cod = parseIntSafe(d[0], 0);
                String tipo = d[1];
                int qtd = parseIntSafe(d[2], 0);
                LocalDate data = parseDataFlexible(d[3]);
                movimentacoes.add(new Movimentacao(cod, tipo, qtd, data));
            }
        } catch (Exception e) {
            System.out.println("Erro ao carregar movimentações: " + e.getMessage());
        }
    }

    public static void salvarUsuarios() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARQ_USUARIOS))) {
            for (Usuario u : usuarios) {
                bw.write(u.getLogin() + ";" + u.getSenha() + ";" + u.getTipo());
                bw.newLine();
            }
        } catch (Exception e) {
            System.out.println("Erro ao salvar usuários: " + e.getMessage());
        }
    }

    public static void carregarUsuarios() {
        File f = new File(ARQ_USUARIOS);
        if (!f.exists()) {
            // cria usuários padrão
            usuarios.add(new Usuario("admin", "admin", "ADMINISTRADOR"));
            usuarios.add(new Usuario("funcionario", "funcionario", "FUNCIONARIO"));
            usuarios.add(new Usuario("visualizador", "visualizador", "VISUALIZADOR"));
            salvarUsuarios();
            System.out.println("Usuários padrão criados: admin/admin, funcionario/funcionario, visualizador/visualizador");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] d = linha.split(";", -1);
                if (d.length < 3) continue;
                usuarios.add(new Usuario(d[0], d[1], d[2]));
            }
        } catch (Exception e) {
            System.out.println("Erro ao carregar usuários: " + e.getMessage());
        }
    }

    // -------------------- parse ----------------------------
    private static int parseIntSafe(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }

    private static double parseDoubleSafe(String s, double def) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return def; }
    }

    /**
     * Aceita dd/MM/yyyy ou yyyy-MM-dd. Retorna null se inválida/vazia.
     */
    private static LocalDate parseDataFlexible(String s) {
        if (s == null || s.isEmpty()) return null;
        try { return LocalDate.parse(s, FMT); }
        catch (Exception e1) {
            try { return LocalDate.parse(s); } catch (Exception e2) { return null; }
        }
    }
}
