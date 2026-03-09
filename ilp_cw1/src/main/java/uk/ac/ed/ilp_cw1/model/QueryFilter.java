package uk.ac.ed.ilp_cw1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class QueryFilter {
    private String attribute;
    private String operator;
    private String value;

    public String getAttribute() { return attribute; }
    public String getOperator() { return operator; }
    public String getValue() { return value; }

    public void setAttribute(String attribute) { this.attribute = attribute; }
    public void setOperator(String operator) { this.operator = operator; }
    public void setValue(String value) { this.value = value; }
}
