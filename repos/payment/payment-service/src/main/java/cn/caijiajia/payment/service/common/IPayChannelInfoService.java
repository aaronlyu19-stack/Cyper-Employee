package cn.caijiajia.payment.service.common;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.bo.common.PayChannelBankInfo;

/**
 * 支付渠道信息服务
 */
public interface IPayChannelInfoService {

    /**
     * hb 银行信息映射为支付机构银行信息
     *
     * @param payChannelEnum
     * @param bankCode
     * @return
     */
    PayChannelBankInfo getMappingBankInfo(String bankCode, PayChannelEnum payChannelEnum);

}
