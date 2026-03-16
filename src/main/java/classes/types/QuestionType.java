package classes.types;

public enum QuestionType{
    N,  //Numerica
    CNS,    //Conjunt de númerica
    CNM,    //Conjunt de númerica mitjana
    QO,     //Qualitativa ordenada
    CQO,    //Conjunt de qualitatives ordenades
    QN,    //Qualitativa no ordenada
    CQN,   //Conjunt de qualitatives no ordenades
    S,    //String
    CS;   //Conjunt d'Strings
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

//SCQ -> {N, QO, QN, S}
//MCQ -> {CNS, CNM, CQO, CQN, CS}
//OQ -> {N, QN, S}