package structures;

import java.util.NoSuchElementException;

public class Stack<T> {
   private static class Node<T> {
      T data;
      Node<T> next;
      
      Node(T data, Node<T> next) {
         this.data = data;
         this.next = next;
      }
   }
   
   private Node<T> top;
   private int size;
   
   public Stack() {
      this.top = null;
      this.size = 0;
   }
   
   public void push(T data) {
      if (data == null)
         throw new IllegalArgumentException("Null elements are not permitted.");
      
      top = new Node<>(data, top);
      size++;
   }
   
   public T pop() {
      if (isEmpty())
         throw new NoSuchElementException("Cannot pop from an empty stack.");
      
      T data = top.data;
      top = top.next;
      size--;
      return data;
   }
   
   public T peek() {
      if (isEmpty())
         throw new NoSuchElementException("Cannot peek into an empty stack."); 
       return top.data;
   }
   
   public int size() {
      return size;
   }
   
   public boolean isEmpty() {
      return size == 0;
   }
   
   public void clear() {
      top = null;
      size = 0;
   }
   
   @Override
   public String toString() {
      if (isEmpty())
         return "TOP -> []";
      StringBuilder sb = new StringBuilder("TOP -> [");
      Node<T> current = top;
      while (current != null) {
         sb.append(current.data);
         if (current.next != null)
            sb.append(" | ");
         current = current.next;
      }
      sb.append("]");
      return sb.toString();
   }
}