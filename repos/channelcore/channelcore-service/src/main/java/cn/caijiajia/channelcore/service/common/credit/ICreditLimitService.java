package cn.caijiajia.channelcore.service.common.credit;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.service.Credit;

/**
 * 额度查询 服务
 *
 * @author xyq
 * @date 20220411
 */
public interface ICreditLimitService extends Credit {
    /**
     * 授信额度查询
     *
     * @param uid     用户id
     * @param channel 渠道
     * @return 额度查询结果
     */
    CreditLimitResponse creditLimitQuery(String uid, String channel);

    /**
     * 授信额度查询-使用新流程代码
     *
     * @param uid     用户id
     * @param channel 渠道
     * @return 额度查询结果
     */
    CreditLimitResponse creditLimitQueryV2(String uid, String channel);

}
