package org.example;

import java.util.concurrent.atomic.AtomicIntegerArray;

/**
 *
 * @author eduardoescobar
 */
public class UnionFind {
    private final AtomicIntegerArray parent;
    private final AtomicIntegerArray rank;
    private final Object[] locks;
    private final int numSets;

    public UnionFind(int numSets) {
        this.numSets = numSets;
        this.parent = new AtomicIntegerArray(numSets);
        this.rank = new AtomicIntegerArray(numSets);
        this.locks = new Object[numSets];

        for (int i = 0; i < numSets; i++) {
            parent.set(i, i);
            rank.set(i, 0);
            locks[i] = new Object();
        }
    }// End of - Constructor

    public boolean union(int item1, int item2) {
        while (true) {
            // representative element = root element
            int root1 = find(item1);
            int root2 = find(item2);

            if (root1 == root2) {
                // if true, means that the items are already in the same set
                // therefore, don't union
                return false;
            }

            int firstLock = Math.min(root1, root2);
            int secondLock = Math.max(root1, root2);
            // this is to acquire locks in ascending order
            // why ascending order? bc if one thread locked 5 then 2 and another locked 2 then 5, could create deadlock

            synchronized (locks[firstLock]) { // locks the first lock (the "lowest" root element out of item1 / item 2)
                synchronized (locks[secondLock]) { // locks the second lock (the "highest" root element out of item 1 / item 2)
                    if (parent.get(root1) != root1 || parent.get(root2) != root2) {
                        // we do this since there's a time difference
                        // from when we did "find(item1) and find(item2)" and "the time
                        // we locked the two root objects"
                        // therefore we check that the roots/representatives of item1/item2 are still roots
                        continue;
                    }

                    int rank1 = rank.get(root1);
                    int rank2 = rank.get(root2);

                    if (rank1 < rank2) {
                        parent.set(root1, root2);
                    } else if (rank1 > rank2) {
                        parent.set(root2, root1);
                    } else {
                        parent.set(root2, root1);
                        rank.incrementAndGet(root1);
                        // rank only increments when the trees have equal ranks
                    }

                    return true;
                }
            }
        }
    }// End of - union method

    public int find(int target) {
        int current = target;
        while (current != parent.get(current)) {
            current = parent.get(current);
            //keeps following parent pointers upward until it reaches an element that is its own parent.
            //if an element is its own parent then that element is the root
        }
        return current;
    }// End of - find method

    public boolean isSameSet(int item1, int item2) {
        return find(item1) == find(item2);
    }// End of - isSameSet

    public int[] createComponentArray() {
        int[] components = new int[numSets];

        for (int i = 0; i < numSets; i++) {
            components[i] = find(i);
        }

        return components;
    }// End of - createComponentArray method

}
