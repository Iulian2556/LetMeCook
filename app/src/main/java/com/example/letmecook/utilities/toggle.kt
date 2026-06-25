package com.example.letmecook.utilities

import java.util.SortedSet

fun <T : Comparable<T>> Iterable<T>.toggle(item: T): SortedSet<T> {
    return this.toSortedSet().apply {
        // NOTE: the add returns true if item was added, returns false if the item is already in the set
        if (!add(item)) {
            remove(item)
        }
    }
}
