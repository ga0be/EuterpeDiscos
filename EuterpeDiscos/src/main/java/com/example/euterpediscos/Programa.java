package com.example.euterpediscos;

import com.example.euterpediscos.Exceptions.AcessoNegadoException;
import com.example.euterpediscos.Negocio.Beans.Disco;
import com.example.euterpediscos.Negocio.Beans.Enums.Formato;
import com.example.euterpediscos.Negocio.Beans.Enums.Generos;
import com.example.euterpediscos.Negocio.Beans.Enums.Pagamento;
import com.example.euterpediscos.Negocio.Beans.Pedido;
import com.example.euterpediscos.Negocio.Fachada;

import java.time.LocalDate;
import java.util.Scanner;

public class Programa {
    public static void main(String[] args) {

        Fachada fachada = Fachada.getInstance();
        Scanner scanner = new Scanner(System.in);

        System.out.println("------------ BEM VINDO a EuterpeDiscos! ---------\n");

        try {


            if (fachada.login("000.000.000-00", "admin123")) {
                System.out.println("   Login bem-sucedido!");


                System.out.println("\nCadastrando funcionário");
                fachada.cadastrarFuncionario(
                        "João Funcionario", "func123", "111.111.111-11",
                        "joao@loja.com", "Rua Da Amizade", "adm", LocalDate.now()
                );

                // 3. Cadastrar discos
                System.out.println("\n------Cadastrando discos no catálogo------------");
                fachada.cadastrarDisco("Linguas de Fogo", "Sidney Miller", Generos.MPB, "1974",
                        Formato.VINIL, 10, 120.0, 30.0);
                fachada.cadastrarDisco("Album Branco", "João Gilberto", Generos.MPB, "1973",
                        Formato.CD, 5, 80.0, 20.0);
                fachada.cadastrarDisco("Ganha-se Pouco mas é divertido", "Cristina Buarque", Generos.SAMBA, "2001",
                        Formato.K7, 3, 150.0, 40.0);
                fachada.cadastrarDisco("Geraes", "Milton Nascimento", Generos.OUTRO, "1976",
                        Formato.VINIL, 2, 200.0, 50.0);

                System.out.println("   Discos cadastrados com sucesso!");
            }

            System.out.println("\n---------- Cadastrando novo cliente-----------");
            fachada.cadastrarCliente("Gabriel Paes", "123", "123.456.789-00",
                    "gabriel@email.com", "Rua das casas, 123");


            System.out.println("\n Cliente faz login");
            if (fachada.login("123.456.789-00", "123")) {
                System.out.println("   Login bem-sucedido!");


                System.out.println("\nCliente animado começa a buscar discos por gênero SAMBA e MPB");
                Disco[] discosSAMBA = fachada.consultarDiscosPorGenero(Generos.SAMBA);
                for (Disco d : discosSAMBA) {
                    System.out.println("   - " + d.getNome() + " - R$ " + d.getPrecoVenda());
                }

                Disco[] discosMPB = fachada.consultarDiscosPorGenero(Generos.MPB);
                for (Disco d : discosMPB) {
                    System.out.println("\n   - " + d.getNome() + " - R$ " + d.getPrecoVenda());
                }


                System.out.println("\n---------Criando novo pedido-----------");
                Pedido pedido = fachada.criarPedido(Pagamento.PIX);


                System.out.println("\n Adicionando itens ao carrinho");
                fachada.adicionarItemAoCarrinho(pedido.getIdPedido(), 1, 1);
                fachada.adicionarItemAoCarrinho(pedido.getIdPedido(), 2, 2);
                fachada.adicionarItemAoCarrinho(pedido.getIdPedido(), 3, 1);


                System.out.println("\n------Finaliza a compra-------");
                fachada.finalizarCompra(pedido.getIdPedido());

                System.out.println("\nHistórico de pedidos do cliente");
                Pedido[] pedidos = fachada.listarMeusPedidos();
                for (Pedido p : pedidos) {
                    System.out.println("   Pedido " + p.getIdPedido() +
                            " - Valor: R$ " + p.getPrecoTotal() +
                            " - Status: " + p.getStatusPedido().getDescricao());
                }
            }



        } catch (Exception e) {
            System.out.println("ERRO: " + e.getMessage());
            e.printStackTrace();
        }

        scanner.close();
    }


    }


