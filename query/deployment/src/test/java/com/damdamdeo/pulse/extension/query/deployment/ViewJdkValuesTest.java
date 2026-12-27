package com.damdamdeo.pulse.extension.query.deployment;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.View;
import com.damdamdeo.pulse.extension.core.ViewId;
import io.quarkus.test.QuarkusExtensionTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ViewJdkValuesTest {

    @RegisterExtension
    static final QuarkusExtensionTest application = new QuarkusExtensionTest()
            .withApplicationRoot(archive -> archive.addClasses(TestId.class, TestView.class, Amount.class)
                    .addClass(captured(java.util.List.of(1)).getClass()))
            .withConfigurationResource("application.properties");

    public record TestId(String id) implements AggregateId {
    }

    public record Amount(BigDecimal decimal, BigInteger integer) {
    }

    public record TestView(ViewId<TestId> id, Amount amount, LocalDate date, Month month)
            implements View<TestId> {

        @Override
        public List<String> actions() {
            return List.of();
        }
    }

    @Test
    void acceptsJdkValueTypesInsideProjectionRecords() {
        final var projection = new TestView(ViewId.from(new TestId("1")),
                new Amount(new BigDecimal("42.50"), BigInteger.TEN), LocalDate.of(2026, 11, 12), Month.NOVEMBER);
        assertEquals(new BigDecimal("42.50"), projection.amount().decimal());
    }

    static View<TestId> captured(final java.util.List<Integer> values) {
        return new View<>() {

            @Override
            public List<String> actions() {
                return List.of();
            }

            @Override
            public ViewId<TestId> id() {
                return ViewId.from(new TestId(values.getFirst().toString()));
            }
        };
    }

    @Test
    void ignoresCompilerGeneratedCaptures() {
        assertEquals("1", captured(java.util.List.of(1)).id().linkTo().id());
    }
}
