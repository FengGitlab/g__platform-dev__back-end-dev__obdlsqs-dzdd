package lab.s2jh.core.util;

import com.google.common.collect.Lists;

import java.util.Collection;
import java.util.Map;

public class EmptyUtils {

    private EmptyUtils() {
    }

    public static boolean isEmpty(String str) {
        return str == null || "".equals(str.trim());
    }

    public static <K, V> boolean isEmpty(Map<K, V> map) {
        return map == null || map.isEmpty();
    }

    public static <E> boolean isEmpty(Collection<E> collection) {
        return collection == null || collection.isEmpty();
    }

    public static <T> boolean isEmpty(T[] array) {
        return isEmpty(Lists.newArrayList(array));
    }

    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }

    public static <E> boolean isNotEmpty(Collection<E> collection) {
        return !isEmpty(collection);
    }

    public static <K, V> boolean isNotEmpty(Map<K, V> map) {
        return !isEmpty(map);
    }

    public static <T> boolean isNotEmpty(T[] array) {
        return !isEmpty(array);
    }

}
