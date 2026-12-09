package com.damdamdeo.pulse.extension.query.deployment;

import io.quarkus.test.QuarkusExtensionTest;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;

import static io.restassured.RestAssured.given;

class OpenapiValidationTest {

    @RegisterExtension
    static QuarkusExtensionTest runner = new QuarkusExtensionTest()
            .withEmptyApplication()
            .withConfigurationResource("application.properties");

    @Test
    void shouldReturnExpectedOpenapi() throws JSONException {
        final String actual = given()
                .when()
                .log().all()
                .get("/q/openapi?format=json")
                .then()
                .log().all()
                .statusCode(200)
                .extract().asString();
        JSONAssert.assertEquals("""
                {
                    "openapi": "3.1.0",
                    "components": {
                        "schemas": {
                            "ContentType": {
                                "type": "string",
                                "enum": [
                                    "APPLICATION_PDF",
                                    "IMAGE_JPEG",
                                    "IMAGE_JPG",
                                    "IMAGE_PNG"
                                ]
                            },
                            "FileInfo": {
                                "required": [
                                    "fileIdentifier",
                                    "filename",
                                    "contentType",
                                    "contentLength",
                                    "updatedAt",
                                    "uploadedBy",
                                    "ownedBy",
                                    "metadata"
                                ],
                                "type": "object",
                                "properties": {
                                    "fileIdentifier": {
                                        "type": "string"
                                    },
                                    "filename": {
                                        "type": "string"
                                    },
                                    "contentType": {
                                        "$ref": "#/components/schemas/ContentType"
                                    },
                                    "contentLength": {
                                        "type": "integer",
                                        "format": "int64"
                                    },
                                    "updatedAt": {
                                        "type": "string"
                                    },
                                    "uploadedBy": {
                                        "type": "string"
                                    },
                                    "ownedBy": {
                                        "type": "string"
                                    },
                                    "fileMetadata": {
                                        "type": "object",
                                        "additionalProperties": {
                                            "type": "array",
                                            "items": {
                                                "type": "string"
                                            }
                                        }
                                    },
                                    "customMetadata": {
                                        "type": "object",
                                        "additionalProperties": {
                                            "type": "string"
                                        }
                                    }
                                }
                            },
                            "HttpProblem": {
                                "description": "HTTP Problem Response according to RFC9457 and RFC7807",
                                "additionalProperties": true,
                                "type": "object",
                                "properties": {
                                    "type": {
                                        "type": "string",
                                        "format": "uri-reference",
                                        "description": "A optional URI reference that identifies the problem type",
                                        "examples": [
                                            "https://example.com/errors/not-found"
                                        ]
                                    },
                                    "title": {
                                        "type": "string",
                                        "description": "A optional, short, human-readable summary of the problem type",
                                        "examples": [
                                            "Not Found"
                                        ]
                                    },
                                    "status": {
                                        "type": "integer",
                                        "format": "int32",
                                        "description": "The HTTP status code for this occurrence of the problem",
                                        "examples": [
                                            404
                                        ]
                                    },
                                    "detail": {
                                        "type": "string",
                                        "description": "A optional human-readable explanation specific to this occurrence of the problem",
                                        "examples": [
                                            "Record not found"
                                        ]
                                    },
                                    "instance": {
                                        "type": "string",
                                        "format": "uri-reference",
                                        "description": "A URI reference that identifies the specific occurrence of the problem",
                                        "examples": [
                                            "https://api.example.com/errors/123"
                                        ]
                                    }
                                }
                            },
                            "HttpValidationProblem": {
                                "description": "HTTP Validation Problem Response according to RFC9457 and RFC7807",
                                "additionalProperties": true,
                                "type": "object",
                                "properties": {
                                    "type": {
                                        "type": "string",
                                        "format": "uri-reference",
                                        "description": "A optional URI reference that identifies the problem type",
                                        "examples": [
                                            "https://example.com/errors/not-found"
                                        ]
                                    },
                                    "title": {
                                        "type": "string",
                                        "description": "A optional, short, human-readable summary of the problem type",
                                        "examples": [
                                            "Not Found"
                                        ]
                                    },
                                    "status": {
                                        "type": "integer",
                                        "format": "int32",
                                        "description": "The HTTP status code for this occurrence of the problem",
                                        "examples": [
                                            404
                                        ]
                                    },
                                    "detail": {
                                        "type": "string",
                                        "description": "A optional human-readable explanation specific to this occurrence of the problem",
                                        "examples": [
                                            "Record not found"
                                        ]
                                    },
                                    "instance": {
                                        "type": "string",
                                        "format": "uri-reference",
                                        "description": "A URI reference that identifies the specific occurrence of the problem",
                                        "examples": [
                                            "https://api.example.com/errors/123"
                                        ]
                                    },
                                    "violations": {
                                        "type": "array",
                                        "items": {
                                            "$ref": "#/components/schemas/Violation"
                                        },
                                        "description": "List of validation constraint violations that occurred"
                                    }
                                }
                            },
                            "Traceability": {
                                "required": [
                                    "token",
                                    "fileIdentifier",
                                    "downloadedBy",
                                    "downloadedAt"
                                ],
                                "type": "object",
                                "properties": {
                                    "token": {
                                        "type": "string"
                                    },
                                    "fileIdentifier": {
                                        "type": "string"
                                    },
                                    "downloadedBy": {
                                        "type": "string"
                                    },
                                    "downloadedAt": {
                                        "type": "string"
                                    }
                                }
                            },
                            "Violation": {
                                "type": "object",
                                "description": "Validation constraint violation details",
                                "properties": {
                                    "field": {
                                        "type": "string",
                                        "description": "The field for which the validation failed",
                                        "examples": [
                                            "#/profile/email"
                                        ]
                                    },
                                    "in": {
                                        "type": "string",
                                        "description": "Part of the http request where the validation error occurred such as query, path, header, form, body",
                                        "examples": [
                                            "query",
                                            "path",
                                            "header",
                                            "form",
                                            "body"
                                        ]
                                    },
                                    "message": {
                                        "type": "string",
                                        "description": "Description of the validation error",
                                        "examples": [
                                            "Invalid email format"
                                        ]
                                    }
                                }
                            }
                        }
                    },
                    "paths": {
                        "/features": {
                            "get": {
                                "summary": "Enabled features",
                                "description": "Returns enabled features.",
                                "responses": {
                                    "200": {
                                        "description": "Enabled features list retrieved successfully",
                                        "content": {
                                            "application/json": {
                                                "schema": {
                                                    "type": "array",
                                                    "examples": [
                                                        [
                                                            "TRACEABILITY"
                                                        ]
                                                    ],
                                                    "items": {
                                                        "type": "string"
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                                "tags": [
                                    "Feature Endpoint"
                                ]
                            }
                        },
                        "/file/{fileIdentifier}/download": {
                            "get": {
                                "summary": "Download a file",
                                "description": "Download a file identified by his identifier.",
                                "parameters": [
                                    {
                                        "description": "File identifier",
                                        "required": true,
                                        "schema": {
                                            "type": "string"
                                        },
                                        "name": "fileIdentifier",
                                        "in": "path"
                                    },
                                    {
                                        "description": "Content disposition",
                                        "required": false,
                                        "schema": {
                                            "type": "string",
                                            "default": "INLINE",
                                            "enum": [
                                                "INLINE",
                                                "ATTACHMENT"
                                            ]
                                        },
                                        "name": "contentDisposition",
                                        "in": "query"
                                    }
                                ],
                                "responses": {
                                    "200": {
                                        "description": "File downloaded successfully",
                                        "headers": {
                                            "Content-Disposition": {
                                                "description": "Content disposition",
                                                "schema": {
                                                    "type": "string"
                                                }
                                            },
                                            "Content-Type": {
                                                "description": "File MIME Type.",
                                                "schema": {
                                                    "type": "string"
                                                }
                                            },
                                            "Content-Length": {
                                                "description": "File length.",
                                                "schema": {
                                                    "format": "int64",
                                                    "type": "integer"
                                                }
                                            }
                                        },
                                        "content": {
                                            "*/*": {
                                                "schema": {
                                                    "format": "binary",
                                                    "type": "string"
                                                }
                                            }
                                        }
                                    },
                                    "500": {
                                        "description": "Internal Server Error",
                                        "content": {
                                            "application/problem+json": {
                                                "schema": {
                                                    "$ref": "#/components/schemas/HttpProblem"
                                                }
                                            }
                                        }
                                    },
                                    "404": {
                                        "description": "Not found",
                                        "content": {
                                            "application/problem+json": {
                                                "schema": {
                                                    "$ref": "#/components/schemas/HttpProblem"
                                                }
                                            }
                                        }
                                    },
                                    "403": {
                                        "description": "Forbidden access",
                                        "content": {
                                            "application/problem+json": {
                                                "schema": {
                                                    "$ref": "#/components/schemas/HttpProblem"
                                                }
                                            }
                                        }
                                    },
                                    "409": {
                                        "description": "Conflict",
                                        "content": {
                                            "application/problem+json": {
                                                "schema": {
                                                    "$ref": "#/components/schemas/HttpProblem"
                                                }
                                            }
                                        }
                                    },
                                    "400": {
                                        "description": "Bad Request",
                                        "content": {
                                            "application/problem+json": {
                                                "schema": {
                                                    "$ref": "#/components/schemas/HttpProblem"
                                                }
                                            }
                                        }
                                    }
                                },
                                "tags": [
                                    "File Endpoint"
                                ]
                            }
                        },
                        "/file/{fileIdentifier}/info": {
                            "get": {
                                "summary": "Get file info",
                                "description": "Get file info by his identifier.",
                                "parameters": [
                                    {
                                        "description": "File identifier",
                                        "required": true,
                                        "schema": {
                                            "type": "string"
                                        },
                                        "name": "fileIdentifier",
                                        "in": "path"
                                    }
                                ],
                                "responses": {
                                    "200": {
                                        "description": "File information retrieved successfully",
                                        "content": {
                                            "application/json": {
                                                "schema": {
                                                    "$ref": "#/components/schemas/FileInfo"
                                                }
                                            }
                                        }
                                    },
                                    "500": {
                                        "description": "Internal Server Error",
                                        "content": {
                                            "application/problem+json": {
                                                "schema": {
                                                    "$ref": "#/components/schemas/HttpProblem"
                                                }
                                            }
                                        }
                                    },
                                    "404": {
                                        "description": "Not found",
                                        "content": {
                                            "application/problem+json": {
                                                "schema": {
                                                    "$ref": "#/components/schemas/HttpProblem"
                                                }
                                            }
                                        }
                                    },
                                    "403": {
                                        "description": "Forbidden access",
                                        "content": {
                                            "application/problem+json": {
                                                "schema": {
                                                    "$ref": "#/components/schemas/HttpProblem"
                                                }
                                            }
                                        }
                                    },
                                    "409": {
                                        "description": "Conflict",
                                        "content": {
                                            "application/problem+json": {
                                                "schema": {
                                                    "$ref": "#/components/schemas/HttpProblem"
                                                }
                                            }
                                        }
                                    },
                                    "400": {
                                        "description": "Bad Request",
                                        "content": {
                                            "application/problem+json": {
                                                "schema": {
                                                    "$ref": "#/components/schemas/HttpProblem"
                                                }
                                            }
                                        }
                                    }
                                },
                                "tags": [
                                    "File Endpoint"
                                ]
                            }
                        },
                        "/file/{fileIdentifier}/traceByFileIdentifier": {
                            "get": {
                                "summary": "List of Traceability",
                                "description": "Return list of Traceability by his identifier.",
                                "parameters": [
                                    {
                                        "description": "File identifier",
                                        "required": true,
                                        "schema": {
                                            "type": "string"
                                        },
                                        "name": "fileIdentifier",
                                        "in": "path"
                                    }
                                ],
                                "responses": {
                                    "200": {
                                        "description": "Traceability list retrieved successfully",
                                        "content": {
                                            "application/json": {
                                                "schema": {
                                                    "type": "array",
                                                    "items": {
                                                        "$ref": "#/components/schemas/Traceability"
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    "500": {
                                        "description": "Internal Server Error",
                                        "content": {
                                            "application/problem+json": {
                                                "schema": {
                                                    "$ref": "#/components/schemas/HttpProblem"
                                                }
                                            }
                                        }
                                    },
                                    "404": {
                                        "description": "Not found",
                                        "content": {
                                            "application/problem+json": {
                                                "schema": {
                                                    "$ref": "#/components/schemas/HttpProblem"
                                                }
                                            }
                                        }
                                    },
                                    "403": {
                                        "description": "Forbidden access",
                                        "content": {
                                            "application/problem+json": {
                                                "schema": {
                                                    "$ref": "#/components/schemas/HttpProblem"
                                                }
                                            }
                                        }
                                    },
                                    "409": {
                                        "description": "Conflict",
                                        "content": {
                                            "application/problem+json": {
                                                "schema": {
                                                    "$ref": "#/components/schemas/HttpProblem"
                                                }
                                            }
                                        }
                                    },
                                    "400": {
                                        "description": "Bad Request",
                                        "content": {
                                            "application/problem+json": {
                                                "schema": {
                                                    "$ref": "#/components/schemas/HttpProblem"
                                                }
                                            }
                                        }
                                    }
                                },
                                "tags": [
                                    "File Endpoint"
                                ]
                            }
                        }
                    },
                    "info": {
                        "title": "TodoTaking API",
                        "version": "1.0.0-SNAPSHOT"
                    }
                }
                """, actual, JSONCompareMode.STRICT);
    }
}
