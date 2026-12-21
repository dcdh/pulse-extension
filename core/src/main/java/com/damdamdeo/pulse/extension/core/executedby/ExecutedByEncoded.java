package com.damdamdeo.pulse.extension.core.executedby;

import com.damdamdeo.pulse.extension.core.connecteduser.UsernameEncoded;
import com.damdamdeo.pulse.extension.core.event.OwnedBy;
import org.apache.commons.lang3.Validate;

import java.util.Objects;

public record ExecutedByEncoded(String encoded, OwnedBy ownedBy) {

    public ExecutedByEncoded {
        Objects.requireNonNull(encoded);
        Objects.requireNonNull(ownedBy);
        Validate.validState(ExecutedBy.Anonymous.DISCRIMINANT.equals(encoded)
                || encoded.startsWith(ExecutedBy.EndUser.DISCRIMINANT + ExecutedBy.EndUser.SEPARATOR)
                || encoded.startsWith(ExecutedBy.ServiceAccount.DISCRIMINANT + ExecutedBy.ServiceAccount.SEPARATOR)
                || ExecutedBy.NotAvailable.DISCRIMINANT.equals(encoded)
                || ExecutedBy.Banned.DISCRIMINANT.equals(encoded)
                || encoded.startsWith(ExecutedBy.Job.DISCRIMINANT + ExecutedBy.Job.SEPARATOR));
    }

    public ExecutedBy to(final UsernameDecoder usernameDecoder) {
        Objects.requireNonNull(usernameDecoder);
        try {
            if (ExecutedBy.NotAvailable.DISCRIMINANT.equals(encoded)) {
                return ExecutedBy.NotAvailable.INSTANCE;
            } else if (ExecutedBy.Anonymous.DISCRIMINANT.equals(encoded)) {
                return ExecutedBy.Anonymous.INSTANCE;
            } else if (encoded.startsWith(ExecutedBy.EndUser.DISCRIMINANT + ExecutedBy.SEPARATOR)) {
                final UsernameEncoded encodedEndUser = new UsernameEncoded(encoded.substring(
                        (ExecutedBy.EndUser.DISCRIMINANT + ExecutedBy.SEPARATOR).length()));
                return new ExecutedBy.EndUser(usernameDecoder.decode(encodedEndUser, ownedBy));
            } else if (encoded.startsWith(ExecutedBy.ServiceAccount.DISCRIMINANT + ExecutedBy.SEPARATOR)) {
                return new ExecutedBy.ServiceAccount(encoded.substring((ExecutedBy.ServiceAccount.DISCRIMINANT + ExecutedBy.SEPARATOR).length()));
            } else if (ExecutedBy.Banned.DISCRIMINANT.equals(encoded)) {
                return ExecutedBy.Banned.INSTANCE;
            }
        } catch (final UnableToDecodeException exception) {
            if (exception.isBanned()) {
                return ExecutedBy.Banned.INSTANCE;
            } else {
                return ExecutedBy.Undecodable.INSTANCE;
            }
        }
        throw new IllegalArgumentException("Invalid ExecutedBy value: " + encoded);
    }
}
