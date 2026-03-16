//package test;

import org.junit.*;

import static org.junit.Assert.assertEquals;


import classes.*;
import classes.types.*;


import static org.junit.Assert.*;  // si usas JUnit 4
import org.junit.Test;
import java.util.ArrayList;

public class TestUser {

    // Clase auxiliar para testear doQuiz
    private static class TestSurvey extends Survey {
        public boolean called = false;
        public User receivedUser = null;

        @Override
        public void doQuiz(User user) {
            this.called = true;
            this.receivedUser = user;
        }
    }

    @Test
    public void testConstructor() {
        User user = new User("alex", 10);
        assertEquals("Username incorrecto", "alex", user.getUsername());
        assertEquals("UserId incorrecto", 10, user.getUserId());
    }

    @Test
    public void testSetUserId() {
        User user = new User("alex", 10);
        user.setUserId(20);
        assertEquals("UserId no se ha actualizado", 20, user.getUserId());
    }

    @Test
    public void testSetUsername() {
        User user = new User("alex", 10);
        user.setUsername("newname");
        assertEquals("Username no se ha actualizado", "newname", user.getUsername());
    }

    @Test
    public void testDoQuiz() {
        User user = new User("alex", 10);
        TestSurvey survey = new TestSurvey();

        user.doQuiz(survey);

        assertTrue("No se llamó a survey.doQuiz()", survey.called);
        assertEquals("El usuario recibido no coincide", user, survey.receivedUser);
    }
}



