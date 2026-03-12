import java.util.*;

public class NodoAST {

    String tipo;
    List<NodoAST> hijos = new ArrayList<>();
    Token token;

    public NodoAST(String tipo){
        this.tipo = tipo;
    }

    public void agregar(NodoAST nodo){
        hijos.add(nodo);
    }
}