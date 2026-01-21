package searchengine.siteСrawling;

import java.util.Objects;
import java.util.Set;

public class Node {

    private Node prevElement;

    private String element;

    private Set<Node> children;

    private String firstUrl;
    private String fullUrl;


    public Node() {
    }

    public Node(String element) {
        this.element = element;
    }
    public Node(Node prevElement, String element){
        this.prevElement = prevElement;
        this.element = element;
    }

    public Node(String element, Set<Node> children) {
        this.element = element;
        this.children = children;
    }

    public Node(Node prevElement, String element, Set<Node> children) {
        this.prevElement = prevElement;
        this.element = element;
        this.children = children;
    }

    public Node getPrevElement() {
        return prevElement;
    }

    public void setPrevElement(Node prevElement) {
        this.prevElement = prevElement;
    }

    public String getElement() {
        return element;
    }

    public void setElement(String element) {
        this.element = element;
    }

    public Set<Node> getChildren() {
        return children;
    }

    public void setChildren(Set<Node> children) {
        this.children = children;
    }

    public String getFirstUrl() {
        return firstUrl;
    }

    public void setFirstUrl(String firstUrl) {
        this.firstUrl = firstUrl;
    }

    public String getFullUrl() {
        return fullUrl;
    }

    public void setFullUrl(String fullUrl) {
        this.fullUrl = fullUrl;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Node node)) return false;
        return Objects.equals(element, node.element);
    }

    @Override
    public int hashCode() {
        return Objects.hash(element);
    }

    @Override
    public String toString() {
        String el = element;
//        if (prevElement != null){
//            el = prevElement  + element;
//        }

//        StringBuilder sb = new StringBuilder();
//        buildTreeString(sb, "", true);
        return el;
    }

    private void buildTreeString(StringBuilder sb, String prefix, boolean isTail) {
        sb.append(prefix)
                .append(isTail ? "└── " : "├── ")
                .append(element)
                .append("\n");

        if (children != null && !children.isEmpty()) {
            int i = 0;
            int size = children.size();
            for (Node child : children) {
                boolean childIsTail = i == size - 1;
                child.buildTreeString(sb,
                        prefix + (isTail ? "\t" : "│\t"),
                        childIsTail);
                i++;
            }
        }
    }
}
