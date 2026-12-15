package structures;

import java.util.NoSuchElementException;

public class MinHeap<T extends Comparable<T>> {
   private static final int DEFAULT_CAPACITY = 16;
   
   private Object[] heap;
   private int size;
   
   public MinHeap() {
      this(DEFAULT_CAPACITY);
   }
   
   public MinHeap(int initialCapacity) {
      if (initialCapacity < 1)
          throw new IllegalArgumentException("Initial capacity must be at least 1.");
      this.heap = new Object[initialCapacity];
      this.size = 0;
   }
   
   public MinHeap(T[] items) {
      if (items == null)
          throw new IllegalArgumentException("Input array cannot be null.");
      int capacity = Math.max(DEFAULT_CAPACITY, items.length);
      this.heap = new Object[capacity];
      this.size = items.length;
      
      for (int i = 0; i < items.length; i++) {
         if (items[i] == null)
            throw new IllegalArgumentException("Heap elements cannot be null.");
         this.heap[i] = items[i];
      }
      
      for (int i = (size / 2) - 1; i >= 0; i--)
         siftDown(i);
   }
   
   public void insert(T item) {
      if (item == null)
          throw new IllegalArgumentException("Null elements are not permitted.");
      ensureCapacity();
      heap[size] = item;
      siftUp(size);
      size++;
   }
   
   public T extractMin() {
      if (isEmpty())
         throw new NoSuchElementException("Cannot extract from an empty heap.");
      T min = elementAt(0);
      size--;
      if (size > 0) {
         heap[0] = heap[size];
         heap[size] = null;
         siftDown(0);
      } else 
         heap[0] = null;
      return min;
   }
   
   public T peekMin() {
      if (isEmpty())
         throw new NoSuchElementException("Cannot peek into an empty heap.");
      return elementAt(0);
   }
   
   public int size() {
      return size;
   }
   
   public boolean isEmpty() {
      return size == 0;
   }
   
   public void clear() {
      for (int i=0; i<size; i++)
         heap[i] = null;
      size = 0;
   }
   
   private void siftUp(int index) {
      T target = elementAt(index);
      while (index > 0) {
         int parentIndex = (index - 1) >>> 1;
         T parent = elementAt(parentIndex);
         if (target.compareTo(parent) >= 0)
            break;
            
         heap[index] = parent;
         index = parentIndex;
      }
      heap[index] = target;
   }
   
   private void siftDown(int index) {
      T target = elementAt(index);
      int half = size >>> 1;
      
      while (index < half) {
         int leftChildIndex = (index << 1) + 1;
         int rightChildIndex = leftChildIndex + 1;
         
         int smallestChildIndex = leftChildIndex;
         T smallestChild = elementAt(leftChildIndex);
         
         if (rightChildIndex < size) {
            T rightChild = elementAt(rightChildIndex);
            if (rightChild.compareTo(smallestChild) < 0) {
               smallestChildIndex = rightChildIndex;
               smallestChild = rightChild;
            }
         }
         
         if (target.compareTo(smallestChild) <= 0)
            break;
            
         heap[index] = smallestChild;
         index = smallestChildIndex;
      }
      heap[index] = target;
   }
   
   private void ensureCapacity() {
      if (size == heap.length) {
         int newCapacity = heap.length << 1;
         Object[] newHeap = new Object[newCapacity];
         System.arraycopy(heap, 0, newHeap, 0, size);
         heap = newHeap;
      }
   }
   
   @SuppressWarnings("unchecked")
   private T elementAt(int index) {
      return (T) heap[index];
   }
   
   @Override
   public String toString() {
      if (isEmpty())
         return "MIN-HEAP []";
      
      StringBuilder sb = new StringBuilder("MIN-HEAP [");
      for (int i=0; i<size; i++) {
         sb.append(heap[i]);
         if (i < size - 1)
            sb.append(", ");
      }
      sb.append("]");
      return sb.toString();
   }
}