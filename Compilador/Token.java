public class Token {

    public TipoToken tipo;
    public String valor;
    public int linea;

    public Token(TipoToken tipo, String valor, int linea) {
        this.tipo = tipo;
        this.valor = valor;
        this.linea = linea;
    }

    @Override
    public String toString() {
        return tipo + " -> " + valor;
    }
}