public class Stack<T> {
   private LinkedList<T> list = new LinkedList<>();
   
   public void push(T value) {
      list.insert(value);
   }
   
   public T pop() {
      return list.pop();
   }

}