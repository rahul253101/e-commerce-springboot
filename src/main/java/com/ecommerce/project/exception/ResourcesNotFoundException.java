package com.ecommerce.project.exception;

public class ResourcesNotFoundException extends RuntimeException {
    Long fieldId;
    String resourceName;
    String fieldName;
    String field;

    public ResourcesNotFoundException(Long fieldId,String resourceName,String field){

        super(String.format("%s not found with %s: %s", resourceName, field, fieldId));
        this.fieldId = fieldId;
        this.resourceName = resourceName;
        this.field = field;
    }

    public ResourcesNotFoundException(String resourceName,String fieldName,String field){
        super(String.format("%s not found with %s: %s", resourceName, field, fieldName));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.field = field;
    }
}
