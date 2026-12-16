package wr.Lab_1.Logic_Time;
import static java.lang.Math.max;

// Реализация Часов Лэмпорта
public class LamportClock implements LS{

    private int time;
    public LamportClock() {
        this.time = 0;
    }
    public LamportClock(Integer time){
        this.time=time;
    }

    @Override
    public void next() { time++; }

    @Override
    public TS getTS() {
        return new LCTS(time);
    }

    // обновление метки в алгоритме Лэмпорта
    public int updateTime(TS timestampRec) {
        Integer tsr = timestampRec.getIntTime();
        time = max(tsr,time) + 1;
        return time;
    }

}
