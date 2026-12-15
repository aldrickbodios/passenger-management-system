public class LinkedList <T> {
   private Node<T> head;
   private Node<T> tail;
   private int size;
   
   public LinkedList() {
      this.head = null;
      this.tail = null;
      this.size = 0;
   }
   
   public void insert(T data) {
      Node<T> newNode = new Node<>(data);
      if (head == null) {
         head = newNode;
         tail = newNode;
         size++;
         return;
      }
      
      tail.next = newNode;
      tail = newNode;
      size++;      
   }
   
   public void insertAt(T data, int index) {
      
      if (index < 0) {
        System.out.println("Error: Index cannot be negative.");
        return;
      }
         
      Node<T> newNode = new Node<>(data);
      
      if (index == 0) {
         newNode.next = head;
         head = newNode;
         size++;
         return;
      }
      
      Node<T> current = head;
      int currentIndex = 0;
      
      while (current != null && currentIndex < index - 1) {
         current = current.next;
         currentIndex++;
      }
      
      if (current == null) {
        System.out.println("Error: Index " + index + " is out of bounds.");
        return;
      }
         
      newNode.next = current.next;
      current.next = newNode;
      size++;
      
   }
   
   public void removeValue(T data) {
      if (head == null) {
         System.out.println("The list is empty. Value not found.");
         return;
      }
      
      if (head.data == data) {
         head = head.next;
         size--;
         return;
      }
      
      Node<T> current = head;
      
      while (current.next != null && current.next.data != data)
         current = current.next;
         
      if (current.next == null) {
         System.out.println("Value " + data + " not found in the list.");
         return;
      }
      
      current.next = current.next.next;
      size--;
   }
   
   public T removeLast() {
      if (head == null) {
         System.out.println("The list is empty. Value not found.");
         return null;
      }
      
      if (head == tail) {
           T removedValue = head.data;
           head = null;
           tail = null;
           size--;
           return removedValue;
       }

       Node<T> current = head;
       while (current.next != tail) {
           current = current.next;
       }
      
       T removedValue = tail.data;
       current.next = null;
       tail = current;
       size--;
       return removedValue;
   }
}