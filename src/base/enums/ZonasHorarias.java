package base.enums;

public enum ZonasHorarias {
    UTC0("UTC+0"),
    UTC1("UTC+1"),
    UTC2("UTC+2"),
    UTC3("UTC+3");

    private String valor;

    ZonasHorarias(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }
}
