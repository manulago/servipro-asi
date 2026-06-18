package es.udc.asi.servipro_rest.model.exception;

public class InstanceNotFoundException extends Exception {

    private final String instanceType;
    private final Object instanceId;

    public InstanceNotFoundException(String instanceType, Object instanceId) {
        super("Instance of type '" + instanceType + "' with id '" + instanceId + "' not found.");
        this.instanceType = instanceType;
        this.instanceId = instanceId;
    }

    public String getInstanceType() { return instanceType; }
    public Object getInstanceId() { return instanceId; }
}
