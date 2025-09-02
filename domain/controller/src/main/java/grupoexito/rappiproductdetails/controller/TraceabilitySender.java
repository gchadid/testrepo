package grupoexito.rappiproductdetails.controller;


import grupoexito.domain.canonico.Canonico;
import grupoexito.domain.elk.ElkFactory;
import grupoexito.domain.elk.Message;
import grupoexito.domain.elk.TransactionInformation;
import grupoexito.rappiproductdetails.domain.common.CustomEventsGateway;
import grupoexito.rappiproductdetails.domain.event.CanonicoFactory;
import grupoexito.rappiproductdetails.domain.event.TransactionToELK;
import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import reactor.core.publisher.Mono;

import java.util.logging.Level;

@Log
@RequiredArgsConstructor
public class TraceabilitySender implements ElkFactory, CanonicoFactory {


    private final CustomEventsGateway elkEventsGateway;
    private final String integrationName;
    private final String domainName;

    private static final String OK = "OK";
    private static final String LOG_MESSAGE = "Error sending message to Elk. Error:{0}";
    private static final String IN = "IN";
    private static final String OUT = "OUT";
    private static final String ERROR = "ERROR";
    private static final String BRULE = "BRULE";
    private static final String BUSINESS_ERROR = "ERROR DE NEGOCIO";

    public <T> Mono<Canonico<T>> emitTransactionInToElk(Canonico<T> canonico, String status, String operation,
                                                        String trace) {

        final Message message = getMessage(status, 1, 0, trace.isEmpty() ? 0 : 1);
        final TransactionInformation information = getTransactionInformation(status, trace, IN, operation);
        return elkEventsGateway.emit(new TransactionToELK(buildTransaction(canonico, message, information)))
                .onErrorResume(t -> {
                    log.log(Level.WARNING, LOG_MESSAGE, t.toString());
                    return Mono.empty();
                })
                .thenReturn(canonico);
    }

    public <T> Mono<Canonico> emitTransactionOutToElk(Canonico <T>  canonicalOrder, String men, String operation) {
        Message message = getMessage(OK, 0, 1, 0);
        return Mono.just(buildTransaction(canonicalOrder, message, getTransactionInformation(OK, men, OUT, operation)))
                .flatMap(transaction -> elkEventsGateway.emit(new TransactionToELK(transaction)))
                .onErrorResume(error -> {
                    log.log(Level.WARNING, LOG_MESSAGE, error.toString());
                    return Mono.empty();
                })
                .then(Mono.just(canonicalOrder));
    }

    public Mono<Canonico> emitTransactionOutToElkBrules(Canonico canonico, String men, String operation) {
        Message message = getMessage(BRULE, 0, 1, 1);
        return Mono.just(buildTransaction(canonico, message, getTransactionInformation(BRULE, men, OUT, operation)))
                .flatMap(transaction -> elkEventsGateway.emit(new TransactionToELK(transaction)))
                .onErrorResume(error -> {
                    log.log(Level.WARNING, LOG_MESSAGE, error.toString());
                    return Mono.empty();
                })
                .thenReturn(canonico);
    }

    public <T> Mono<Void> emitTransactionOutToElkError(Canonico<T> canonicalOrder, String status, String trace, String operation) {
        Message message = getMessage(status, 0, 1, 1);
        return Mono.just(buildTransaction(canonicalOrder, message, getTransactionInformation(validateBrule(status), trace, OUT, operation)))
                .flatMap(transaction -> elkEventsGateway.emit(new TransactionToELK(transaction)))
                .onErrorResume(error -> {
                    log.log(Level.WARNING, LOG_MESSAGE, error.toString());
                    return Mono.empty();
                });
    }

    private String validateBrule(String status){
        return BUSINESS_ERROR.equals(status)
                ? BRULE
                : ERROR;
    }
    
    private Message getMessage(String status, int in, int out, int error) {
        return Message.builder()
                .messagesIn(in)
                .messagesOut(out)
                .messagesFilter(0)
                .messagesBlocks(out)
                .messagesError(error)
                .mensaje_resultado(status)
                .build();
    }

    private TransactionInformation getTransactionInformation(String status, String trace, String type,
                                                             String operation) {
        return TransactionInformation.builder()
                .integrationName(integrationName)
                .operation(operation)
                .domainName(domainName)
                .status(status)
                .trace(status.equals(OK) ? "Successful transaction" : trace)
                .type(type)
                .build();
    }
}

