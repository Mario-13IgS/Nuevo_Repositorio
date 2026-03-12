import java.util.*;

public class Lexer {

    private String input;
    private int pos = 0;
    private int linea = 1;

    // Mapa de palabras reservadas
    private static final Map<String, TipoToken> palabrasReservadas = new HashMap<>();

    static {

        // estructuras
        palabrasReservadas.put("if", TipoToken.IF);
        palabrasReservadas.put("else", TipoToken.ELSE);
        palabrasReservadas.put("while", TipoToken.WHILE);
        palabrasReservadas.put("for", TipoToken.FOR);

        // funciones
        palabrasReservadas.put("function", TipoToken.FUNCTION);
        palabrasReservadas.put("main", TipoToken.MAIN);
        palabrasReservadas.put("return", TipoToken.RETURN);

        // tipos de variables (agregados)
        palabrasReservadas.put("int", TipoToken.INT);
        palabrasReservadas.put("double", TipoToken.DOUBLE);
        palabrasReservadas.put("bool", TipoToken.BOOL);
        palabrasReservadas.put("string", TipoToken.STRING);

        // nuevos tipos extra
        palabrasReservadas.put("entero", TipoToken.ENTERO);
        palabrasReservadas.put("decimal", TipoToken.DECIMAL);
        palabrasReservadas.put("cadena", TipoToken.CADENA);
        palabrasReservadas.put("booleano", TipoToken.BOOLEANO);

        // funciones del lenguaje
        palabrasReservadas.put("print", TipoToken.PRINT);
        palabrasReservadas.put("input", TipoToken.INPUT);
    }

    public Lexer(String input){
        this.input = input;
    }

    public List<Token> analizar(){

        List<Token> tokens = new ArrayList<>();

        while(pos < input.length()){

            char c = input.charAt(pos);

            if(Character.isWhitespace(c)){
                pos++;
                continue;
            }

            if(Character.isDigit(c)){
                tokens.add(numero());
                continue;
            }

            if(Character.isLetter(c)){
                tokens.add(identificador());
                continue;
            }

            switch(c){

                case '{':
                    tokens.add(new Token(TipoToken.LLAVE_ABRE,"{",linea));
                    pos++;
                    break;

                case '}':
                    tokens.add(new Token(TipoToken.LLAVE_CIERRA,"}",linea));
                    pos++;
                    break;

                case '+':
                    tokens.add(new Token(TipoToken.MAS,"+",linea));
                    pos++;
                    break;

                case '-':
                    tokens.add(new Token(TipoToken.MENOS,"-",linea));
                    pos++;
                    break;

                case '*':
                    tokens.add(new Token(TipoToken.MULT,"*",linea));
                    pos++;
                    break;

                case '/':
                    tokens.add(new Token(TipoToken.DIV,"/",linea));
                    pos++;
                    break;

                case '(':
                    tokens.add(new Token(TipoToken.PARENTESIS_ABRE,"(",linea));
                    pos++;
                    break;

                case ')':
                    tokens.add(new Token(TipoToken.PARENTESIS_CIERRA,")",linea));
                    pos++;
                    break;

                case '=':
                    tokens.add(new Token(TipoToken.IGUAL,"=",linea));
                    pos++;
                    break;

                case ';':
                    tokens.add(new Token(TipoToken.PUNTO_Y_COMA,";",linea));
                    pos++;
                    break;

                default:
                    pos++;
            }
        }

        tokens.add(new Token(TipoToken.EOF,"EOF",linea));

        return tokens;
    }

    private Token numero(){

        StringBuilder sb = new StringBuilder();

        while(pos < input.length() &&
                Character.isDigit(input.charAt(pos))){

            sb.append(input.charAt(pos));
            pos++;
        }

        return new Token(TipoToken.NUMERO,sb.toString(),linea);
    }

    private Token identificador(){

        StringBuilder sb = new StringBuilder();

        while(pos < input.length() &&
                Character.isLetterOrDigit(input.charAt(pos))){

            sb.append(input.charAt(pos));
            pos++;
        }

        String palabra = sb.toString();

        if(palabrasReservadas.containsKey(palabra)){
            return new Token(palabrasReservadas.get(palabra), palabra, linea);
        }

        return new Token(TipoToken.IDENTIFICADOR,palabra,linea);
    }
}