package pe.test.exchange.domain.exception;

public class ExchangeRateException extends RuntimeException {

    private final boolean timeout;

    public ExchangeRateException(String message) {
        super(message);
        this.timeout = false;
    }

    public ExchangeRateException(
            String message,
            boolean timeout) {

        super(message);
        this.timeout = timeout;
    }

    public boolean isTimeout() {
        return timeout;
    }
}