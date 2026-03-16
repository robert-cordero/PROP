

import classes.StrategyFactory;
import classes.types.QuestionType;

// Import correctes del paquet REAL de les estratègies
import classes.strategies.*;

import org.junit.Test;
import static org.junit.Assert.*;

public class StrategyFactoryTest {

    // --------------------------------------------------------
    // ✔ Test 1: Cada tipus de pregunta retorna l'estratègia correcta
    // --------------------------------------------------------

    @Test
    public void testCreateNStrategy() {
        assertTrue(StrategyFactory.create(QuestionType.N) instanceof NStrategy);
    }

    @Test
    public void testCreateCNSStrategy() {
        assertTrue(StrategyFactory.create(QuestionType.CNS) instanceof CNSStrategy);
    }

    @Test
    public void testCreateCNMStrategy() {
        assertTrue(StrategyFactory.create(QuestionType.CNM) instanceof CNMStrategy);
    }

    @Test
    public void testCreateQOStrategy() {
        assertTrue(StrategyFactory.create(QuestionType.QO) instanceof QOStrategy);
    }

    @Test
    public void testCreateCQOStrategy() {
        assertTrue(StrategyFactory.create(QuestionType.CQO) instanceof CQOStrategy);
    }

    @Test
    public void testCreateQNStrategy() {
        assertTrue(StrategyFactory.create(QuestionType.QN) instanceof QNStrategy);
    }

    @Test
    public void testCreateCQNStrategy() {
        assertTrue(StrategyFactory.create(QuestionType.CQN) instanceof CQNStrategy);
    }

    @Test
    public void testCreateSStrategy() {
        assertTrue(StrategyFactory.create(QuestionType.S) instanceof SStrategy);
    }

    @Test
    public void testCreateCSStrategy() {
        assertTrue(StrategyFactory.create(QuestionType.CS) instanceof CSStrategy);
    }

    // --------------------------------------------------------
    // ✔ Test 2: Si el tipus és null, ha de llençar excepció
    // --------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testCreateNullThrows() {
        StrategyFactory.create(null);
    }
}
