import java.util.List;

public class Compilador {

    public static void main(String[] args) {

        String codigo = """
                int a = 5;
                int b = 3;
                print a + b * 2;
                """;

        Lexer lexer = new Lexer(codigo);

        List<Token> tokens = lexer.analizar();

        System.out.println("TOKENS:\n");

        for(Token t : tokens){
            System.out.println(t);
        }

        Parser parser = new Parser(tokens);

        NodoAST ast = parser.parseExpresion();

        System.out.println("\nAST generado correctamente");
    }
}