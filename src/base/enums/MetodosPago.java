package base.enums;

public enum MetodosPago {
    TARJETA("Tarjeta"),
    PAYPAL("PayPal"),
    TRANSFERENCIA("Transferencia"),
    BIZUM("Bizum");

    private String valor;

    MetodosPago(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }
}