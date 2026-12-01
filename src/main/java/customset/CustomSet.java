package customset;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.function.Consumer;

import static java.util.Objects.requireNonNull;

/**
 * A custom implementation of the {@link Set} interface.
 * This set does not allow duplicate elements and permits null elements.
 *
 * @param <E> the type of elements maintained by this set
 * @author Benjamin Kane
 * LinkedIn - <a href="https://www.linkedin.com/in/benjamin-kane-81149482/">Benjamin Kane</a>
 * GitHub account bk10aao - <a href="https://github.com/bk10aao">bk10aao</a>
 * Repository - <a href="https://github.com/bk10aao/CustomSet">CustomSet</a>
 */
public class CustomSet<E> implements Set<E>, Cloneable, Serializable {

    private transient double LOAD_FACTOR = 0.75;

    private transient int primesIndex = 0;
    private transient int size = 0;
    private transient int setSize = primes[primesIndex];

    private transient LinkedList<E>[] set;
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Constructs an empty set with default initial capacity (17) and load factor (0.75).
     */
    public CustomSet() {
        set = new LinkedList[setSize];
    }

    /**
     * Constructs a set containing the elements of the specified collection.
     *
     * @param c the collection whose elements are to be placed into this set
     * @throws NullPointerException if the specified collection is null
     */
    public CustomSet(final Collection<? extends E> c) {
        requireNonNull(c);
        generateSet(Math.max((int) (c.size() / LOAD_FACTOR) + 1, 1));
        addAll(c);
    }

    /**
     * Constructs an empty set with the specified initial capacity and default load factor (0.75).
     *
     * @param initialCapacity the initial capacity
     * @throws IllegalArgumentException if the initial capacity is negative
     */
    public CustomSet(final int initialCapacity) {
        if(initialCapacity < 0)
            throw new IllegalArgumentException();
        generateSet(initialCapacity);
    }

    /**
     * Constructs an empty set with the specified initial capacity and load factor.
     *
     * @param initialCapacity the initial capacity
     * @param loadFactor the load factor
     * @throws IllegalArgumentException if the initial capacity is negative or the load factor is
     *         non-positive, {@code NaN}, or infinite
     */
    public CustomSet(final int initialCapacity, final double loadFactor) {
        if(initialCapacity < 0 || loadFactor <= 0 || Double.isNaN(loadFactor) || Double.isInfinite(loadFactor))
            throw new IllegalArgumentException();
        this.LOAD_FACTOR = loadFactor;
        generateSet(initialCapacity);
    }

    /**
     * Adds the specified element to this set if it is not already present.
     * If this set already contains the element, the call leaves the set unchanged
     * and returns {@code false}. This set permits null elements.
     *
     * @param item element to be added to this set
     * @return {@code true} if this set did not already contain the specified element
     */
    public boolean add(final E item) {
        int index = bucketIndex(item);
        if(contains(item, index))
            return false;
        if(set[index] == null)
            set[index] = new LinkedList<>();
        set[index].add(item);
        size++;
        if((double) size / (double) setSize > LOAD_FACTOR && primesIndex < primes.length - 1)
            expand();
        return true;
    }

    /**
     * Adds all the elements in the specified collection to this set if they're
     * not already present. If the specified collection is also a set, the
     * {@code addAll} operation effectively modifies this set so that its value
     * is the union of the two sets. Null elements are permitted.
     *
     * @param c collection containing elements to be added to this set
     * @return {@code true} if this set changed as a result of the call
     * @throws NullPointerException if the specified collection is null
     */
    public boolean addAll(final Collection<? extends E> c) {
        requireNonNull(c);
        int n = size;
        for (E e : c)
            add(e);
        return n < size;
    }

    /**
     * Removes all the elements from this set.
     * The set will be empty after this call returns.
     */
    public void clear() {
        primesIndex = 0;
        setSize = primes[primesIndex];
        size = 0;
        set = new LinkedList[setSize];
    }

    /**
     * Returns a shallow copy of this set. The elements themselves are not cloned.
     *
     * @return a shallow copy of this set
     */
    public CustomSet<E> clone() {
        return new CustomSet<>(this);
    }

    /**
     * Returns {@code true} if this set contains the specified element.
     * This set permits null elements.
     *
     * @param item element whose presence in this set is to be tested
     * @return {@code true} if this set contains the specified element
     */
    public boolean contains(final Object item) {
        int index = bucketIndex(item);
        if(set[index] == null)
            return false;
        return set[index].contains(item);
    }

    /**
     * Returns {@code true} if this set contains all the elements of the
     * specified collection. Null elements are permitted in the specified collection.
     *
     * @param c collection to be checked for containment in this set
     * @return {@code true} if this set contains all the elements of the specified collection
     * @throws NullPointerException if the specified collection is null
     */
    public boolean containsAll(final Collection<?> c) {
        requireNonNull(c);
        for (Object o : c)
            if (!contains(o))
                return false;
        return true;
    }

    /**
     * Compares the specified object with this set for equality. Returns {@code true} if the
     * specified object is also a {@link Set}, the two sets have the same size, and every member
     * of the specified set is contained in this set.
     *
     * @param o the object to be compared for equality with this set
     * @return {@code true} if the specified object is equal to this set
     */
    public boolean equals(final Object o) {
        if(o == this)
            return true;
        if(!(o instanceof Set<?> other) || other.size() != size())
            return false;
        return containsAll(other);
    }

    /**
     * Returns the hash code value for this set. The hash code of a set is
     * defined to be the sum of the hash codes of the elements in the set,
     * where the hash code of a {@code null} element is defined to be zero.
     *
     * @return the hash code value for this set
     */
    public int hashCode() {
        int sum = 0;
        for (LinkedList<E> list : set)
            if (list != null)
                for (E e : list)
                    sum += (e == null) ? 0 : e.hashCode();
        return sum;
    }

    /**
     * Returns {@code true} if this set contains no elements.
     *
     * @return {@code true} if this set contains no elements
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Returns an iterator over the elements in this set. The elements are
     * returned in no particular order.
     *
     * @return an iterator over the elements in this set
     */
    public Iterator<E> iterator() {
        return new Iterator<>() {
            private int bucketIndex = 0;
            private Iterator<E> currentIterator = null;
            private int elementsReturned = 0;

            public boolean hasNext() {
                return elementsReturned < size;
            }

            public E next() {
                if(!hasNext())
                    throw new NoSuchElementException();
                while(currentIterator == null || !currentIterator.hasNext()) {
                    while (bucketIndex < set.length && set[bucketIndex] == null)
                        bucketIndex++;
                    if(bucketIndex >= set.length)
                        throw new NoSuchElementException();
                    currentIterator = set[bucketIndex++].iterator();
                }
                elementsReturned++;
                return currentIterator.next();
            }
        };
    }

    /**
     * Removes the specified element from this set if it is present.
     * Returns {@code true} if this set contained the element. This set
     * permits null elements.
     *
     * @param item object to be removed from this set, if present
     * @return {@code true} if this set contained the specified element
     */
    public boolean remove(final Object item) {
        int index = bucketIndex(item);
        if(!contains(item, index))
            return false;
        set[index].remove(item);
        if(set[index].isEmpty())
            set[index] = null;
        size--;
        if(setSize > primes[0] && size <= setSize / 4)
            reduce();
        return true;
    }

    /**
     * Removes from this set all of its elements that are contained in the
     * specified collection. If the specified collection is also a set, this
     * operation effectively modifies this set so that its value is the
     * asymmetric set difference of the two sets. Null elements are permitted
     * in the specified collection.
     *
     * @param c collection containing elements to be removed from this set
     * @return {@code true} if this set changed as a result of the call
     * @throws NullPointerException if the specified collection is null
     */
    public boolean removeAll(final Collection<?> c) {
        requireNonNull(c);
        boolean changed = false;
        for(Object item : c)
            if(remove(item))
                changed = true;
        return changed;
    }

    /**
     * Retains only the elements in this set that are contained in the
     * specified collection. In other words, removes from this set all of
     * its elements that are not contained in the specified collection.
     * If the specified collection is also a set, this operation effectively
     * modifies this set so that its value is the intersection of the two sets.
     * Null elements are permitted in the specified collection.
     *
     * @param c collection containing elements to be retained in this set
     * @return {@code true} if this set changed as a result of the call
     * @throws NullPointerException if the specified collection is null
     */
    public boolean retainAll(final Collection<?> c) {
        requireNonNull(c);
        boolean modified = false;
        for(int i = 0; i < set.length; i++)
            if(set[i] != null)
                modified = retainBucket(c, i) || modified;
        if(setSize > primes[0] && size <= setSize / 4)
            reduce();
        return modified;
    }

    /**
     * Returns the number of elements in this set (its cardinality).
     *
     * @return the number of elements in this set (its cardinality)
     */
    public int size() {
        return size;
    }

    /**
     * Returns a {@link Spliterator} over the elements in this set.
     *
     * @return a {@code Spliterator} over the elements in this set
     */
    @Override
    public Spliterator<E> spliterator() {
        return new CustomSpliterator<>(set, 0, set.length, size);
    }

    /**
     * Returns an array containing all the elements in this set.
     * The returned array will be "safe" in that no references to it are
     * maintained by this set.
     *
     * @return an array containing all the elements in this set
     */
    public E[] toArray() {
        E[] arr = (E[]) new Object[size];
        int index = 0;
        for (LinkedList<E> list : set) {
            if (list != null)
                for (E item : list)
                    arr[index++] = item;
        }
        return arr;
    }

    /**
     * Returns an array containing all the elements in this set; the
     * runtime type of the returned array is that of the specified array.
     * If the set fits in the specified array, it is returned therein.
     * Otherwise, a new array is allocated with the runtime type of the
     * specified array and the size of this set.
     *
     * @param a the array into which the elements of this set are to be stored, if it is big enough;
     *          otherwise, a new array of the same runtime type is allocated
     * @return an array containing all the elements in this set
     * @throws ArrayStoreException if the runtime type of the specified array is not a supertype
     *         of the runtime type of every element in this set
     * @throws NullPointerException if the specified array is null
     */
    public <T> T[] toArray(final T[] a) {
        requireNonNull(a);
        T[] arrayToFill = a.length < size ? (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size) : a;
        int index = 0;
        for (LinkedList<E> list : set)
            if (list != null)
                for (E item : list)
                    arrayToFill[index++] = (T) item;
        if(a.length > size)
            arrayToFill[size] = null;
        return arrayToFill;
    }

    /**
     * Returns a string representation of this set. The string representation consists of a list of
     * the set's elements enclosed in braces ({@code "{}"}). Adjacent elements are separated by the
     * characters {@code ", "} (a comma followed by a space).
     *
     * @return a string representation of this set
     */
    public String toString() {
        if(size == 0)
            return "{}";
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (LinkedList<E> list : set)
            if (list != null)
                for (E item : list) {
                    if (!first)
                        sb.append(", ");
                    sb.append(item);
                    first = false;
                }
        return sb.append('}').toString();
    }

    private int bucketIndex(final Object item) {
        return (item == null) ? 0 : Math.floorMod(item.hashCode(), setSize);
    }

    private boolean contains(final Object item, final int index) {
        if (set[index] == null)
            return false;
        return set[index].contains(item);
    }

    private void expand() {
        setSize = primes[++primesIndex];
        LinkedList<E>[] newSet = new LinkedList[setSize];
        for (LinkedList<E> list : set)
            if (list != null)
                for (E item : list) {
                    int index = bucketIndex(item);
                    if (newSet[index] == null)
                        newSet[index] = new LinkedList<>();
                    newSet[index].add(item);
                }
        set = newSet;
    }

    private void generateSet(final int initialCapacity) {
        primesIndex = 0;
        setSize = primes[0];
        if(initialCapacity > primes[primes.length - 1]) {
            setSize = primes[primes.length - 1];
            primesIndex = primes.length - 1;
            set = new LinkedList[setSize];
            return;
        }
        for(int i = 0; i < primes.length; i++)
            if (primes[i] >= initialCapacity) {
                setSize = primes[i];
                primesIndex = i;
                break;
            }
        set = new LinkedList[setSize];
    }

    /**
     * Reconstitutes this set from a stream (that is, deserializes it).
     *
     * @param in the object input stream to read from
     * @throws IOException if an I/O error occurs while reading from the stream
     * @throws ClassNotFoundException if the class of a serialized object cannot be found
     */
    @Serial
    private void readObject(final ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        double readLoadFactor = in.readDouble();
        int readPrimesIndex = in.readInt();
        int readSetSize = in.readInt();
        int readSize = in.readInt();
        if (readLoadFactor <= 0 || Double.isNaN(readLoadFactor) || Double.isInfinite(readLoadFactor))
            throw new InvalidObjectException("Invalid load factor: " + readLoadFactor);
        if (readPrimesIndex < 0 || readPrimesIndex >= primes.length)
            throw new InvalidObjectException("Invalid primesIndex: " + readPrimesIndex);
        if (readSetSize != primes[readPrimesIndex])
            throw new InvalidObjectException("Invalid setSize: " + readSetSize);
        if (readSize < 0)
            throw new InvalidObjectException("Invalid size: " + readSize);
        this.LOAD_FACTOR = readLoadFactor;
        this.primesIndex = readPrimesIndex;
        this.setSize = readSetSize;
        this.size = 0;
        this.set = new LinkedList[this.setSize];
        for (int i = 0; i < readSize; i++) {
            E element = (E) in.readObject();
            int index = bucketIndex(element);
            if (!contains(element, index)) {
                if (this.set[index] == null)
                    this.set[index] = new LinkedList<>();
                this.set[index].add(element);
                this.size++;
            }
        }
        if (this.size != readSize)
            throw new InvalidObjectException("Duplicate elements or size mismatch during deserialization");
    }

    private void reduce() {
        primesIndex--;
        setSize = primes[primesIndex];
        LinkedList<E>[] newSet = new LinkedList[setSize];
        for (LinkedList<E> es : set)
            if (es != null)
                for (E item : es) {
                    int index = bucketIndex(item);
                    if (newSet[index] == null)
                        newSet[index] = new LinkedList<>();
                    newSet[index].add(item);
                }
        set = newSet;
    }

    private boolean retainBucket(final Collection<?> c, int index) {
        LinkedList<E> list = set[index];
        if(list.isEmpty())
            return false;
        Iterator<E> iterator = list.iterator();
        boolean modified = false;
        while(iterator.hasNext())
            if(!c.contains(iterator.next())) {
                iterator.remove();
                size--;
                modified = true;
            }
        return modified;
    }

    /**
     * Saves the state of this set to a stream (that is, serializes it).
     *
     * @param out the object output stream to write to
     * @throws IOException if an I/O error occurs while writing to the stream
     */
    @Serial
    private void writeObject(final ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        out.writeDouble(LOAD_FACTOR);
        out.writeInt(primesIndex);
        out.writeInt(setSize);
        out.writeInt(size);
        for (LinkedList<E> bucket : set)
            if (bucket != null)
                for (E element : bucket)
                    out.writeObject(element);
    }

    private static class CustomSpliterator<E> implements Spliterator<E> {
        private final LinkedList<E>[] set;
        private int bucketIndex;
        private final int fence;
        private Iterator<E> currentIterator;
        private int est;

        public CustomSpliterator(final LinkedList<E>[] set, final int origin, final int fence, final int est) {
            this.set = set;
            this.bucketIndex = origin;
            this.fence = fence;
            this.est = est;
            this.currentIterator = null;
        }

        public int characteristics() {
            return Spliterator.DISTINCT | Spliterator.SIZED;
        }

        public long estimateSize() {
            return est;
        }

        public void forEachRemaining(final Consumer<? super E> action) {
            if(action == null)
                throw new NullPointerException();
            if(currentIterator != null)
                while (currentIterator.hasNext()) {
                    if (est > 0)
                        est--;
                    action.accept(currentIterator.next());
                }
            while (bucketIndex < fence) {
                LinkedList<E> bucket = set[bucketIndex++];
                if (bucket != null)
                    for (E e : bucket) {
                        if (est > 0)
                            est--;
                        action.accept(e);
                    }
            }
        }

        public boolean tryAdvance(final Consumer<? super E> action) {
            if (action == null)
                throw new NullPointerException();
            while (currentIterator == null || !currentIterator.hasNext()) {
                if(bucketIndex >= fence)
                    return false;
                LinkedList<E> bucket = set[bucketIndex++];
                if (bucket != null && !bucket.isEmpty())
                    currentIterator = bucket.iterator();
            }
            if (est > 0)
                est--;
            action.accept(currentIterator.next());
            return true;
        }

        public Spliterator<E> trySplit() {
            if (est <= 1 || currentIterator != null)
                return null;
            int lo = bucketIndex;
            int mid = (lo + fence) >>> 1;
            if (lo >= mid)
                return null;
            int newlyEstimatedSize = est / 2;
            est -= newlyEstimatedSize;
            bucketIndex = mid;
            return new CustomSpliterator<>(set, lo, mid, newlyEstimatedSize);
        }
    }

    protected static final int[] primes = { 17, 23, 29, 37, 47, 59, 71, 89, 107, 131, 163, 197, 239, 293, 353, 431, 521,
                                            631, 761, 919, 1103, 1327, 1597, 1931, 2333, 2801, 3371, 4049, 4861, 5839, 7013, 8419, 10103, 12143, 14591,
                                            17519, 21023, 25229, 30293, 36353, 43627, 52361, 62851, 75431, 90523, 108631, 130363, 156437,
                                            187751, 225307, 270371, 324449, 389357, 467237, 560689, 672827, 807403, 968897, 1162687, 1395263,
                                            1674319, 2009191, 2411033, 2893249, 3471899, 4166287, 4999559, 5999471, 7199369, 8639231, 10367087, 12440509,
                                            14928661, 17914393 };
}