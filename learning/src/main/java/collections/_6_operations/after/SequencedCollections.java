package collections._6_operations.after;

import java.util.*;

public class SequencedCollections
{
    public static void main(String[] args)
    {
        List<Integer> list = List.of(1, 2, 3);
        SortedSet<Integer> set = new TreeSet<>(list);
        Deque<Integer> queue = new ArrayDeque<>(list);
        LinkedHashSet<Integer> hashSet = new LinkedHashSet<>(list);

        // (0) Show how iterators and streams provide consistent sequenced access to
        // collections for iteration.
        for (var x : list) {
            System.out.println(x);
        }
        set.forEach(System.out::println);

        // (1) Get the first element from a List, Set, SortedSet, LinkedHashSet and Deque
        System.out.println(list.get(0));
        System.out.println(set.first());
        System.out.println(queue.getFirst());
        System.out.println(hashSet.iterator().next());

        // (2) Get the last element from a List, Set, SortedSet, LinkedHashSet and Deque
        System.out.println(list.get(list.size() - 1));
        System.out.println(set.last());
        System.out.println(queue.getLast());
        System.out.println(new ArrayList<>(hashSet).get(hashSet.size() - 1));

        // (3) Get the first element in a Java-version-compatible way.
        System.out.println(list.get(0));
        System.out.println(set.first());
        System.out.println(queue.getFirst());
        System.out.println(hashSet.iterator().next());

        // (4) Get the last element in a Java-version-compatible way.
        System.out.println(list.get(list.size() - 1));
        System.out.println(set.last());
        System.out.println(queue.getLast());
        System.out.println(new ArrayList<>(hashSet).get(hashSet.size() - 1));

        // (5) Reverse iteration without List.reversed().
        for (int i = list.size() - 1; i >= 0; i--) {
            System.out.println(list.get(i));
        }
    }
}
