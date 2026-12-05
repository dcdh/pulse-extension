package com.damdamdeo.pulse.extension.common.runtime.connecteduser;

import com.damdamdeo.pulse.extension.core.connecteduser.*;
import io.quarkus.arc.Unremovable;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Reserve;

@ApplicationScoped
@Unremovable
@Reserve
@Priority(0)
public class ConnectedUserNotAvailableUserProvider implements ConnectedUserProvider {

    @Override
    public ConnectedUser provide() throws ConnectedIsAnonymousException, UsernameNotAMailException, ConnectedUserNotAvailableException {
        throw new ConnectedUserNotAvailableException();
    }
}

