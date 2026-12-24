package com.damdamdeo.pulse.extension.core;

import com.damdamdeo.pulse.extension.core.connecteduser.Username;

public interface User extends View {

    UserId id();

    Username username();
}
