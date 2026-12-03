package inventory.notification.health;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component("sqs")
public class SqsHealthIndicator implements HealthIndicator {

    private static final int TIMEOUT_SECONDS = 3;

    private final SqsAsyncClient sqsAsyncClient;

    public SqsHealthIndicator(SqsAsyncClient sqsAsyncClient) {
        this.sqsAsyncClient = sqsAsyncClient;
    }

    @Override
    public Health health() {
        var request = sqsAsyncClient.listQueues();

        try {
            var response = request.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            int queueCount = response.queueUrls() == null
                    ? 0
                    : response.queueUrls().size();

            return Health.up()
                    .withDetail("service", "LocalStack SQS")
                    .withDetail("queueCount", queueCount)
                    .build();

        } catch (TimeoutException e) {
            request.cancel(true);
            return Health.down()
                    .withDetail("service", "LocalStack SQS")
                    .withDetail("error", "Health check timed out after " + TIMEOUT_SECONDS + " seconds")
                    .build();

        } catch (InterruptedException e) {
            request.cancel(true);
            Thread.currentThread().interrupt();
            return Health.down()
                    .withDetail("service", "LocalStack SQS")
                    .withDetail("error", "Health check was interrupted")
                    .build();

        } catch (Exception e) {
            return Health.down()
                    .withDetail("service", "LocalStack SQS")
                    .withException(e)
                    .build();
        }
    }
}