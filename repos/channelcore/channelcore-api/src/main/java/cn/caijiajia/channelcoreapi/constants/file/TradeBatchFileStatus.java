package cn.caijiajia.channelcoreapi.constants.file;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 文件批处理状态
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/4/22
 */
@Getter
@AllArgsConstructor
public enum TradeBatchFileStatus {
    /**
     * 初始化状态
     */
    INIT(0,"P","初始化状态"),

    /**
     * 源文件处理中
     */
    ORIGIN_PROCESSING(1,"P","源文件处理中"),
    
    /**
     * 目标文件处理中
     */
    GOAL_PROCESSING(2,"P","目标文件处理中"),
    
    /**
     * 处理中
     */
    P(2,"P","目标文件处理中"),
    /**
     * 处理成功
     */
    S(3,"S","处理成功"),
    /**
     * 处理失败
     */
    F(3,"F","处理失败")
    
    ;
    private final int order;
    private final String creditStatus;
    private final String message;

}
