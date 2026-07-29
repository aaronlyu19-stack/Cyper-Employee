package cn.caijiajia.channelcore.difference.tcfq.constants.card;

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
public enum BindCardBizType {
    /**
     * 绑卡
     */
    BIND_CARD,
    /**
     * 借款
     */
    LEND,
    /**
     * 还款
     */
    REPAY,
    ;

}
