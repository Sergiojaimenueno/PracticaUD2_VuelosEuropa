package base.enums;

public enum Tarifas {
        BASICA("Básica"),
        OPTIMA("Óptima"),
        CONFORT("Confort"),
        FLEXIBLE("Flexible");

        private String valor;

        Tarifas(String valor) {
            this.valor = valor;
        }

        public String getValor() {
            return valor;
        }
    }
