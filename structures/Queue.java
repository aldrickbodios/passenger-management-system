package structures;

import java.util.NoSuchElementException;

public class Queue<T> {
   private static class Node<T> {
      T data;
      Node<T> next;
      
      Node(T data) {
         this.data = data;
      }
   }
   
   private Node<T> front;
   private Node<T> rear;
   private int size;
   
   public Queue() {
      this.front = null;
      this.rear = null;
      this.size = 0;
   }
   
   public void enqueue(T data) {
      if (data == null)
         throw new IllegalArgumentException("Null elements are not permitted.");
      
      Node<T> newNode = new Node<>(data);
      if (isEmpty())
         front = rear = newNode;
      else {
         rear.next = newNode;
         rear = newNode;
      }
      size++;
   }
   
   public T dequeue() {
      if (isEmpty())
         throw new NoSuchElementException("Cannot dequeue from an empty queue.");
         
      T data = front.data;
      front = front.next;
      if (front == null)
         rear = null;
      size--;
      return data;
   }
   
   public T peek() {
      if (isEmpty())
         throw new NoSuchElementException("Cannot peek into an empty stack."); 
       return front.data;
   }
   
   public int size() {
      return size;
   }
   
   public boolean isEmpty() {
      return size == 0;
   }
   
   public void clear() {
      front = null;
      rear = null;
      size = 0;
   }
   
   @Override
   public String toString() {
      if (isEmpty())
         return "FRONT -> [] <- REAR";
      StringBuilder sb = new StringBuilder("FRONT -> [");
      Node<T> current = front;
      while (current != null) {
         sb.append(current.data);
         if (current.next != null)
            sb.append(" -> ");
         current = current.next;
      }
      sb.append("] <- REAR");
      return sb.toString();
   }
}