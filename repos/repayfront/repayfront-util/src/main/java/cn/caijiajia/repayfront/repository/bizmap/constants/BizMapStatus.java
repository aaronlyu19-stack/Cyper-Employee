package cn.caijiajia.repayfront.repository.bizmap.constants;

import lombok.Getter;

/**
 * 白名单状态枚举
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Getter
public enum BizMapStatus {
    /**
     * 生效中
     */
    ACTIVE("ACTIVE", "生效中"),

    /**
     * 已失效
     */
    EXPIRED("EXPIRED", "已失效");

    private final String code;

    private final String desc;

    BizMapStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

}