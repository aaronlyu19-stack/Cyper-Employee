package cn.caijiajia.payment.repository.manager.master;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;

import javax.validation.Valid;

/**
 * 绑卡相关的数据操作
 *
 * @version 1.0.0
 * @date 2021/11/24
 */
public interface IBindCardRepository {
    /**
     * 协议签约初始化
     *
     * @param cardValidationItem 验卡四要素信息
     * @param thirdPartyChannel  支付渠道
     * @param channelList        实际支付渠道列表
     * @return 签约记录id
     */
    Long initSignContract(@Valid CardValidationRequestForm cardValidationItem, String thirdPartyChannel, String channelList);

    /**
     * 更改签约记录
     * @param paymentTransInfo 签约记录
     * @param transResultStatus 签约状态
     * @return 更新记录行数
     */
    int updateSignContract(PaymentTransInfo paymentTransInfo,TransResultStatus transResultStatus);
}
