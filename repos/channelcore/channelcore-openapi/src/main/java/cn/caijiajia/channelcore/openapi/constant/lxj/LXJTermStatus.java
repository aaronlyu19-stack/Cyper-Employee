package cn.caijiajia.channelcore.openapi.constant.lxj;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 鉴权结果
 *
 * @author wuxiaoxing
 * @date 2024/7/4 17:49
 */
@Getter
@AllArgsConstructor
public enum LXJTermStatus {
    PAYING("待还款", "01"),
    OVERDUE("逾期中", "02"),
    PAYOFF("已结清", "03"),
    RETURN("已退货", "04"),
    ;
    private String desc;
    private String code;
}
