import java.util.*;

public class Graph {
    private Map<String, Map<String, Integer>> adjacencyList;

    public Graph() {
        this.adjacencyList = new HashMap<>();
    }

    public void addEdge(String source, String destination) {
        source = source.toLowerCase();
        destination = destination.toLowerCase();
        
        adjacencyList.putIfAbsent(source, new HashMap<>());
        adjacencyList.putIfAbsent(destination, new HashMap<>());
        
        Map<String, Integer> edges = adjacencyList.get(source);
        edges.put(destination, edges.getOrDefault(destination, 0) + 1);
    }

    public Set<String> getNodes() {
        return adjacencyList.keySet();
    }

    public Map<String, Integer> getEdges(String node) {
        return adjacencyList.getOrDefault(node.toLowerCase(), Collections.emptyMap());
    }

    public boolean containsNode(String node) {
        return adjacencyList.containsKey(node.toLowerCase());
    }

    public int getWeight(String source, String destination) {
        Map<String, Integer> edges = adjacencyList.get(source.toLowerCase());
        if (edges == null) return 0;
        return edges.getOrDefault(destination.toLowerCase(), 0);
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (String source : adjacencyList.keySet()) {
            sb.append(source).append(" -> ");
            Map<String, Integer> edges = adjacencyList.get(source);
            if (edges.isEmpty()) {
                sb.append("(没有出边)");
            } else {
                List<String> edgeStrings = new ArrayList<>();
                for (Map.Entry<String, Integer> entry : edges.entrySet()) {
                    edgeStrings.add(entry.getKey() + "(" + entry.getValue() + ")");
                }
                sb.append(String.join(", ", edgeStrings));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    public String toDot() {
        StringBuilder sb = new StringBuilder();
        sb.append("digraph G {\n");
        for (String source : adjacencyList.keySet()) {
            Map<String, Integer> edges = adjacencyList.get(source);
            for (Map.Entry<String, Integer> entry : edges.entrySet()) {
                sb.append("    \"").append(source).append("\" -> \"").append(entry.getKey())
                  .append("\" [label=\"").append(entry.getValue()).append("\"];\n");
            }
        }
        sb.append("}\n");
        return sb.toString();
    }

    public Map<String, List<String>> dijkstra(String startNode) {
        startNode = startNode.toLowerCase();
        Map<String, Integer> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        PriorityQueue<Node> queue = new PriorityQueue<>(Comparator.comparingInt(n -> n.distance));

        for (String node : adjacencyList.keySet()) {
            distances.put(node, Integer.MAX_VALUE);
        }
        distances.put(startNode, 0);
        queue.add(new Node(startNode, 0));

        while (!queue.isEmpty()) {
            Node current = queue.poll();
            String u = current.name;

            if (current.distance > distances.get(u)) continue;

            for (Map.Entry<String, Integer> entry : getEdges(u).entrySet()) {
                String v = entry.getKey();
                int w = entry.getValue(); 
                int newDist = distances.get(u) + w; 
                if (newDist < distances.get(v)) {
                    distances.put(v, newDist);
                    previous.put(v, u);
                    queue.add(new Node(v, newDist));
                }
            }
        }

        Map<String, List<String>> paths = new HashMap<>();
        for (String target : adjacencyList.keySet()) {
            if (target.equals(startNode) || distances.get(target) == Integer.MAX_VALUE) continue;
            List<String> path = new ArrayList<>();
            for (String at = target; at != null; at = previous.get(at)) {
                path.add(at);
            }
            Collections.reverse(path);
            paths.put(target, path);
        }
        return paths;
    }

    /**
     * 根据图片要求修改后的 PageRank 算法
     * @param d 阻尼系数 (通常为 0.85)
     */
    public Map<String, Double> calcPageRank(double d) {
        int maxIterations = 100;
        double epsilon = 0.00001;
        int N = adjacencyList.size();
        Map<String, Double> pr = new HashMap<>();
        
        if (N == 0) return pr;

        // 初始化 PR 值：每个节点设为 1/N
        for (String node : adjacencyList.keySet()) {
            pr.put(node, 1.0 / N);
        }

        for (int i = 0; i < maxIterations; i++) {
            Map<String, Double> nextPr = new HashMap<>();
            double danglingSum = 0.0;

            for (String node : adjacencyList.keySet()) {
                double currentPrValue = pr.get(node);
                Map<String, Integer> edges = adjacencyList.get(node);
                
                // 图片要求：出度为 0 的节点需要将 PR 值均分给所有节点
                if (edges == null || edges.isEmpty()) {
                    danglingSum += currentPrValue;
                } else {
                    // 计算当前节点的总出度 L(v)
                    int totalOutWeight = edges.values().stream().mapToInt(Integer::intValue).sum();
                    for (Map.Entry<String, Integer> entry : edges.entrySet()) {
                        String neighbor = entry.getKey();
                        // 按照公式分摊：d * PR(v) * (weight / L(v))
                        double transfer = d * currentPrValue * ((double) entry.getValue() / totalOutWeight);
                        nextPr.put(neighbor, nextPr.getOrDefault(neighbor, 0.0) + transfer);
                    }
                }
            }

            // 计算基础值 (1-d)/N 以及悬挂节点的分摊值
            double baseValue = (1.0 - d) / N;
            double danglingShare = (d * danglingSum) / N;
            
            double diff = 0.0;
            for (String node : adjacencyList.keySet()) {
                double newValue = baseValue + danglingShare + nextPr.getOrDefault(node, 0.0);
                diff += Math.abs(newValue - pr.get(node));
                pr.put(node, newValue);
            }
            
            if (diff < epsilon) break;
        }

        // 按 PR 值从大到小排序
        return pr.entrySet().stream()
            .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
            .collect(LinkedHashMap::new, (m, e) -> m.put(e.getKey(), e.getValue()), Map::putAll);
    }

    public static class Node {
        String name;
        int distance;
        public Node(String name, int distance) {
            this.name = name;
            this.distance = distance;
        }
    }
}