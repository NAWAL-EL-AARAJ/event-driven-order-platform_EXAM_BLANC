package ma.enset.kafkapublisher;

public class KafkaEventPublicationException extends RuntimeException {
    public KafkaEventPublicationException(String message, Throwable cause) { super(message, cause); }
}
