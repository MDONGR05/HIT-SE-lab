import java.io.*;
import java.util.*;

public class Lab1 {
    private static Graph graph = new Graph();
    private static List<String> words = new ArrayList<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        try {
            String filePath = "";
            if (args.length > 0) {
                filePath = args[0];
            } else {
                System.out.println("请输入文件路径：");
                filePath = scanner.nextLine();
            }
            
            try {
                processFile(filePath);
            } catch (IOException e) {
                System.err.println("读取文件出错：" + e.getMessage());
                return;
            }
            
            while (true) {
                System.out.println("\n--- Lab1 菜单 ---");
                System.out.println("1. 展示有向图");
                System.out.println("2. 查询桥接词");
                System.out.println("3. 生成新文本");
                System.out.println("4. 计算最短路径");
                System.out.println("5. 计算PageRank");
                System.out.println("6. 随机游走");
                System.out.println("0. 退出");
                System.out.print("请选择功能：");
                
                if (!scanner.hasNextLine()) break;
                String choice = scanner.nextLine();
                
                if ("0".equals(choice)) break;
                
                switch (choice) {
                    case "1":
                        showDirectedGraph(graph);
                        break;
                    case "2":
                        System.out.print("请输入单词1：");
                        String word1 = scanner.nextLine();
                        System.out.print("请输入单词2：");
                        String word2 = scanner.nextLine();
                        System.out.println(queryBridgeWords(word1, word2));
                        break;
                    case "3":
                        System.out.print("请输入新文本：");
                        String inputText = scanner.nextLine();
                        System.out.println(generateNewText(inputText));
                        break;
                    case "4":
                        System.out.print("请输入起点单词：");
                        String startWord = scanner.nextLine();
                        System.out.print("请输入终点单词（可选，按回车跳过）：");
                        String endWord = scanner.nextLine();
                        System.out.println(calcShortestPath(startWord, endWord));
                        break;
                    case "5":
                        showPageRank(scanner);
                        break;
                    case "6":
                        System.out.println(randomWalk(scanner));
                        break;
                    default:
                        System.out.println("无效的选择。");
                }
            }
        } finally {
            scanner.close(); 
        }
    }

    private static void processFile(String filePath) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String cleanedLine = line.replaceAll("[^a-zA-Z]", " ").toLowerCase();
                String[] tokens = cleanedLine.split("\\s+");
                for (String token : tokens) {
                    if (!token.isEmpty()) {
                        words.add(token);
                    }
                }
            }
            
            for (int i = 0; i < words.size() - 1; i++) {
                graph.addEdge(words.get(i), words.get(i + 1));
            }
        }
    }

    public static void showDirectedGraph(Graph G) {
        String dotContent = G.toDot();
        String dotFilePath = "graph.dot";
        String pngFilePath = "graph.png";
        
        try (FileWriter writer = new FileWriter(dotFilePath)) {
            writer.write(dotContent);
        } catch (IOException e) {
            System.err.println("创建 DOT 文件失败：" + e.getMessage());
            return;
        }

        System.out.println("DOT 文件已生成：" + dotFilePath);
        System.out.println("图结构 (节点 -> 邻居(权重))：");
        System.out.println(G.toString());

        try {
            ProcessBuilder pb = new ProcessBuilder("dot", "-Tpng", dotFilePath, "-o", pngFilePath);
            Process process = pb.start();
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                System.out.println("图已保存至：" + pngFilePath);
                File imgFile = new File(pngFilePath);
                if (java.awt.Desktop.isDesktopSupported()) {
                    java.awt.Desktop.getDesktop().open(imgFile);
                } else {
                    System.out.println("当前系统不支持自动打开图片，请手动查看：" + imgFile.getAbsolutePath());
                }
            } else {
                System.err.println("dot 命令执行失败。请确保已安装 Graphviz。");
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("无法运行 dot 命令：" + e.getMessage());
        }
    }

    public static String queryBridgeWords(String word1, String word2) {
        word1 = word1.toLowerCase();
        word2 = word2.toLowerCase();
        
        if (!graph.containsNode(word1) || !graph.containsNode(word2)) {
            boolean w1Missing = !graph.containsNode(word1);
            if (w1Missing && !graph.containsNode(word2)) return "图中不存在单词 \"" + word1 + "\" 和 \"" + word2 + "\"！";
            return "图中不存在单词 \"" + (w1Missing ? word1 : word2) + "\"！";
        }
        
        Set<String> bridges = new HashSet<>();
        Map<String, Integer> word1Edges = graph.getEdges(word1);
        for (String word3 : word1Edges.keySet()) {
            if (graph.getEdges(word3).containsKey(word2)) {
                bridges.add(word3);
            }
        }
        
        if (bridges.isEmpty()) return "单词 \"" + word1 + "\" 到 \"" + word2 + "\" 之间没有桥接词！";
        
        List<String> sortedBridges = new ArrayList<>(bridges);
        Collections.sort(sortedBridges);
        
        if (sortedBridges.size() == 1) return "单词 \"" + word1 + "\" 到 \"" + word2 + "\" 的桥接词是：" + sortedBridges.get(0) + "。";
        
        StringBuilder sb = new StringBuilder("单词 \"");
        sb.append(word1).append("\" 到 \"").append(word2).append("\" 的桥接词有：");
        for (int i = 0; i < sortedBridges.size(); i++) {
            sb.append(sortedBridges.get(i));
            if (i < sortedBridges.size() - 2) sb.append(", ");
            else if (i == sortedBridges.size() - 2) sb.append(" 和 ");
        }
        sb.append("。");
        return sb.toString();
    }

    public static String generateNewText(String inputText) {
        String[] parts = inputText.split("(?<=\\s)|(?=\\s)");
        List<String> result = new ArrayList<>();
        
        String lastWord = null;
        for (String part : parts) {
            String trimmed = part.trim().replaceAll("[^a-zA-Z]", "");
            if (!trimmed.isEmpty()) {
                String currentWord = trimmed.toLowerCase();
                if (lastWord != null) {
                    Set<String> bridges = new HashSet<>();
                    if (graph.containsNode(lastWord) && graph.containsNode(currentWord)) {
                        Map<String, Integer> word1Edges = graph.getEdges(lastWord);
                        for (String word3 : word1Edges.keySet()) {
                            if (graph.getEdges(word3).containsKey(currentWord)) bridges.add(word3);
                        }
                    }
                    if (!bridges.isEmpty()) {
                        List<String> bridgeList = new ArrayList<>(bridges);
                        String chosenBridge = bridgeList.get(new Random().nextInt(bridgeList.size()));
                        result.add(chosenBridge);
                        result.add(" ");
                    }
                }
                lastWord = currentWord;
            }
            result.add(part);
        }
        
        StringBuilder sb = new StringBuilder();
        for (String s : result) sb.append(s);
        return sb.toString();
    }

    public static String calcShortestPath(String word1, String word2) {
        word1 = word1.toLowerCase();
        if (!graph.containsNode(word1)) return "图中不存在起点单词 \"" + word1 + "\"！";

        if (word2 == null || word2.trim().isEmpty()) {
            Map<String, List<String>> paths = graph.dijkstra(word1);
            StringBuilder allPaths = new StringBuilder("从 \"" + word1 + "\" 出发的最短路径：\n");
            for (Map.Entry<String, List<String>> entry : paths.entrySet()) {
                allPaths.append(entry.getKey()).append(": ").append(String.join(" -> ", entry.getValue())).append("\n");
            }
            return allPaths.toString();
        }

        word2 = word2.toLowerCase();
        if (!graph.containsNode(word2)) return "图中不存在终点单词 \"" + word2 + "\"！";

        Map<String, List<String>> paths = graph.dijkstra(word1);
        List<String> path = paths.get(word2);
        if (path == null) return "不可达！";
        
        return String.join(" -> ", path);
    }

    public static void showPageRank(Scanner sc) {
        System.out.print("请输入阻尼因子 d (例如 0.85): ");
        double d;
        try {
            d = Double.parseDouble(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("输入无效，默认使用 0.85");
            d = 0.85;
        }

        Map<String, Double> prResult = graph.calcPageRank(d); 
        
        if (prResult.isEmpty()) {
            System.out.println("图为空，无法计算 PageRank！");
            return;
        }

        System.out.println("\n--- 单词 PageRank 排行 (按权重降序) ---");
        for (Map.Entry<String, Double> entry : prResult.entrySet()) {
            System.out.printf("单词: %-15s | PR值: %.5f\n", entry.getKey(), entry.getValue());
        }

        System.out.print("\n请输入要查看具体 PR 值的单词 (回车跳过): ");
        String target = sc.nextLine().toLowerCase();
        if (!target.isEmpty()) {
            if (prResult.containsKey(target)) {
                System.out.printf("单词 \"%s\" 的 PR 值为: %.5f\n", target, prResult.get(target));
            } else {
                System.out.println("图中不存在该单词。");
            }
        }
    }

    public static String randomWalk(Scanner sc) {
        Set<String> nodes = graph.getNodes();
        if (nodes.isEmpty()) return "图为空！";
        
        List<String> nodeList = new ArrayList<>(nodes);
        String current = nodeList.get(new Random().nextInt(nodeList.size()));
        
        StringBuilder result = new StringBuilder(current);
        Set<String> visitedEdges = new HashSet<>();
        
        System.out.println("随机游走开始于：" + current);
        System.out.println("按回车键继续游走，或输入 'stop' 结束。");

        while (true) {
            Map<String, Integer> edges = graph.getEdges(current);
            if (edges.isEmpty()) {
                System.out.println("当前节点没有出边。游走结束。");
                break;
            }
            
            List<String> nextList = new ArrayList<>(edges.keySet());
            String next = nextList.get(new Random().nextInt(nextList.size()));
            
            String edgeKey = current + "->" + next;
            if (visitedEdges.contains(edgeKey)) {
                result.append(" ").append(next);
                System.out.println("出现重复边：" + edgeKey + "。游走结束。");
                break;
            }
            
            visitedEdges.add(edgeKey);
            result.append(" ").append(next);
            current = next;
            System.out.println("游走到：" + current + "（输入 'stop' 结束，按回车继续）");
            
            String input = sc.nextLine();
            if (input.equalsIgnoreCase("stop")) break;
        }
        
        String output = result.toString();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("random_walk.txt"))) {
            writer.write(output);
            System.out.println("游走结果已写入 random_walk.txt");
        } catch (IOException e) {
            System.err.println("写入文件错误：" + e.getMessage());
        }
        
        return output;
    }
}