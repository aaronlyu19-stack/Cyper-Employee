package cn.caijiajia.channelcoreapi.constants.feature;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 特征key枚举
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/10/23
 */
@Getter
@AllArgsConstructor
public enum FeatureKey {

    /**
     * 最近一次借款成功时间
     */
    LAST_LENT_TIME("lstApiRdantLoanTime");

    private final String key;
}
