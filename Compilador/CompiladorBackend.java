import java.util.*;

public class CompiladorBackend {

    static Set<String> keywords = Set.of(
            "function","main","int","print"
    );

    public static void main(String[] args){

        if(args.length < 2){
            System.out.println("Uso: java CompiladorBackend [compilar|ejecutar] codigo");
            return;
        }

        String modo = args[0];
        String codigo = args[1];

        if(modo.equals("compilar")){

            System.out.println("TOKENS:");

            StringTokenizer tokenizer =
                    new StringTokenizer(codigo," \n\t()+-*/=;{}",true);

            while(tokenizer.hasMoreTokens()){

                String token = tokenizer.nextToken().trim();

                if(token.isEmpty()) continue;

                if(keywords.contains(token))
                    System.out.println("KEYWORD: " + token);

                else if(token.matches("[0-9]+"))
                    System.out.println("NUMBER: " + token);

                else if(token.matches("[a-zA-Z_][a-zA-Z0-9_]*"))
                    System.out.println("IDENTIFIER: " + token);

                else if(token.matches("[+\\-*/=]"))
                    System.out.println("OPERATOR: " + token);

                else if(token.equals(";"))
                    System.out.println("SEMICOLON");

                else if(token.equals("("))
                    System.out.println("LPAREN");

                else if(token.equals(")"))
                    System.out.println("RPAREN");
            }

            System.out.println("\nAST:");

            System.out.println("""
{
  "type": "Program",
  "body": [
    {
      "type": "Statements"
    }
  ]
}
""");

        } else if(modo.equals("ejecutar")){

            interpretar(codigo);

        }
    }

    static void interpretar(String codigo){

        Map<String,Integer> variables = new HashMap<>();

        String[] lineas = codigo.split(";");

        for(String linea : lineas){

            linea = linea.trim();

            if(linea.startsWith("int")){

                String[] partes = linea.split("=");

                String izquierda = partes[0].replace("int","").trim();
                String derecha = partes[1].trim();

                if(derecha.matches("[0-9]+")){

                    variables.put(izquierda,Integer.parseInt(derecha));

                }else if(variables.containsKey(derecha)){

                    variables.put(izquierda,variables.get(derecha));
                }
            }

            else if(linea.contains("=") && !linea.startsWith("int")){

                String[] lados = linea.split("=");

                String variable = lados[0].trim();
                String expr = lados[1].trim();

                String[] partes = expr.split(" ");

                if(partes.length == 3){

                    int a = obtenerValor(partes[0],variables);
                    String op = partes[1];
                    int b = obtenerValor(partes[2],variables);

                    int resultado = 0;

                    switch(op){

                        case "+": resultado = a + b; break;
                        case "-": resultado = a - b; break;
                        case "*": resultado = a * b; break;
                        case "/": resultado = a / b; break;
                    }

                    variables.put(variable,resultado);

                }else if(partes.length == 1){

                    int valor = obtenerValor(partes[0],variables);
                    variables.put(variable,valor);
                }
            }

            else if(linea.startsWith("print")){

                String contenido = linea.substring(5).trim();

                if(contenido.startsWith("\"")){

                    contenido = contenido.replace("\"","");
                    System.out.println(contenido);

                }else{

                    int valor = obtenerValor(contenido,variables);
                    System.out.println(valor);
                }
            }
        }    
    }

    static int obtenerValor(String nombre, Map<String,Integer> vars){

        if(nombre.matches("[0-9]+"))
            return Integer.parseInt(nombre);

        return vars.getOrDefault(nombre,0);
    }
}