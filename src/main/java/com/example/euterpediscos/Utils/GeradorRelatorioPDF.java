package com.example.euterpediscos.Utils;

import com.example.euterpediscos.Exceptions.AcessoNegadoException;
import com.example.euterpediscos.Negocio.Beans.Disco;
import com.example.euterpediscos.Negocio.Beans.Pedido;
import com.example.euterpediscos.Negocio.Beans.Usuario;
import com.example.euterpediscos.Negocio.Fachada;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GeradorRelatorioPDF {

    private Fachada fachada = Fachada.getInstance();

    /**
     * Gera relatório completo com gráficos
     */
    public String gerarRelatorioCompleto() throws IOException, AcessoNegadoException {
        String nomeArquivo = "relatorio_loja_discos_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) +
                ".pdf";

        File dir = new File("relatorios");
        if (!dir.exists()) {
            dir.mkdir();
        }

        String caminho = "relatorios/" + nomeArquivo;

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            PDPageContentStream cs = new PDPageContentStream(document, page);

            try {
                float margin = 50;
                float yPosition = PDRectangle.A4.getHeight() - margin;

                // 1. Título
                cs.setFont(PDType1Font.HELVETICA_BOLD, 18);
                cs.beginText();
                cs.newLineAtOffset(margin, yPosition);
                cs.showText("RELATÓRIO DA LOJA DE DISCOS");
                cs.endText();
                yPosition -= 25;

                // 2. Data
                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.beginText();
                cs.newLineAtOffset(margin, yPosition);
                cs.showText("Gerado em: " + LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
                cs.endText();
                yPosition -= 20;

                // 3. Resumo
                cs.setFont(PDType1Font.HELVETICA_BOLD, 14);
                cs.beginText();
                cs.newLineAtOffset(margin, yPosition);
                cs.showText("1. RESUMO GERAL");
                cs.endText();
                yPosition -= 20;

                Pedido[] pedidos = fachada.listarTodosPedidos();
                Disco[] discos = fachada.listarTodosDiscos();
                Usuario[] clientes = fachada.listarTodosClientes();

                int totalEstoque = 0;
                for (Disco d : discos) {
                    totalEstoque += d.getQtd();
                }

                cs.setFont(PDType1Font.HELVETICA, 12);
                String[] resumo = {
                        "Total de Pedidos: " + pedidos.length,
                        "Total de Discos em Estoque: " + totalEstoque,
                        "Total de Clientes: " + clientes.length
                };
                for (String linha : resumo) {
                    cs.beginText();
                    cs.newLineAtOffset(margin + 20, yPosition);
                    cs.showText(linha);
                    cs.endText();
                    yPosition -= 18;
                }
                yPosition -= 10;

                // 4. Verifica se tem espaço para gráficos
                if (yPosition < 300) {
                    cs.close();
                    page = new PDPage(PDRectangle.A4);
                    document.addPage(page);
                    cs = new PDPageContentStream(document, page);
                    yPosition = PDRectangle.A4.getHeight() - margin;
                }

                // 5. Gráfico 1: Distribuição por Gênero
                cs.setFont(PDType1Font.HELVETICA_BOLD, 14);
                cs.beginText();
                cs.newLineAtOffset(margin, yPosition);
                cs.showText("2. DISTRIBUIÇÃO POR GÊNERO");
                cs.endText();
                yPosition -= 15;

                BufferedImage grafico = gerarGraficoGenero();
                if (grafico != null) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    ImageIO.write(grafico, "png", baos);
                    byte[] imageBytes = baos.toByteArray();

                    PDImageXObject pdImage = PDImageXObject.createFromByteArray(document, imageBytes, "grafico");
                    float scale = 0.6f;
                    float imageWidth = pdImage.getWidth() * scale;
                    float imageHeight = pdImage.getHeight() * scale;
                    cs.drawImage(pdImage, margin + 50, yPosition - imageHeight - 20, imageWidth, imageHeight);
                    yPosition -= imageHeight + 30;
                }

                // 6. Verifica se tem espaço para a segunda página
                if (yPosition < 200) {
                    cs.close();
                    page = new PDPage(PDRectangle.A4);
                    document.addPage(page);
                    cs = new PDPageContentStream(document, page);
                    yPosition = PDRectangle.A4.getHeight() - margin;
                }

                // 7. Gráfico 2: Distribuição por Formato
                cs.setFont(PDType1Font.HELVETICA_BOLD, 14);
                cs.beginText();
                cs.newLineAtOffset(margin, yPosition);
                cs.showText("3. DISTRIBUIÇÃO POR FORMATO");
                cs.endText();
                yPosition -= 15;

                BufferedImage graficoFormato = gerarGraficoFormato();
                if (graficoFormato != null) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    ImageIO.write(graficoFormato, "png", baos);
                    byte[] imageBytes = baos.toByteArray();

                    PDImageXObject pdImage = PDImageXObject.createFromByteArray(document, imageBytes, "grafico_formato");
                    float scale = 0.6f;
                    float imageWidth = pdImage.getWidth() * scale;
                    float imageHeight = pdImage.getHeight() * scale;
                    cs.drawImage(pdImage, margin + 50, yPosition - imageHeight - 20, imageWidth, imageHeight);
                }

            } finally {
                if (cs != null) {
                    cs.close();
                }
            }

            document.save(caminho);
        }

        return caminho;
    }

    /**
     * Gera gráfico de pizza por gênero - CORRIGIDO
     */
    private BufferedImage gerarGraficoGenero() {
        Disco[] discos = fachada.listarTodosDiscos();

        // Usar um mapa para contar os valores
        java.util.Map<String, Integer> contagem = new java.util.HashMap<>();

        for (Disco d : discos) {
            if (d.getQtd() > 0) {
                String genero = d.getGenero().getDescricao();
                int quantidade = d.getQtd();
                contagem.merge(genero, quantidade, Integer::sum);
            }
        }

        if (contagem.isEmpty()) {
            return null;
        }

        DefaultPieDataset dataset = new DefaultPieDataset();
        for (java.util.Map.Entry<String, Integer> entry : contagem.entrySet()) {
            dataset.setValue(entry.getKey(), entry.getValue());
        }

        JFreeChart chart = ChartFactory.createPieChart(
                "Distribuição por Gênero",
                dataset,
                true,
                true,
                false
        );

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setLabelBackgroundPaint(Color.WHITE);
        plot.setLabelFont(new Font("Arial", Font.PLAIN, 11));
        plot.setShadowPaint(null);

        chart.setBackgroundPaint(Color.WHITE);

        return chart.createBufferedImage(500, 350);
    }

    /**
     * Gera gráfico de pizza por formato - CORRIGIDO
     */
    private BufferedImage gerarGraficoFormato() {
        Disco[] discos = fachada.listarTodosDiscos();

        // Usar um mapa para contar os valores
        java.util.Map<String, Integer> contagem = new java.util.HashMap<>();

        for (Disco d : discos) {
            if (d.getQtd() > 0) {
                String formato = d.getFormato().getDescricao();
                int quantidade = d.getQtd();
                contagem.merge(formato, quantidade, Integer::sum);
            }
        }

        if (contagem.isEmpty()) {
            return null;
        }

        DefaultPieDataset dataset = new DefaultPieDataset();
        for (java.util.Map.Entry<String, Integer> entry : contagem.entrySet()) {
            dataset.setValue(entry.getKey(), entry.getValue());
        }

        JFreeChart chart = ChartFactory.createPieChart(
                "Distribuição por Formato",
                dataset,
                true,
                true,
                false
        );

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setLabelBackgroundPaint(Color.WHITE);
        plot.setLabelFont(new Font("Arial", Font.PLAIN, 11));
        plot.setShadowPaint(null);

        chart.setBackgroundPaint(Color.WHITE);

        return chart.createBufferedImage(500, 350);
    }

    /**
     * Gera relatório apenas de vendas
     */
    public String gerarRelatorioVendas() throws IOException, AcessoNegadoException {
        String nomeArquivo = "relatorio_vendas_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) +
                ".pdf";

        File dir = new File("relatorios");
        if (!dir.exists()) {
            dir.mkdir();
        }

        String caminho = "relatorios/" + nomeArquivo;

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            PDPageContentStream cs = new PDPageContentStream(document, page);

            try {
                float margin = 50;
                float yPosition = PDRectangle.A4.getHeight() - margin;

                // Título
                cs.setFont(PDType1Font.HELVETICA_BOLD, 18);
                cs.beginText();
                cs.newLineAtOffset(margin, yPosition);
                cs.showText("RELATÓRIO DE VENDAS");
                cs.endText();
                yPosition -= 25;

                // Data
                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.beginText();
                cs.newLineAtOffset(margin, yPosition);
                cs.showText("Gerado em: " + LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
                cs.endText();
                yPosition -= 30;

                // Cabeçalho da tabela
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                String[] cabecalho = {"Pedido", "Cliente", "Data", "Total"};
                float[] colunas = {100, 120, 120, 120};
                float x = margin;

                for (int i = 0; i < cabecalho.length; i++) {
                    cs.beginText();
                    cs.newLineAtOffset(x, yPosition);
                    cs.showText(cabecalho[i]);
                    cs.endText();
                    x += colunas[i];
                }
                yPosition -= 20;

                // Linha separadora
                cs.setStrokingColor(0.5f);
                cs.setLineWidth(1);
                cs.moveTo(margin, yPosition + 5);
                cs.lineTo(PDRectangle.A4.getWidth() - margin, yPosition + 5);
                cs.stroke();
                yPosition -= 10;

                // Dados
                cs.setFont(PDType1Font.HELVETICA, 11);
                Pedido[] pedidos = fachada.listarTodosPedidos();
                double totalVendas = 0;
                int count = 0;

                for (Pedido p : pedidos) {
                    if (p.getStatusPedido().toString().equals("PAGO") ||
                            p.getStatusPedido().toString().equals("ENTREGUE")) {

                        if (count > 0 && count % 20 == 0) {
                            cs.close();
                            page = new PDPage(PDRectangle.A4);
                            document.addPage(page);
                            cs = new PDPageContentStream(document, page);
                            yPosition = PDRectangle.A4.getHeight() - margin;
                        }

                        x = margin;
                        String[] dados = {
                                "#" + p.getIdPedido(),
                                String.valueOf(p.getIdCliente()),
                                p.getData().toLocalDate().toString(),
                                "R$ " + String.format("%.2f", p.getPrecoTotal())
                        };

                        for (int i = 0; i < dados.length; i++) {
                            cs.beginText();
                            cs.newLineAtOffset(x, yPosition);
                            cs.showText(dados[i]);
                            cs.endText();
                            x += colunas[i];
                        }

                        yPosition -= 18;
                        totalVendas += p.getPrecoTotal();
                        count++;
                    }
                }

                // Total geral
                yPosition -= 15;
                cs.setFont(PDType1Font.HELVETICA_BOLD, 14);
                cs.beginText();
                cs.newLineAtOffset(PDRectangle.A4.getWidth() - margin - 200, yPosition);
                cs.showText("TOTAL GERAL: R$ " + String.format("%.2f", totalVendas));
                cs.endText();

            } finally {
                if (cs != null) {
                    cs.close();
                }
            }

            document.save(caminho);
        }

        return caminho;
    }

    /**
     * Gera relatório de estoque
     */
    public String gerarRelatorioEstoque() throws IOException {
        String nomeArquivo = "relatorio_estoque_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) +
                ".pdf";

        File dir = new File("relatorios");
        if (!dir.exists()) {
            dir.mkdir();
        }

        String caminho = "relatorios/" + nomeArquivo;

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            PDPageContentStream cs = new PDPageContentStream(document, page);

            try {
                float margin = 50;
                float yPosition = PDRectangle.A4.getHeight() - margin;

                // Título
                cs.setFont(PDType1Font.HELVETICA_BOLD, 18);
                cs.beginText();
                cs.newLineAtOffset(margin, yPosition);
                cs.showText("RELATÓRIO DE ESTOQUE");
                cs.endText();
                yPosition -= 25;

                // Data
                cs.setFont(PDType1Font.HELVETICA, 12);
                cs.beginText();
                cs.newLineAtOffset(margin, yPosition);
                cs.showText("Gerado em: " + LocalDateTime.now()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
                cs.endText();
                yPosition -= 30;

                // Cabeçalho da tabela
                cs.setFont(PDType1Font.HELVETICA_BOLD, 12);
                String[] cabecalho = {"ID", "Disco", "Artista", "Estoque", "Preço"};
                float[] colunas = {40, 150, 120, 80, 100};
                float x = margin;

                for (int i = 0; i < cabecalho.length; i++) {
                    cs.beginText();
                    cs.newLineAtOffset(x, yPosition);
                    cs.showText(cabecalho[i]);
                    cs.endText();
                    x += colunas[i];
                }
                yPosition -= 20;

                // Linha separadora
                cs.setStrokingColor(0.5f);
                cs.setLineWidth(1);
                cs.moveTo(margin, yPosition + 5);
                cs.lineTo(PDRectangle.A4.getWidth() - margin, yPosition + 5);
                cs.stroke();
                yPosition -= 10;

                // Dados
                cs.setFont(PDType1Font.HELVETICA, 11);
                Disco[] discos = fachada.listarTodosDiscos();
                int totalEstoque = 0;
                int count = 0;

                for (Disco d : discos) {
                    if (count > 0 && count % 25 == 0) {
                        cs.close();
                        page = new PDPage(PDRectangle.A4);
                        document.addPage(page);
                        cs = new PDPageContentStream(document, page);
                        yPosition = PDRectangle.A4.getHeight() - margin;
                    }

                    x = margin;
                    String[] dados = {
                            String.valueOf(d.getId()),
                            d.getNome().length() > 20 ? d.getNome().substring(0, 20) + "..." : d.getNome(),
                            d.getArtista().length() > 15 ? d.getArtista().substring(0, 15) + "..." : d.getArtista(),
                            String.valueOf(d.getQtd()),
                            "R$ " + String.format("%.2f", d.getPrecoVenda())
                    };

                    for (int i = 0; i < dados.length; i++) {
                        cs.beginText();
                        cs.newLineAtOffset(x, yPosition);
                        cs.showText(dados[i]);
                        cs.endText();
                        x += colunas[i];
                    }

                    yPosition -= 18;
                    totalEstoque += d.getQtd();
                    count++;
                }

                // Total geral
                yPosition -= 15;
                cs.setFont(PDType1Font.HELVETICA_BOLD, 14);
                cs.beginText();
                cs.newLineAtOffset(PDRectangle.A4.getWidth() - margin - 200, yPosition);
                cs.showText("TOTAL EM ESTOQUE: " + totalEstoque + " unidades");
                cs.endText();

            } finally {
                if (cs != null) {
                    cs.close();
                }
            }

            document.save(caminho);
        }

        return caminho;
    }
}
