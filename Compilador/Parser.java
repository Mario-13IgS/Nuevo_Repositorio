import java.util.List;

public class Parser {

    private List<Token> tokens;
    private int posicion = 0;

    public Parser(List<Token> tokens){
        this.tokens = tokens;
    }

    private Token tokenActual(){
        return tokens.get(posicion);
    }

    private void avanzar(){
        posicion++;
    }

    private NodoAST consumir(TipoToken tipo){

        Token token = tokenActual();

        if(token.tipo == tipo){
            avanzar();
            NodoAST nodo = new NodoAST("Terminal");
            nodo.token = token;
            return nodo;
        }

        throw new RuntimeException("Se esperaba " + tipo);
    }

    public NodoAST parseExpresion(){

        NodoAST nodo = parseTermino();
        return parseExpresionPrima(nodo);
    }

    private NodoAST parseExpresionPrima(NodoAST izq){

        if(tokenActual().tipo == TipoToken.MAS ||
           tokenActual().tipo == TipoToken.MENOS){

            NodoAST operador = consumir(tokenActual().tipo);
            NodoAST der = parseTermino();

            NodoAST nuevo = new NodoAST("Operacion");
            nuevo.agregar(izq);
            nuevo.agregar(operador);
            nuevo.agregar(der);

            return parseExpresionPrima(nuevo);
        }

        return izq;
    }

    private NodoAST parseTermino(){

        NodoAST nodo = parseFactor();
        return parseTerminoPrima(nodo);
    }

    private NodoAST parseTerminoPrima(NodoAST izq){

        if(tokenActual().tipo == TipoToken.MULT ||
           tokenActual().tipo == TipoToken.DIV){

            NodoAST operador = consumir(tokenActual().tipo);
            NodoAST der = parseFactor();

            NodoAST nuevo = new NodoAST("Operacion");
            nuevo.agregar(izq);
            nuevo.agregar(operador);
            nuevo.agregar(der);

            return parseTerminoPrima(nuevo);
        }

        return izq;
    }

    private NodoAST parseFactor(){

        Token t = tokenActual();

        if(t.tipo == TipoToken.NUMERO)
            return consumir(TipoToken.NUMERO);

        if(t.tipo == TipoToken.IDENTIFICADOR)
            return consumir(TipoToken.IDENTIFICADOR);

        if(t.tipo == TipoToken.PARENTESIS_ABRE){

            consumir(TipoToken.PARENTESIS_ABRE);
            NodoAST nodo = parseExpresion();
            consumir(TipoToken.PARENTESIS_CIERRA);

            return nodo;
        }

        throw new RuntimeException("Factor invalido");
    }
}