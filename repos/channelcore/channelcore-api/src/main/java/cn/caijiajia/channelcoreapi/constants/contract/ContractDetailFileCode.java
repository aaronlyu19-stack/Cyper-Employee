package cn.caijiajia.channelcoreapi.constants.contract;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;

/**
 * 协议文件处理状态
 *
 * @author liuchenglong
 * @date 2025-09-09 11:16
 */
@Getter
@AllArgsConstructor
public enum ContractDetailFileCode {

    /**
     * 初始化
     */
    INIT(0, "P", "初始化"),
    /**
     * 源文件处理中
     */
    SOURCE_PROCESS(1, "P", "源文件处理中"),
    /**
     * 目标文件处理中
     */
    TARGET_PROCESS(2, "P", "目标文件处理中"),
    /**
     * 处理成功
     */
    SUCCESS(3, "S", "成功"),

    ;

    /**
     * 顺序
     */
    private final Integer order;

    /**
     * 状态
     */
    private final String status;

    /**
     * 描述
     */
    private final String desc;

    /**
     * 获取处理中的状态
     *
     * @return 处理中的状态
     */
    public static List<ContractDetailFileCode> getProcessCodeList() {
        return Arrays.asList(INIT, SOURCE_PROCESS, TARGET_PROCESS);
    }

    /**
     * 获取处理中的状态name
     *
     * @return 处理中的状态name
     */
    public static List<String> getProcessCodeNameList() {
        return Arrays.asList(INIT.name(), SOURCE_PROCESS.name(), TARGET_PROCESS.name());
    }
}
