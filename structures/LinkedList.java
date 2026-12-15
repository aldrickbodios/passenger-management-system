package structures;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class LinkedList<T> implements Iterable<T> {
   private static class Node<T> {
      T data;
      Node<T> prev;
      Node<T> next;
      
      Node(T data) {
         this.data = data;
      }
   }
   
   private Node<T> head;
   private Node<T> tail;
   private int size;
   
   public LinkedList() {
      this.head = null;
      this.tail = null;
      this.size = 0;
   }
   
   public void addFirst(T data) {
      validateNotNull(data);
      Node<T> newNode = new Node<>(data);
      
      if (isEmpty())
         head = tail = newNode;
      else {
         newNode.next = head;
         head.prev = newNode;
         head = newNode;
      }
      size++;
   }
   
   public void addLast(T data) {
      validateNotNull(data);
      Node<T> newNode = new Node<>(data);
      
      if (isEmpty())
         head = tail = newNode;
      else {
         tail.next = newNode;
         newNode.prev = tail;
         tail = newNode;
      }
      size++;
   }
   
   public void insertAt(int index, T data) {
      validateNotNull(data);
      if (index < 0 || index > size)
         throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
      
      if (index == 0) {
         addFirst(data);
         return;
      }
         
      if (index == size) {
         addLast(data);
         return;
      }
      
      Node<T> target = nodeAt(index);
      Node<T> newNode = new Node<>(data);
      
      newNode.prev = target.prev;
      newNode.next = target;
      target.prev.next = newNode;
      target.prev = newNode;
      size++;      
   }
   
   public T removeFirst() {
      if (isEmpty())
         throw new NoSuchElementException("Cannot remove from an empty list.");
         
      T removedData = head.data;
      if (size == 1)
         head = tail = null;
      else {
         head = head.next;
         head.prev = null;
      }
      size--;
      return removedData;
   }
   
   public T removeLast() {
      if (isEmpty())
         throw new NoSuchElementException("Cannot remove from an empty list.");
         
      T removedData = tail.data;
      if (size == 1)
         head = tail = null;
      else {
         tail = tail.prev;
         tail.next = null;
      }
      size--;
      return removedData;
   }
   
   public T removeAt(int index) {
      checkElementIndex(index);
      
      if (index == 0)
         return removeFirst();
      if (index == size - 1)
         return removeLast();
      
      Node<T> target = nodeAt(index);
      unlink(target);
      return target.data;
   }
   
   public boolean removeValue(T target) {
      if (target == null || isEmpty())
         return false;
         
      Node<T> current = head;
      while (current != null) {
         if (current.data.equals(target)) {
            unlink(current);
            return true;
         }
         current = current.next;
      }
      return false;
   }
   
   public T get(int index) {
      checkElementIndex(index);
      return nodeAt(index).data;
   }
   
   public T getFirst() {
      if (isEmpty())
         throw new NoSuchElementException("List is empty.");
      return head.data;
   }
   
   public T getLast() {
      if (isEmpty())
         throw new NoSuchElementException("List is empty.");
      return tail.data;
   }
   
   public int indexOf(T target) {
      if (target == null)
         return -1;
      int index = 0;
      for (Node<T> current = head; current != null; current = current.next) {
         if (current.data.equals(target))
            return index;
         index++;
      }
      return -1;
   }
   
   public boolean contains(T target) {
      return indexOf(target) != -1;
   }
   
   public int size() {
      return size;
   }
   
   public boolean isEmpty() {
      return size == 0;
   }
   
   public void clear() {
      head = null;
      tail = null;
      size = 0;
   }
   
   private Node<T> nodeAt(int index) {
      if (index < (size >> 1)) {
         Node<T> current = head;
         for (int i=0; i < index; i++)
            current = current.next;
         return current;
      } else {
         Node<T> current = tail;
         for (int i = size - 1; i > index; i--)
            current = current.prev;
         return current;
      }
   }
   
   private void unlink(Node<T> node) {
      if (node.prev == null)
         head = node.next;
      else
         node.prev.next = node.next;
      if (node.next == null)
         tail = node.prev;
      else
         node.next.prev = node.prev;
         
      node.prev = null;
      node.next = null;
      size--;
   }
   
   private void checkElementIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }
    
   private void validateNotNull(T data) {
      if (data == null)
         throw new IllegalArgumentException("Null elements are not permitted.");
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
            if (!hasNext())
               throw new NoSuchElementException();
            T data = current.data;
            current = current.next;
            return data;
         }
      };
   }
   
   @Override
   public String toString() {
      if (isEmpty())
         return "[]";
      StringBuilder sb = new StringBuilder("[");
      Node<T> current = head;
      while (current != null) {
         sb.append(current.data);
         if (current.next != null)
            sb.append(" -> ");
         current = current.next;
      }
      sb.append("]");
      return sb.toString();
   }
}