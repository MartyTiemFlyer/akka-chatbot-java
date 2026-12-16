package wr.resources;

public interface IBuffer {
	public void addElem();
	public void readElem();
    void put(int k);   // положить элемент
    int get();          // забрать элемент
}
