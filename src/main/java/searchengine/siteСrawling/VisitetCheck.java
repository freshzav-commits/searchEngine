package searchengine.siteСrawling;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class VisitetCheck {

   public Set<String> visited;


    public Set<String> visitedPath;

   public VisitetCheck(){
       this.visited = Collections.synchronizedSet(new HashSet<>());
   }

    public Set<String> getVisited() {
        return visited;
    }

    public void setVisited(Set<String> visited) {
        this.visited = visited;
    }
    public Set<String> getVisitedPath() {
        return visitedPath;
    }

    public void setVisitedPath(Set<String> visitedPath) {
        this.visitedPath = visitedPath;
    }

}
