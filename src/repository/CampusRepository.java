package repository;
import java.io.Serializable;
import java.util.ArrayList;

public class CampusRepository<T> implements Serializable{

    private static final long serialVersionUID = 2882689361984173059L;

    private ArrayList<T> data = new ArrayList<>();

    public void add(T item) {
        if (item != null && !data.contains(item)) {
            data.add(item);
        }
    }

    public void remove(T item) {
        data.remove(item);
    }

    public ArrayList<T> getAll() {
        return data;
    }

    public int size() {
        return data.size();
    }

    public boolean contains(T item) {
        return data.contains(item);
    }

    public boolean update(T oldItem, T newItem) {
        int index = data.indexOf(oldItem);
        if (index == -1 || newItem == null) return false;

        data.set(index, newItem);
        return true;
    }

    public boolean isEmpty() {
        return data.isEmpty();
    }

    public void clear() {
        data.clear();
    }
}