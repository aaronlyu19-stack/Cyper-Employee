package cn.caijiajia.payment.service.userpay.impl;

import cn.caijiajia.payment.client.wrapper.paygw.PreUserPayPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.UserPayCloseTradeResponse;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.BizResponseCodeEnum;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.userpay.*;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.userpay.AbstractUserPayService;
import cn.caijiajia.payment.service.userpay.IUserPayRepository;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static cn.caijiajia.payment.common.enums.BizResponseCodeEnum.BIZ_SUCCESS;

/**
 * 苏商微信预支付 服务实现
 *
 * @author yude
 */
@Slf4j
@Service
public class SmbWechatPayUserPayServiceImpl extends AbstractUserPayService {

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Autowired
    private IUserPayRepository userPayRepository;

    private static final String WEIXINSMBPAY_CLOSE_TRADE = "苏商微信支付主动关单";

    @Autowired
    private ITransLogRepository transLogRepository;


    /**
     * 业务参数填充
     *
     * @param preUserPayBo preUserPayBo
     */
    @Override
    protected void fullParamPreUserPay(PreUserPayBo preUserPayBo) {

    }


    /**
     * 保存交易信息、建立event事件
     *
     * @param preUserPayBo
     * @return
     */
    @Override
    protected void preUserPayEvent(PreUserPayBo preUserPayBo) {
        PaymentTransInfo paymentTransInfo = new PaymentTransInfo();
        String orderNo = paymentSequenceService.getPaymentTransSerialNo();
        paymentTransInfo.preUserPayBo2PaymentTransInfo(preUserPayBo, orderNo, new Date());
        preUserPayBo.setOrderNo(orderNo);
        userPayRepository.preUserPayEvent(preUserPayBo.getEntityTypeEnum(), paymentTransInfo);
    }


    /**
     * 构建
     *
     * @param preUserPayBo
     * @return
     */
    @Override
    protected PreUserPayResultBo buildPreUserPayResultFromPayChannel(PreUserPayPayGwResponse preUserPayApplyGateWayResponse, PreUserPayBo preUserPayBo) {
        if (!TransResultStatus.SUCCESS.equals(preUserPayApplyGateWayResponse.getTransResultStatusEnum())) {
            return null;
        }
        updateTransLogSerial(preUserPayApplyGateWayResponse,preUserPayBo);

        Map<String, String> appRequestParamMap = new HashMap<>();
        appRequestParamMap.put("realChannel", preUserPayBo.getRealChannel().name());
        appRequestParamMap.put("h5Url",preUserPayApplyGateWayResponse.getH5Url());
        // 增加 payment 需要返回给上游的业务参数
        JSONObject extend = new JSONObject();
        // 交易类型
        extend.put("transType", TransType.USER_PAY.name());
        extend.put("bizSerial", preUserPayBo.getBizSerial());
        appRequestParamMap.put("extend", extend.toJSONString());

        PreUserPayResultBo preUserPayResultBo = new PreUserPayResultBo();
        preUserPayResultBo.setAppRequestParamMap(appRequestParamMap);
        return preUserPayResultBo;
    }


    /**
     * 关单
     * @param transLogInfo 关单请求参数
     * @return UserPayCloseTradeResultBo
     */
    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public UserPayCloseTradeResultBo closeTrade(TransLogInfo transLogInfo) {
        EntityTypeEnum entityTypeEnum = EntityTypeEnum.valueOf(transLogInfo.getEntityType());
        // 苏商微信没有提供关单接口 单独进行处理
        // 直接进行关单处理
        UserPayCloseTradeResponse userPayCloseTradeResponse = new UserPayCloseTradeResponse();
        userPayCloseTradeResponse.setThirdPartyCode(BIZ_SUCCESS.getCode());
        userPayCloseTradeResponse.setThirdPartyMessage(WEIXINSMBPAY_CLOSE_TRADE);

        if (hbTradeInfoClose(userPayCloseTradeResponse,transLogInfo,entityTypeEnum) > 0) {
            // 关单成功
            // sdk 类支付交易发送扣款结果消息
            sendSdkUserPayMessage(entityTypeEnum, transLogInfo.getBizSerial(), transLogInfo.getRealChannel());
            return UserPayCloseTradeResultBo.buildCloseTradeSuccessResult(userPayCloseTradeResponse.getThirdPartyCode(), userPayCloseTradeResponse.getThirdPartyMessage());
        }
        return UserPayCloseTradeResultBo.buildCloseTradeFailedResult(BizResponseCodeEnum.UPDATE_DATA_FAILED.getCode(), BizResponseCodeEnum.UPDATE_DATA_FAILED.getMessage(), BizResponseCodeEnum.UPDATE_DATA_FAILED.getCode(), BizResponseCodeEnum.UPDATE_DATA_FAILED.getMessage());

    }

    /**
     * 更新交易流水号
     * @param preUserPayApplyGateWayResponse 网关响应
     * @param preUserPayBo  预支付参数
     */
    public void updateTransLogSerial(PreUserPayPayGwResponse preUserPayApplyGateWayResponse, PreUserPayBo preUserPayBo){
        // 交易成功，将交易流水号落库
        TransLogInfo transLogInfo = new TransLogInfo();
        transLogInfo.setThirdPartySerial(preUserPayApplyGateWayResponse.getThirdPartySerial());
        transLogInfo.setMessage(preUserPayApplyGateWayResponse.getThirdPartyMessage());
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andBizSerialEqualTo(preUserPayBo.getBizSerial());
        transLogRepository.updateByExampleSelective(transLogInfo,transLogExample);
    }

}
