package cn.caijiajia.fundcore.util;

import cn.caijiajia.fundcore.bo.common.FileTransferNode;

import java.util.List;

/**
 * 文件传输节点工具类
 *
 * @Author wangjingyuan
 * @Date 2019-07-17 11:45
 * @Version 1.0
 **/
public abstract class FileTransferNodeUtils {


    /**
     * 连接Node节点
     *
     * @param nodes
     * @return
     */
    public static FileTransferNode joinNodes(List<FileTransferNode> nodes) {
        // 首节点
        FileTransferNode headNode = null;
        // 尾节点
        FileTransferNode tailNode = null;
        // 遍历节点列表
        for (FileTransferNode node : nodes) {
            FileTransferNode tmpNode = tailNode;
            // 设置首节点
            if (tmpNode == null) {
                headNode = node;
            } else {
                tmpNode.setNext(node);
            }

            // 更新尾节点
            do {
                tailNode = node;
                node = node.getNext();
            } while (node != null);
        }
        return headNode;
    }
}
