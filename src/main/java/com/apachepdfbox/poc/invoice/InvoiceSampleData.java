package com.apachepdfbox.poc.invoice;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Données d’exemple inspirées de la facture de référence (pdfagenere.png). */
public final class InvoiceSampleData {

    private InvoiceSampleData() {}

    public static InvoiceData angolaSample() {
        InvoiceParty client = new InvoiceParty(
                "Account AO",
                List.of("Mercado Municipal do Lobito", "Benguela", "Benguela", "Angola"),
                "NIF: 51123212233");

        InvoiceParty issuer = new InvoiceParty(
                "Rumise, Lda",
                List.of("Bairro da Caponte", "Lobito", "Benguela", "ANGOLA"),
                "NIF: 51123255411");

        List<InvoiceLine> lines = new ArrayList<>();
        lines.add(line("Monitor HP V212a 1080x720", "2", "45670", "0", "14", "91340"));
        lines.add(line("Computador Portátil Lenovo ThinkPad", "1", "125000", "0", "14", "125000"));
        lines.add(line("Teclado e rato sem fios Logitech", "5", "8900", "0", "14", "44500"));
        lines.add(line("Switch rede 24 portas Gigabit", "1", "34500", "0", "14", "34500"));
        lines.add(line("Cadeira escritório ergonómica", "3", "22000", "0", "14", "66000"));
        lines.add(line("Toner HP 85A preto", "10", "6500", "0", "14", "65000"));
        lines.add(line("Papel A4 80g (caixa 5 resmas)", "4", "12000", "0", "14", "48000"));
        lines.add(line("Serviço instalação e configuração", "1", "35000", "0", "14", "35000"));
        lines.add(line("Licença Microsoft Office 365 (anual)", "6", "45000", "0", "14", "270000"));
        lines.add(line("Disco SSD NVMe 1TB Samsung", "4", "78000", "0", "14", "312000"));
        lines.add(line("Memória RAM DDR4 16GB", "8", "12500", "0", "14", "100000"));
        lines.add(line("Cabos HDMI 2m (unidade)", "15", "3500", "0", "14", "52500"));
        lines.add(line("UPS 1500VA", "2", "89000", "0", "14", "178000"));
        lines.add(line("Router Wi-Fi 6 AX3000", "3", "42000", "0", "14", "126000"));
        lines.add(line("Impressora multifunções laser cor", "1", "189000", "0", "14", "189000"));
        lines.add(line("Kit primeiros socorros", "2", "5500", "0", "14", "11000"));
        lines.add(line("Extintor pó ABC 6kg", "4", "12000", "0", "14", "48000"));
        lines.add(line("Água mineral 1,5L (pack 6)", "20", "1200", "0", "14", "24000"));
        lines.add(line("Medicamentos diversos (stock)", "1", "45000", "0", "14", "45000"));
        lines.add(line("Consultoria TI (horas)", "40", "15000", "0", "14", "600000"));
        lines.add(line("Formação utilizadores (dia)", "5", "85000", "0", "14", "425000"));
        lines.add(line("Software antivirus empresarial (licença)", "25", "3200", "0", "14", "80000"));
        lines.add(line("Servidor rack 1U (hardware)", "1", "450000", "0", "14", "450000"));
        lines.add(line("Backup NAS 4 baías vazio", "2", "98000", "0", "14", "196000"));
        lines.add(line("Cabinet metálico 42U", "1", "320000", "0", "14", "320000"));
        lines.add(line("Mão de obra montagem sala servidores", "1", "125000", "0", "14", "125000"));

        // Lignes supplémentaires pour démontrer la pagination sur 3 pages (12 + 34 + …)
        lines.add(line("Webcam Full HD com microfone USB", "6", "8500", "0", "14", "51000"));
        lines.add(line("Microfone condensador estúdio", "2", "45000", "0", "14", "90000"));
        lines.add(line("Auscultadores Bluetooth noise cancelling", "4", "32000", "0", "14", "128000"));
        lines.add(line("Docking station USB-C universal", "3", "56000", "0", "14", "168000"));
        lines.add(line("Hub USB 3.0 7 portas com alimentação", "8", "4200", "0", "14", "33600"));
        lines.add(line("Leitor de cartões SD/microSD externo", "10", "1800", "0", "14", "18000"));
        lines.add(line("Pen drive USB 3.2 128GB", "20", "9500", "0", "14", "190000"));
        lines.add(line("Disco externo USB-C 2TB", "5", "48000", "0", "14", "240000"));
        lines.add(line("Software backup empresarial (licença anual)", "3", "22000", "0", "14", "66000"));
        lines.add(line("Firewall appliance segurança rede", "1", "285000", "0", "14", "285000"));
        lines.add(line("Ponto de acesso Wi-Fi exterior IP66", "4", "67000", "0", "14", "268000"));
        lines.add(line("Switch PoE 48 portas gerido", "1", "195000", "0", "14", "195000"));
        lines.add(line("Patch panel 24 portas Cat6", "6", "5500", "0", "14", "33000"));
        lines.add(line("Cabos patch Cat6 2m (unidade)", "50", "800", "0", "14", "40000"));
        lines.add(line("Organizador cabos rack 1U", "12", "3200", "0", "14", "38400"));
        lines.add(line("PDU rack 16A com medidor", "4", "28000", "0", "14", "112000"));
        lines.add(line("Sensor temperatura rede SNMP", "8", "15000", "0", "14", "120000"));
        lines.add(line("Licença monitorização servidores (nó)", "15", "6000", "0", "14", "90000"));
        lines.add(line("Serviço auditoria segurança informática", "1", "180000", "0", "14", "180000"));
        lines.add(line("Migração dados servidor legado", "1", "95000", "0", "14", "95000"));
        lines.add(line("Configuração domínio Active Directory", "1", "72000", "0", "14", "72000"));
        lines.add(line("Implementação VPN site-to-site", "2", "55000", "0", "14", "110000"));
        lines.add(line("Caixa ferramentas rede profissional", "3", "18500", "0", "14", "55500"));
        lines.add(line("Etiquetadora industrial cabos", "2", "42000", "0", "14", "84000"));
        lines.add(line("Testador cabos rede certificador", "1", "125000", "0", "14", "125000"));
        lines.add(line("Suporte técnico prioritário (pacote 20h)", "1", "240000", "0", "14", "240000"));

        return new InvoiceData(
                "HSRF -- Desenvolvimento de Sistemas e Consultoria",
                client,
                issuer,
                "Invoice N.: FT 2021/3",
                "Original",
                "",
                "Reference: PP 2021/5",
                "Date: 02-03-2021",
                lines,
                "t17o - Processado por programa validado N.º 00/AGT/2020 Tryton ERP 5.0");
    }

    private static InvoiceLine line(String desc, String qty, String unit, String disc, String tax, String total) {
        return new InvoiceLine(
                desc,
                new BigDecimal(qty),
                new BigDecimal(unit),
                new BigDecimal(disc),
                new BigDecimal(tax),
                new BigDecimal(total));
    }
}
