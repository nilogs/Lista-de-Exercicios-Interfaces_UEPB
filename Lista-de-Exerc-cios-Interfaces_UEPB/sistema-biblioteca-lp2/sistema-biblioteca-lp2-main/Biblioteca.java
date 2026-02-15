package src;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Biblioteca {

    private List<ItemDoAcervo> acervo;
    private List<Usuario> listaDeUsuarios;
    private List<Emprestimo> registrosDeEmprestimos;

    public Biblioteca() {
        this.acervo = new ArrayList<>();
        this.listaDeUsuarios = new ArrayList<>();
        this.registrosDeEmprestimos = new ArrayList<>();
    }

    public void realizarEmprestimo(String idUsuario, String titulo) {
        Usuario usuarioDoEmprestimo = pesquisarUsuarioPorId(idUsuario);
        if(usuarioDoEmprestimo == null) {
            System.out.println("Erro: usuário não cadastrado.");
            return;
        }
        ItemDoAcervo itemDoEmprestimo = pesquisarItemPorTitulo(titulo);
        if(itemDoEmprestimo == null) {
            System.out.println("Erro: item não cadastrado.");
            return;
        }

        if (itemDoEmprestimo instanceof Reservavel) {
            boolean estaReservado = false;
            if (itemDoEmprestimo instanceof Livro) {
                estaReservado = ((Livro) itemDoEmprestimo).isReservado();
            } else if (itemDoEmprestimo instanceof DVD) {
                estaReservado = ((DVD) itemDoEmprestimo).isReservado();
            }

            if (estaReservado) {
                System.out.println("Erro: o item está reservado.");
                return;
            }
        }

        if(itemDoEmprestimo.getStatus() == StatusLivro.EMPRESTADO) {
            System.out.println("Erro: item já emprestado.");
            return;
        }

        itemDoEmprestimo.setStatus(StatusLivro.EMPRESTADO);
        LocalDate dataEmprestimo = LocalDate.now();
        LocalDate dataDevolucaoPrevista = dataEmprestimo.plusDays(itemDoEmprestimo.getPrazo());
        Emprestimo emprestimo = new Emprestimo(itemDoEmprestimo, usuarioDoEmprestimo, dataEmprestimo, dataDevolucaoPrevista);
        registrosDeEmprestimos.add(emprestimo);
        System.out.println("Emprestimo realizado com sucesso!");
    }

    public Emprestimo buscarEmprestimoAtivoPorItem(ItemDoAcervo item) {
        for (Emprestimo emprestimo : registrosDeEmprestimos) {
            if(emprestimo.getItem().getTitulo().equalsIgnoreCase(item.getTitulo())) {
                if(emprestimo.getDataDevolucaoReal() == null) {
                    return emprestimo;
                }
            }
        }
        return null;
    }

    public void realizarDevolucao(String titulo) {
        ItemDoAcervo item = pesquisarItemPorTitulo(titulo);
        if(item == null) {
            System.out.println("Erro: esse item não está cadastrado.");
            return;
        }
        Emprestimo emprestimo = buscarEmprestimoAtivoPorItem(item);
        if(emprestimo == null) {
            System.out.println("Erro: esse emprestimo não existe.");
            return;
        }
        LocalDate hoje = LocalDate.now();
        long dias = ChronoUnit.DAYS.between(emprestimo.getDataDevolucaoPrevista(), hoje);

        if(dias > 0) {
            double multa = dias * item.getValorMultaPorDia();
            System.out.println("Item devolvido. Você precisa pagar uma multa de R$" + multa);
        } else {
            System.out.println("Item devolvido.");
        }
        emprestimo.getItem().setStatus(StatusLivro.DISPONIVEL);
        emprestimo.setDataDevolucaoReal(hoje);
    }

    public ItemDoAcervo pesquisarItemPorTitulo(String titulo) {
        for(ItemDoAcervo item : this.acervo) {
            if(item.getTitulo().equalsIgnoreCase(titulo)) {
                return item;
            }
        }
        return null;
    }

    public Usuario pesquisarUsuarioPorId(String id) {
        for(Usuario usuario : this.listaDeUsuarios) {
            if(usuario.getId().equals(id)) {
                return usuario;
            }
        }
        return null;
    }

//    public List<Livro> pesquisarLivroPorTermo(String termo) {
//
//    }

    public void listarAcervo() {
        System.out.println("Items no Acervo");
        for (var item : acervo) {
            System.out.println(item);
        }
    }

    public void cadastrarItem(ItemDoAcervo item) {
        if (item instanceof Validavel) {
            if (!((Validavel) item).validar()) {
                System.out.println("Erro: Item inválido (Título vazio ou ISBN fora do padrão).");
                return;
            }
        }
        this.acervo.add(item);
        System.out.println("O item " + item.getTitulo() + " foi cadastrado.");
    }

    public void cadastrarUsuario(Usuario usuario) {
        if (!usuario.validar()) {
            System.out.println("Erro: Usuário inválido (Nome deve ter mais de 3 caracteres).");
            return;
        }
        this.listaDeUsuarios.add(usuario);
        System.out.println("O usuário " + usuario.getNome() + " foi cadastrado.");
    }

    public static void main(String[] args) {
        Livro livroJavaComoProgramar = new Livro("Java Como Programar", "Deitel", 2014, "9780133805918");
        Livro livroMemoria = new Livro("Memórias Póstumas de Brás Cubas", "Machado de Assis", 1881, "9788572325424");
        Usuario meuUsuario = new Aluno("Teste", "123");
        Biblioteca minhaBiblioteca = new Biblioteca();

        Revista revistaVeja = new Revista("Veja - Abril", 2015, 1);
        minhaBiblioteca.cadastrarItem(revistaVeja);
        minhaBiblioteca.cadastrarItem(livroJavaComoProgramar);
        minhaBiblioteca.cadastrarItem(livroMemoria);
        minhaBiblioteca.cadastrarUsuario(meuUsuario);
        minhaBiblioteca.listarAcervo();
        minhaBiblioteca.realizarEmprestimo("123", "Veja - Abril");
        minhaBiblioteca.listarAcervo();

        minhaBiblioteca.realizarDevolucao("Veja - Abril");
        minhaBiblioteca.listarAcervo();
        System.out.println();

        System.out.println(livroMemoria.getPrazo());
        System.out.println(revistaVeja.getPrazo());


        Livro livroJava = new Livro("Java Como Programar", "Deitel", 2014, "9780133805918");
        Aluno alunoTeste = new Aluno("Teste", "20261001");

        minhaBiblioteca.cadastrarItem(livroJava);
        minhaBiblioteca.cadastrarUsuario(alunoTeste);

        System.out.println("Gerando etiquetas...\n");

        minhaBiblioteca.imprimirDocumento(livroJava);
        minhaBiblioteca.imprimirDocumento(alunoTeste);
    }

    public void imprimirDocumento(Imprimivel objeto) {
        System.out.println("********** DOCUMENTO DA BIBLIOTECA **********");
        System.out.println(objeto.formatarParaEtiqueta());
        System.out.println("*********************************************\n");
    }


}
