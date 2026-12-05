package com.damdamdeo.pulse.extension.common.runtime.serialization;

import tools.jackson.databind.json.JsonMapper;

public interface DomainObjectMapperCustomizer {

    void customize(JsonMapper.Builder builder);
}
