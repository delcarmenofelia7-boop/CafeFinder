package com.coffeefinder.backend;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Binary Search Tree of cafes, keyed by lowercase name.
 * BST rule: Left < Parent < Right.
 */
public class CafeBST {

    private static class Node {
        String key;     // lowercase name
        Cafe cafe;
        Node left, right;

        Node(String key, Cafe cafe) {
            this.key = key;
            this.cafe = cafe;
        }
    }

    private Node root;
    private int size = 0;

    public int size() {
        return size;
    }

    // ---------- INSERT ----------
    public void insert(Cafe cafe) {
        root = insert(root, cafe.name.toLowerCase(), cafe);
    }

    private Node insert(Node node, String key, Cafe cafe) {
        if (node == null) {
            size++;
            return new Node(key, cafe);
        }
        int cmp = key.compareTo(node.key);
        if (cmp < 0) node.left = insert(node.left, key, cafe);
        else if (cmp > 0) node.right = insert(node.right, key, cafe);
        else node.cafe = cafe; // same name: replace
        return node;
    }

    // ---------- SEARCH (exact name) ----------
    public Cafe search(String name) {
        Node cur = root;
        String key = name.toLowerCase();
        while (cur != null) {
            int cmp = key.compareTo(cur.key);
            if (cmp == 0) return cur.cafe;
            cur = (cmp < 0) ? cur.left : cur.right;
        }
        return null;
    }

    // ---------- PREFIX SEARCH ----------
    // Returns all cafes whose name starts with the prefix, in alphabetical order.
    public List<Cafe> searchByPrefix(String prefix) {
        List<Cafe> results = new ArrayList<>();
        collectPrefix(root, prefix.toLowerCase(), results);
        return results;
    }

    private void collectPrefix(Node node, String prefix, List<Cafe> out) {
        if (node == null) return;
        if (node.key.compareTo(prefix) > 0) collectPrefix(node.left, prefix, out);
        if (node.key.startsWith(prefix)) out.add(node.cafe);
        if (node.key.compareTo(prefix) < 0 || node.key.startsWith(prefix)) {
            collectPrefix(node.right, prefix, out);
        }
    }

    // ---------- INORDER TRAVERSAL (alphabetical) ----------
    public List<Cafe> inorder() {
        List<Cafe> out = new ArrayList<>();
        inorder(root, out);
        return out;
    }

    private void inorder(Node node, List<Cafe> out) {
        if (node == null) return;
        inorder(node.left, out);
        out.add(node.cafe);
        inorder(node.right, out);
    }

    // ---------- HEIGHT (to show balance in your report) ----------
    public int height() {
        return height(root);
    }

    private int height(Node node) {
        if (node == null) return 0;
        return 1 + Math.max(height(node.left), height(node.right));
    }

    // ---------- BUILD A BALANCED TREE ----------
    // findAll() often returns rows ordered by primary key (the name), and inserting
    // sorted data makes a skewed tree with O(n) operations. To avoid that, sort
    // first, then insert the middle item before the halves.
    public static CafeBST buildBalanced(List<Cafe> cafes) {
        List<Cafe> sorted = new ArrayList<>(cafes);
        sorted.sort(Comparator.comparing(c -> c.name.toLowerCase()));
        CafeBST tree = new CafeBST();
        tree.insertMiddleFirst(sorted, 0, sorted.size() - 1);
        return tree;
    }

    private void insertMiddleFirst(List<Cafe> sorted, int low, int high) {
        if (low > high) return;
        int mid = (low + high) / 2;
        insert(sorted.get(mid));
        insertMiddleFirst(sorted, low, mid - 1);
        insertMiddleFirst(sorted, mid + 1, high);
    }
}