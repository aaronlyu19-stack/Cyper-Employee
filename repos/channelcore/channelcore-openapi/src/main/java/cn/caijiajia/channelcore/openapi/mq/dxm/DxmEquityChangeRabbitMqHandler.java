package cn.caijiajia.channelcore.openapi.mq.dxm;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderPayVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderRefundInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderRefundVO;
import cn.caijiajia.channelcore.entity.mqdto.EquityOrderStatusChangeRequest;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.payment.PaymentDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmBankCode;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmEquityOrderStatusResponse;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQueryPayResultResponse;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQueryRightOrderResponse;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRequest;
import cn.caijiajia.channelcore.openapi.handle.dxm.DxmQueryPrimeOrderHandler;
import cn.caijiajia.channelcore.openapi.service.dxm.DxmCallBackService;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.paymentengine.common.response.CardBinResp;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

import java.util.List;

import static cn.caijiajia.channelcore.config.constants.RouteKey.EQUITY_ORDER_STATUS_CHANGE_NOTIFY;
import static cn.caijiajia.channelcore.config.constants.RouteKey.EQUITY_PAY_STATUS_CHANGE_NOTIFY;
import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_TIME_FORMAT;

/**
 * 度小满权益结果消息
 *
 * @author wangtaotao
 */
@RabbitMqHandler(routeName = SystemConstant.DXM_ROUTENAME, routeKey = "channelcore.queue.equityOrderStatusChanged", describe = "【消息】权益结果消息")
public class DxmEquityChangeRabbitMqHandler extends AbsRabbitmqHandlerService<EquityOrderStatusChangeRequest, RabbitMqProcessResponse> {
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private EquityServiceProxy equityServiceProxy;
    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;

    @Resource
    private ILendBasicService lendBasicService;

    @Autowired
    private ConfigNotifyService configNotifyService;

    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private PaymentDelegator paymentDelegator;

    @Autowired
    private DxmQueryPrimeOrderHandler dxmQueryPrimeOrderHandler;

    @Autowired
    private DxmCallBackService dxmCallBackService;

    @Override
    public void verifyParameter(EquityOrderStatusChangeRequest request) throws BizException {
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByEquityOrderNo(request.getOrderNo());
        if (lendOrderExt == null) {
            logger.warn("未找到指定权益订单号，拒绝处理....");
            throw new BizException("未找到指定权益订单号，拒绝处理....");
        }

    }

    @Override
    public RabbitMqProcessResponse handle(EquityOrderStatusChangeRequest request) throws ServiceException {
        logger.info("度小满权益结果消息:  {}", JSON.toJSON(request));
        LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByEquityOrderNo(request.getOrderNo());
        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemConstant.DXM_ROUTENAME);
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(lendOrderExt.getSerial(),SystemConstant.DXM_ROUTENAME );
        EquityOrderInfoVO equityOrderInfoVO = equityServiceProxy.queryEquityOrderInfo(lendOrderExt,  lendOrder);
        // 获取渠道配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.DXM_ROUTENAME);
        // 解析渠道配置中的调额通知和渠道别名
        LendConfig lendConfig = channelConfigService.getLendConfig(SystemConstant.DXM_ROUTENAME);
        String equityPayStatusNotify = lendConfig.getEquityPayStatusNotify();
        String equityOpenStatusNotify = lendConfig.getEquityOpenStatusNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();
        String equityStatus = equityOrderInfoVO.getEquityStatus();
        // 构建支付/退款通知对象
        if (StringUtils.equals(equityStatus, "OPEN") || StringUtils.equals(equityStatus, "REFUND")) {
            DxmQueryPayResultResponse dxmQueryPayResultResponse = convertPayResult(equityOrderInfoVO,equityStatus);
            dxmQueryPayResultResponse.setCustomerId(lendOrder.getCuid());
            dxmQueryPayResultResponse.setInstPrimeOrderId(lendOrderExt.getChannelEquityOrderNo());
            logger.info("支付结果通知:  {}", JSON.toJSON(dxmQueryPayResultResponse));
            dxmCallBackService.notifyNoConvert(DxmRequest.builder()
                    .data(
                            DxmRequest.RequestData.builder()
                                    .reqSn(UuidUtil.uuid())
                                    .timestamp(String.valueOf(System.currentTimeMillis()))
                                    .bizMsg(dxmQueryPayResultResponse)
                                    .build()
                    )
                    .bizType("payResultNotify")
                    .build(), EQUITY_PAY_STATUS_CHANGE_NOTIFY, equityPayStatusNotify, egressAlias);
        }
        // 订单状态变更通知
        DxmQueryRightOrderResponse dxmQueryRightOrderResponse = dxmQueryPrimeOrderHandler.getDxmQueryRightOrderResponse(equityOrderInfoVO);
        List<DxmQueryRightOrderResponse.PrimeOrder> primeOrderList = dxmQueryRightOrderResponse.getPrimeOrderList();
        if (CollectionUtil.isNotEmpty(primeOrderList)) {
            DxmQueryRightOrderResponse.PrimeOrder primeOrder = primeOrderList.get(0);
            primeOrder.setCustomerId(lendOrder.getCuid());
            DxmEquityOrderStatusResponse dxmEquityOrderStatusResponse = new DxmEquityOrderStatusResponse();
            dxmEquityOrderStatusResponse.setPrimeOrder(primeOrderList.get(0));
            logger.info("订单状态变更通知:  {}", JSON.toJSON(dxmEquityOrderStatusResponse));
            // 发送通知
            dxmCallBackService.notifyNoConvert(DxmRequest.builder()
                    .data(
                            DxmRequest.RequestData.builder()
                                    .reqSn(UuidUtil.uuid())
                                    .timestamp(String.valueOf(System.currentTimeMillis()))
                                    .bizMsg(dxmEquityOrderStatusResponse.getPrimeOrder())
                                    .build()
                    )
                    .bizType("primeOrderNotify")
                    .build(), EQUITY_ORDER_STATUS_CHANGE_NOTIFY, equityOpenStatusNotify, egressAlias);
        }
        // 返回处理结果响应
        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }

    private DxmQueryPayResultResponse convertPayResult(EquityOrderInfoVO equityOrderInfo, String equityStatus){
        DxmQueryPayResultResponse dxmQueryPayResultResponse = new DxmQueryPayResultResponse();
        if (equityOrderInfo != null) {
            EquityOrderPayVO payInfo   = equityOrderInfo.getPayInfo();
            EquityOrderRefundVO refundInfo      = equityOrderInfo.getRefundInfo();
            if (payInfo != null && StringUtils.equals(equityStatus, "OPEN")) {
                dxmQueryPayResultResponse.setInstPayNo(payInfo.getTransLogId());
                dxmQueryPayResultResponse.setBizOrderType(1);
                dxmQueryPayResultResponse.setAmount(payInfo.getAmount());
                dxmQueryPayResultResponse.setProfitAmount(payInfo.getAmount());
                dxmQueryPayResultResponse.setStatus(convertStatus(payInfo.getStatus()));
                dxmQueryPayResultResponse.setPayTime(DateUtil.convert2Str(payInfo.getPayAt(), STANDARD_DATE_TIME_FORMAT));
            }
            if (refundInfo != null && StringUtils.equals(equityStatus, "REFUND") ) {
                dxmQueryPayResultResponse.setInstPayNo(refundInfo.getRefundId());
                dxmQueryPayResultResponse.setBizOrderType(2);
                dxmQueryPayResultResponse.setAmount(refundInfo.getAmount());
                dxmQueryPayResultResponse.setProfitAmount(refundInfo.getAmount());
                dxmQueryPayResultResponse.setStatus(convertStatus(refundInfo.getStatus()));
                dxmQueryPayResultResponse.setPayTime(DateUtil.convert2Str(refundInfo.getRefundAt(), STANDARD_DATE_TIME_FORMAT));
                //获取卡信息
                DxmQueryPayResultResponse.PayAccount payAccount = getPayAccount(refundInfo);
                dxmQueryPayResultResponse.setPayAccount(payAccount);
            }

        }
        return dxmQueryPayResultResponse;
    }

    private DxmQueryPayResultResponse.PayAccount getPayAccount(EquityOrderRefundVO refundInfo) {
        DxmQueryPayResultResponse.PayAccount payAccount = new DxmQueryPayResultResponse.PayAccount();
        EquityOrderRefundInfoVO cardInfo = refundInfo.getRefundInfo();
        if (cardInfo != null) {
            payAccount.setBankcard(mask(cardInfo.getCardNo()));
            payAccount.setBankName(cardInfo.getBankName());
            CardBinResp cardBin = paymentDelegator.getCardBinInfo(cardInfo.getCardNo());
            String bankCode = DxmBankCode.codeFromInnerCode(cardBin.getBankAbbr());
            payAccount.setBankcode(StringUtils.isBlank(bankCode) ? DxmBankCode.DEFAULT.getCode() : bankCode);
        }
        return payAccount;
    }

    /**
     * 转换支付/退款状态
     * @param status 状态 (SUCCESS, FAILED, UNKNOWN)
     * @return 1-支付中、2-成功、3-失败
     */
    private Integer convertStatus(String status) {
        switch (status) {
            case "SUCCESS":
                return 2;
            case "FAILED":
                return 3;
            case "UNKNOWN":
                return 1;
        }
        return 1;
    }

    /**
     * 银行卡号掩码处理
     * 仅保留前4位和后4位，中间用星号替代
     * @param cardNo 原始银行卡号
     * @return 掩码后的银行卡号
     */
    public static String mask(String cardNo) {
        if (cardNo == null || cardNo.length() < 8) {
            return cardNo;
        }
        return cardNo.substring(0, 4) + StringUtils.repeat("*", cardNo.length() - 8) + cardNo.substring(cardNo.length() - 4);
    }

}
