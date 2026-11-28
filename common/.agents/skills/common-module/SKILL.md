---
name: common-module
description: Use or change shared endpoints in the Pulse Common Quarkus extension, including GET /features, its OpenAPI contract, and feature discovery for the current execution context.
---

# Pulse Common

## Feature discovery

`GET /features` returns HTTP 200 with a JSON array of enabled feature names for the current execution context. For example, `["TRACEABILITY"]` indicates that the context has the configured traceability role. The array can contain other feature names or be empty.

The shared endpoint lives in `common/runtime/src/main/java/com/damdamdeo/pulse/extension/common/runtime/featureflag/FeatureEndpoint.java`. See `TraceabilityFeatureTest.java` in the traceability deployment tests for the HTTP example.

## OpenAPI

This excerpt describes the shared endpoint. Inspect the complete application contract with `GET /q/openapi?format=json`.

```yaml
openapi: 3.1.0
info:
  title: Pulse Common API
  version: 1.0.0
paths:
  /features:
    get:
      summary: Enabled features
      description: Returns enabled features.
      responses:
        '200':
          description: Enabled features list retrieved successfully
          content:
            application/json:
              schema:
                type: array
                examples:
                - [TRACEABILITY]
                items: {type: string}
      tags:
      - Feature Endpoint
```
