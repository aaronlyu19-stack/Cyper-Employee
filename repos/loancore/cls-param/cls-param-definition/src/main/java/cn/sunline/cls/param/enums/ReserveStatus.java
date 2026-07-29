package cn.sunline.cls.param.enums;

import com.google.common.collect.Lists;

import java.util.Arrays;
import java.util.List;

/**
 * <pre>
 * 预约状态
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/7/1
 */
public enum ReserveStatus {

    /**
     * 初始化
     */
    INIT,
    /**
     * 已同步
     */
    SYNC,
    /**
     * 已匹配
     */
    MATCH,
    /**
     * 处理成功
     */
    SUCCESS,
    /**
     * 处理失败
     */
    FAIL,
    /**
     * 已失效
     */
    INVALID,

    ;

    /**
     * 预约中状态
     *
     * @return
     */
    public static List<String> reservingStatus() {
        return Lists.newArrayList(INIT.name(), SYNC.name(), MATCH.name());
    }

    /**
     * 映射状态枚举
     *
     * @param status
     * @return
     */
    public static ReserveStatus valueFrom(String status) {
        return Arrays.stream(ReserveStatus.values())
                .filter(reserveStatus -> reserveStatus.name().equals(status))
                .findFirst()
                .orElse(null);
    }
}
