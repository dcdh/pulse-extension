package com.damdamdeo.pulse.extension.common.runtime.audience;

import com.damdamdeo.pulse.extension.common.runtime.BackendUserConfiguration;
import com.damdamdeo.pulse.extension.core.permission.BackendUserVisibilityRolesProvider;
import io.quarkus.arc.Unremovable;
import jakarta.annotation.Priority;
import jakarta.enterprise.inject.Reserve;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

import java.util.List;

@Singleton
@Unremovable
@Reserve
@Priority(0)
public class SmallryeConfigBackendUserVisibilityRolesProvider implements BackendUserVisibilityRolesProvider {

    @Inject
    BackendUserConfiguration backendUserConfiguration;

    @Override
    public List<String> provide() {
        return backendUserConfiguration.visibility().roles().orElseGet(List::of);
    }
}
