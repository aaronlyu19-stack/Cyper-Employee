package cn.caijiajia.channelcore.difference.tckj.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * <pre>
 * 业务类型
 * 用来区分用户在哪个业务阶段确认验证码
 * 1：绑卡；2：借款；3：还款
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum BindCardBizType {
    /**
     * 绑卡
     */
    BIND_CARD(1),
    /**
     * 借款
     */
    LEND(2),
    /**
     * 还款
     */
    REPAY(3),
    ;
    private final Integer code;

}
