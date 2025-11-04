import java.util.Iterator;
import java.util.NoSuchElementException;
import java.io.*;

class Node<T> {
    T data;
    Node<T> next;

    public Node(T data) {
        this.data = data;
        this.next = null;
    }
}

class LinkedList<T> implements Iterable<T> {
    private Node<T> head;
    private int size = 0;

    public void add(T value) {
        Node<T> newNode = new Node<>(value);
        if (head == null) {
            head = newNode;
        } else {
            Node<T> current = head;
            while (current.next != null)
                current = current.next;
            current.next = newNode;
        }
        size++;
    }

    public int size() {
        return size;
    }

    public T get(int i) {
        if (i <= 0 || i > size)
            throw new IndexOutOfBoundsException("Índice inválido: " + i);
        Node<T> current = head;
        for (int pos = 1; pos < i; pos++) {
            current = current.next;
        }
        return current.data;
    }

    protected Node<T> getHead() {
        return head;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Node<T> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public T next() {
                if (!hasNext()) throw new NoSuchElementException();
                T value = current.data;
                current = current.next;
                return value;
            }
        };
    }
}

class Queue<T extends Serializable> implements Iterable<T> {
    private LinkedList<T> list = new LinkedList<>();

    public void enqueue(T value) {
        list.add(value);
    }

    public T dequeue() {
        if (isEmpty()) throw new NoSuchElementException("Fila vazia");
        T value = list.get(1);
        removeFirst();
        return value;
    }

    private void removeFirst() {
        try {
            java.lang.reflect.Field headField = list.getClass().getDeclaredField("head");
            headField.setAccessible(true);
            Node<T> head = (Node<T>) headField.get(list);
            if (head != null) {
                headField.set(list, head.next);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao remover primeiro elemento", e);
        }
    }

    public boolean isEmpty() {
        return list.size() == 0;
    }

    public int size() {
        return list.size();
    }

    public T peek() {
        if (isEmpty()) throw new NoSuchElementException("Fila vazia");
        T first = list.get(1);
        return deepCopy(first);
    }

    @SuppressWarnings("unchecked")
    private T deepCopy(T obj) {
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(bos);
            oos.writeObject(obj);
            oos.flush();
            ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()));
            return (T) ois.readObject();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao fazer deepcopy", e);
        }
    }

    @Override
    public Iterator<T> iterator() {
        return list.iterator();
    }
}

public class Main {
    public static void main(String[] args) {
        Queue<String> fila = new Queue<>();

        fila.enqueue("A");
        fila.enqueue("B");
        fila.enqueue("C");

        System.out.println("Primeiro elemento (peek): " + fila.peek());
        System.out.println("Tamanho da fila: " + fila.size());

        System.out.println("Elementos da fila (usando iterador):");
        for (String item : fila) {
            System.out.println(item);
        }

        fila.dequeue();
        System.out.println("Após remover, primeiro elemento: " + fila.peek());
    }
}
