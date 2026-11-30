package external;

public class ExternalPaymentGateway {

    // Returns 0 on success, another number on failure.
    public int makeTransaction(long amountInCents, String currencyCode, String cardToken) {
        System.out.println("[Gateway] " + amountInCents + " cents " + currencyCode + " token=" + cardToken);
        if (amountInCents <= 0) {
            return 1;
        }
        if (cardToken == null || cardToken.length() <= 4) {
            return 2;
        }
        return 0;
    }
}