package cn.caijiajia.payment.service.common.card;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.bo.common.card.*;

import java.util.Map;

/**
 * 绑卡service
 *
 * @version 1.0.0
 * @date 2021/11/4
 */
public interface IBindCardService {

    /**
     * 获取支持的银行列表
     *
     * @param payChannel 支付渠道
     * @param extInfo    扩展参数
     * @return BindCardSupportBankListBo 支持的银行列表信息
     */
    BindCardSupportBanksBo getBindCardBankList(PayChannelEnum payChannel, Map<String, Object> extInfo);

    /**
     * 获取绑卡提交的交易参数
     *
     * @param payChannel            支付渠道
     * @param bindCardParamsInputBo 包含四要素的必要参数
     * @return BindCardParamsOutputBo 包含交易请求地址、入参等的提交参数
     */
    BindCardParamsOutputBo getAppSignParams(PayChannelEnum payChannel, BindCardParamsInputBo bindCardParamsInputBo);


    /**
     * 查询绑卡签约结果
     *
     * @param payChannel 支付渠道
     * @param uid        用户uid
     * @param bizSerial  业务流水号
     * @return BindCardSignResultBo 绑卡签约结果
     */
    BindCardSignResultBo getBindCardSignResult(PayChannelEnum payChannel, String uid, String bizSerial);

    /**
     * 渠道方的签约结果回调
     * @param payChannelEnum 支付渠道
     * @param callBackRequest 回调请求
     * @return 回调结果
     */
    BindCardCallBackResponse bindCardCallBack(PayChannelEnum payChannelEnum,BindCardCallBackRequest callBackRequest);


}
