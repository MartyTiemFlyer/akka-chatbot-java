package wr.Lab_1.Logic_Time;

// Реализация Временной метки
public class LCTS implements TS {

    private final Integer timePoint;
    public LCTS(Integer timePoint) {
        this.timePoint = timePoint;
    }

    @Override
    public String print() {
        return "[" + timePoint + "]";
    }

    // возвращает числовое значение временной метки
    @Override
    public Integer getIntTime() {
        return timePoint;
    }

}
