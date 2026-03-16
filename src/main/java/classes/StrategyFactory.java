package classes;

import classes.strategies.*;
import classes.types.QuestionType;

/**
 * Factoria responsable de crear l'estratègia de normalització adequada
 * segons el tipus de pregunta definit a {@link QuestionType}.
 *
 * Aquesta classe encapsula la lògica de selecció del patró Strategy,
 * permetent que la resta del sistema pugui obtenir l'estratègia correcta
 * sense conèixer les seves implementacions concretes.
 */
public class StrategyFactory {

    /**
     * Retorna una instància de la classe que implementa la normalització
     * corresponent al tipus de pregunta indicat.
     *
     * @param tipo El tipus de pregunta, definit a l'enumeració {@link QuestionType}.
     * @return Una estratègia de normalització adequada per al tipus donat.
     *
     * @throws IllegalArgumentException Si el tipus no està suportat per la factoria.
     */
    public static NormalizeStrategy create(QuestionType tipo) {
        switch (tipo) {
            case N:   return new NStrategy();
            case CNS: return new CNSStrategy();
            case CNM: return new CNMStrategy();
            case QO:  return new QOStrategy();
            case CQO: return new CQOStrategy();
            case QN:  return new QNStrategy();
            case CQN: return new CQNStrategy();
            case S:   return new SStrategy();
            case CS:  return new CSStrategy();
            default:
                throw new IllegalArgumentException("Tipo no soportado: " + tipo);
        }
    }
}
