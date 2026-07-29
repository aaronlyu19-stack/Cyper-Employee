package cn.caijiajia.lendengine.common.preloan;

import lombok.Getter;
import org.apache.commons.lang.StringUtils;

/**
 * 预借款流程状态
 *
 * @author: 郭永康
 * @date 2024-04-15 15:48
 */
public enum PreLoanStatus {

    LEND_FAILED("预借款失败"),
    LEND_SUCCESS("预借款成功"),
    INIT("初始化"),
    PROCESSING("处理中");

    @Getter
    private String caption;

    PreLoanStatus(String caption) {
        this.caption = caption;
    }

    /**
     * 判断给定的状态是否为进行中状态
     *
     * @param status 表示某个任务或过程的状态，是一个字符串。
     * @return 返回一个布尔值，如果状态是"进行中"，即INIT或PROCESSING，则返回true；否则返回false。
     */
    public static boolean isUnderWay(String status) {
        // 首先检查状态字符串是否为空
        if (StringUtils.isEmpty(status)) {
            return false;
        }
        // 判断状态是否等于"初始化"或"处理中"
        return status.equals(INIT.name()) || status.equals(PROCESSING.name());
    }
}
