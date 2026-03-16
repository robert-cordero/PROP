package classes;

import classes.types.QuestionType;

public class AnswerValidatorFactory {
    public static AnswerValidator getValidator(QuestionType type) {
        if (type == null) {
            throw new IllegalArgumentException("QuestionType cannot be null");
        }
        
        return switch (type) {
            case N, CNS, CNM, QO, CQO -> new NumericValidator();
            
            case QN, CQN, S, CS -> new StringValidator();
            
            default -> new StringValidator();
        };
    }
}

/*
N: Numerica.
CNS: Conjunt de númerica on el valor associat es calcula com la suma de tots els valors.
CNM: Conjunt de númerica on el valor associat es calcula com la mitjana de tots els valors.
QO: Qualitativa ordenada (poc, una mica, molt...).
CQO: Conjunt de qualitatives ordenades.
QN: Qualitativa no ordenada. D'x valors possibles, una resposta és un ("blue", "red"). Si dos resposes són iguals la dist'ancia és 0, si no 1.
CQN: Conjunt de qualitatives no ordenades.
S: String lliure
CS: Conjunt d'Strings lliures
 */