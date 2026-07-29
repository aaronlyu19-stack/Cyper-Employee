package cn.caijiajia.channelcoreapi.integration.riskaccount;

import cn.caijiajia.channelcoreapi.domain.riskaccount.LimitRecoverBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

import java.util.List;

/**
 * <pre>
 * 调用信贷账户应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
public interface IRiskAccountDelegator extends IDelegator {

    /**
     * 额度查询
     *
     * @param uid 内部用户id
     * @param channel 渠道
     * @return List<RiskAccountLimitBO>
     */
    List<RiskAccountLimitBO> listLimitsV1(String uid, String channel);

    /**
     * 管制码查询
     *
     * @param uid 内部用户id
     * @return List<RiskAccountBlockCodeBO>
     */
    List<RiskAccountBlockCodeBO> queryBlockCodes(String uid);

    /**
     * 额度恢复
     *
     * @param limitRecoverBO 额度恢复业务对象
     */
    void limitRecover(LimitRecoverBO limitRecoverBO);

}
