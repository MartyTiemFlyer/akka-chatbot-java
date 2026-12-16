package wr.Lab_1.Logic_Time;
// Часы
public interface LS {

    // увеличивает значение логических часов
    void next();

    // возвращает текущую временную метку типа TS
    TS getTS();
}
