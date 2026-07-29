package cn.caijiajia.lendengine.lendapply.service.middleware.exception.parser.httpclientexception;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * @author limingliang
 */
public class HttpClientExceptionSpecialApiDetector {

    private static Node specialServiceNode;

    static {
        List<String> specialServiceList = Lists.newArrayList(
                "/riskaccountengine/cancelDeductAvailableLimit",
                "/riskaccountengine/confirmDeductAvailableLimit",
                "card/cards/"
        );
        specialServiceNode = initNode(specialServiceList);
    }

    private HttpClientExceptionSpecialApiDetector() {
    }

    public static String detect(List<String> rawServiceApiPathList) {
        List<String> resList = Lists.newArrayList();
        pathDetect(resList, specialServiceNode, rawServiceApiPathList, 0);
        if (resList.isEmpty()) {
            return null;
        }
        return String.join("|", resList);
    }

    /**
     * 数的深度优先搜索，递归方法
     */
    private static void pathDetect(List<String> resList, Node node, List<String> rawServiceApiPathList, int level) {
        int size = CollectionUtils.size(rawServiceApiPathList);
        if (node.isEnd()) {
            return;
        }
        if (level >= size) {
            resList.clear();
            return;
        }
        String path = rawServiceApiPathList.get(level);
        resList.add(path);
        node = node.fetchNodeMap().get(path);
        if (node == null) {
            resList.clear();
            return;
        }
        pathDetect(resList, node, rawServiceApiPathList, level + 1);
    }

    private static Node initNode(List<String> specialServiceList) {
        Node res = new Node();
        for (String api : specialServiceList) {
            Iterator<String> iterator = Arrays.stream(StringUtils.split(api, "/")).filter(StringUtils::isNotBlank).iterator();
            initNode(res, iterator);
        }
        return res;
    }

    private static void initNode(Node node, Iterator<String> iterator) {
        if (!iterator.hasNext()) {
            node.setEnd(true);
            node.setNodeMap(null);
            return;
        }
        if (node.isEnd()) {
            return;
        }

        String path = iterator.next();
        Node next = calcNextNode(node, path);

        initNode(next, iterator);
    }

    private static Node calcNextNode(Node node, String path) {
        Node next = node.fetchNodeMap().get(path);
        if (next == null) {
            next = new Node();
            next.setVal(path);
            node.fetchNodeMap().put(path, next);
        }
        return next;
    }

    @Data
    private static class Node {

        private String val;

        private Map<String, Node> nodeMap;

        private boolean end;

        public Map<String, Node> fetchNodeMap() {
            if (nodeMap == null) {
                nodeMap = Maps.newHashMap();
            }
            return nodeMap;
        }
    }
}
