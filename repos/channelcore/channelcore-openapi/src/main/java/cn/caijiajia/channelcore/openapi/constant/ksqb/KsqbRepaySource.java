package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 还款来源
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbRepaySource {
    WITHHOLD("被动代扣"),
    ACTIVE("主动还款"),
    OFFLINE("线下还款"),

    ;

    private String desc;

}
