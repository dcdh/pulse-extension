package com.damdamdeo.pulse.extension.common.runtime.serialization;

import com.damdamdeo.pulse.extension.core.connecteduser.Username;
import com.damdamdeo.pulse.extension.core.executedby.ExecutedBy;
import com.damdamdeo.pulse.extension.core.job.JobName;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.deser.std.StdDeserializer;

import java.util.Objects;

public final class ExecutedByDeserializer extends StdDeserializer<ExecutedBy> {

    public ExecutedByDeserializer() {
        super(ExecutedBy.class);
    }

    @Override
    public ExecutedBy deserialize(final JsonParser p, final DeserializationContext ctxt) throws JacksonException {
        Objects.requireNonNull(p);
        Objects.requireNonNull(ctxt);
        final String value = p.getString();
        if (ExecutedBy.NotAvailable.DISCRIMINANT.equals(value)) {
            return ExecutedBy.NotAvailable.INSTANCE;
        } else if (ExecutedBy.Anonymous.DISCRIMINANT.equals(value)) {
            return ExecutedBy.Anonymous.INSTANCE;
        } else if (value.startsWith(ExecutedBy.EndUser.DISCRIMINANT + ExecutedBy.SEPARATOR)) {
            return new ExecutedBy.EndUser(new Username(value.substring(
                    (ExecutedBy.EndUser.DISCRIMINANT + ExecutedBy.SEPARATOR).length())));
        } else if (value.startsWith(ExecutedBy.ServiceAccount.DISCRIMINANT + ExecutedBy.SEPARATOR)) {
            return new ExecutedBy.ServiceAccount(value.substring((ExecutedBy.ServiceAccount.DISCRIMINANT + ExecutedBy.SEPARATOR).length()));
        } else if (value.startsWith(ExecutedBy.Job.DISCRIMINANT + ExecutedBy.SEPARATOR)) {
            return new ExecutedBy.Job(new JobName(value.substring(
                    (ExecutedBy.Job.DISCRIMINANT + ExecutedBy.SEPARATOR).length())));
        } else if (ExecutedBy.Banned.DISCRIMINANT.equals(value)) {
            return ExecutedBy.Banned.INSTANCE;
        }
        throw new IllegalArgumentException("Invalid ExecutedBy value: " + value);
    }
}
