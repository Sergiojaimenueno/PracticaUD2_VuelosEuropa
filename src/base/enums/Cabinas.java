package base.enums;

    public enum Cabinas {
        TURISTA("Turista"),
        BUSINESS("Business");

        private String valor;

        Cabinas(String valor) {
            this.valor = valor;
        }

        public String getValor() {
            return valor;
        }
    }

