package grupoexito.rappiproductdetails.domain.event;

import grupoexito.domain.elk.TransactionELK;
import org.assertj.core.api.Assertions;
import org.junit.Test;

public class TransactionToELKTest {

    private TransactionELK transactionELK;
    private TransactionToELK transactionToELK;

    @Test
    public void correctExecution() {
        transactionToELK = new TransactionToELK(transactionELK);

        Assertions.assertThat(transactionToELK)
                .isEqualTo(TransactionToELK.builder()
                        .transaction(transactionELK)
                        .build());
    }

    @Test
    public void nameTest() {
        transactionToELK = new TransactionToELK(transactionELK);
        final String eventName = "traceability.queue";
        final String methodResponse = transactionToELK.name();

        Assertions.assertThat(methodResponse).isEqualTo(eventName);
    }

    @Test
    public void getData() {
        transactionToELK = TransactionToELK.builder()
                .transaction(transactionELK)
                .build();
        final Object methodResponse = transactionToELK.getData();

        Assertions.assertThat(methodResponse).isEqualTo(transactionELK);
    }
}