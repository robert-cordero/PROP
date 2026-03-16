package classes;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = NumericValidator.class, name = "NumericValidator"),
        @JsonSubTypes.Type(value = QuantitativeValidator.class, name = "QuantitativeValidator"),
        @JsonSubTypes.Type(value = StringValidator.class, name = "StringValidator"),
})

public interface AnswerValidator {
    boolean validateAnswer(String answer);
}