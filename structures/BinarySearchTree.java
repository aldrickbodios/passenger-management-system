package structures;

import java.util.NoSuchElementException;

public class BinarySearchTree<K extends Comparable<K>, V> {
   private static class Node<K, V> {
      K key;
      V value;
      Node<K, V> left;
      Node<K, V> right;

      Node(K key, V value) {
         this.key = key;
         this.value = value;
      }
   }
    
   private Node<K, V> root;
   private int size;
    
   public BinarySearchTree() {
      this.root = null;
      this.size = 0;
   }
   
   public void insert(K key, V value) {
      if (key == null || value == null)
         throw new IllegalArgumentException("Key and value cannot be null.");
         
      if (root == null) {
         root = new Node<>(key, value);
         size++;
         return;
      }
      
      Node<K, V> current = root;
      Node<K, V> parent = null;
      int cmp = 0;
      
      while (current != null) {
         parent = current;
         cmp = key.compareTo(current.key);
         if (cmp < 0)
            current = current.left;
         else if (cmp > 0)
            current = current.right;
         else
            throw new IllegalArgumentException("Duplicate key not permitted: " + key);
      }
      
      Node<K, V> newNode = new Node<>(key, value);
      if (cmp < 0)
         parent.left = newNode;
      else
         parent.right = newNode;
      size++;
   }
   
   public V search(K key) {
      if (key == null)
         throw new IllegalArgumentException("Search key cannot be null.");
         
      Node<K, V> current = root;
      while (current != null) {
         int cmp = key.compareTo(current.key);
         if (cmp < 0)
            current = current.left;
         else if (cmp > 0)
            current = current.right;
         else
            return current.value;
      }
      return null;
   }
   
   public boolean containsKey(K key) {
      return search(key) != null;
   }
   
   public V delete(K key) {
      if (key == null)
         throw new IllegalArgumentException("Key to delete cannot be null.");
      if (isEmpty())
         throw new NoSuchElementException("Cannot delete from an empty BST.");
         
      Node<K, V> current = root;
      Node<K, V> parent = null;
      
      while (current != null) {
         int cmp = key.compareTo(current.key);
         if (cmp == 0)
            break;
         parent = current;
         current = (cmp < 0) ? current.left : current.right;
      }
      
      if (current == null)
         throw new NoSuchElementException("Key not found in BST: " + key);
         
      V removedValue = current.value;
      
      if (current.left == null || current.right == null) {
         Node<K, V> replacement = (current.left != null) ? current.left : current.right;
         if (parent == null)
            root = replacement;
         else if (parent.left == current)
            parent.left = replacement;
         else
            parent.right = replacement;
      } else {
         Node<K, V> successorParent = current;
         Node<K, V> successor = current.right;

         while (successor.left != null) {
            successorParent = successor;
            successor = successor.left;
         }

         current.key = successor.key;
         current.value = successor.value;

         if (successorParent == current)
             successorParent.right = successor.right;
         else
             successorParent.left = successor.right;
      }
      size--;
      return removedValue;
   }
   
   public V findMin() {
      if (isEmpty())
         throw new NoSuchElementException("BST is empty.");
         
      Node<K, V> current = root;
      while (current.left != null)
         current = current.left;
      return current.value;
   }
   
   public V findMax() {
      if (isEmpty())
         throw new NoSuchElementException("BST is empty.");
         
      Node<K, V> current = root;
      while (current.right != null)
         current = current.right;
      return current.value;
   }
   
   public LinkedList<V> inOrderValues() {
      LinkedList<V> result = new LinkedList<>();
      inOrderHelper(root, result);
      return result;
   }
   
   private void inOrderHelper(Node<K, V> node, LinkedList<V> result) {
      if (node == null)
         return;
      
      inOrderHelper(node.left, result);
      result.addLast(node.value);
      inOrderHelper(node.right, result);   
   }
   
   public int size() {
      return size;
   }
   
   public boolean isEmpty() {
      return size == 0;
   }
   
   public void clear() {
      root = null;
      size = 0;
   }
   
   @Override
   public String toString() {
      if (isEmpty()) 
         return "BST {}";
            
      StringBuilder sb = new StringBuilder("BST {");
      buildInOrderString(root, sb);
      if (sb.length() > 5)
         sb.setLength(sb.length() - 2); // Remove trailing ", "
      sb.append("}");
      return sb.toString();
    }

   private void buildInOrderString(Node<K, V> node, StringBuilder sb) {
      if (node == null)
         return;
         
      buildInOrderString(node.left, sb);
      sb.append(node.key).append("=").append(node.value).append(", ");
      buildInOrderString(node.right, sb);
   }
}