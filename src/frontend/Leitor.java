package frontend;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

// métodos para ler valores e validá-los
public class Leitor {

    private static final Scanner scanner = new Scanner(System.in);

    // formato estrito: rejeita datas impossíveis como 31/02/2026
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    // leitor de inteiros
    public static int LeitorInt(String texto) {
        while (true) {
            System.out.print(texto); // texto é introduzido posteriormente no main
            String textoIntroduzido = scanner.nextLine().trim(); // o trim corta os espaços em branco pra nao bugar

            try {
                return Integer.parseInt(textoIntroduzido); // converte o texto introduzido em inteiros
            } catch (NumberFormatException e) { // se der erro, isto "apanha" o erro e imprime esta frase
                System.out.println("ERRO: Deve ser introduzido um número inteiro válido.");
            }
        }
    }

    // leitor de strings
    public static String LeitorString(String texto) {
        while (true) {
            System.out.print(texto); // texto é introduzido posteriormente no main
            String textoIntroduzido = scanner.nextLine().trim(); // o trim corta os espaços em branco pra nao bugar

            if (!textoIntroduzido.isEmpty()) { // se nao for introduzido texto da erro
                return textoIntroduzido;
            } else {
                System.out.println("ERRO: Deve ser introduzido algum texto.");
            }
        }
    }

    // serve pra nao ter que tar sempre a verificar se foi escolhida uma opcao valida no switch
    public static int LeitorIntervalo(String texto, int min, int max) {
        while (true) {
            int numero = LeitorInt(texto); // usa o metodo anterior para verificar se foi introduzido um inteiro

            if (numero >= min && numero <= max) {
                return numero;
            } else {
                System.out.println("ERRO: A opção escolhida deve estar entre " + min + " e " + max + ".");
            }
        }
    }

    // leitor de datas no formato dd/MM/aaaa
    public static LocalDate LeitorData(String texto) {
        while (true) {
            System.out.print(texto);
            String textoIntroduzido = scanner.nextLine().trim();

            try {
                return LocalDate.parse(textoIntroduzido, FORMATO_DATA);
            } catch (DateTimeParseException e) {
                System.out.println("ERRO: Data inválida. Use o formato dd/MM/aaaa.");
            }
        }
    }

    // pergunta sim/não; devolve true se a resposta for "Sim"
    public static boolean LeitorConfirmacao(String texto) {
        return LeitorIntervalo(texto + " (1 - Sim / 0 - Não): ", 0, 1) == 1;
    }
}