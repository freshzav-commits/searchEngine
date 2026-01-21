package searchengine.utils;

import java.util.Comparator;

public class ComparatorSites implements Comparator<String> {

    @Override
    public int compare(String o1, String o2) {
        String[] first = o1.split("/");
        String[] second = o2.split("/");
        int length = Math.min(first.length, second.length);

        for (int i = 0; i < length; i++) {
            if (!first[i].equals(second[i])) {
                return first[i].compareTo(second[i]);
            }
        }
        return Integer.compare(first.length, second.length);
    }
}
