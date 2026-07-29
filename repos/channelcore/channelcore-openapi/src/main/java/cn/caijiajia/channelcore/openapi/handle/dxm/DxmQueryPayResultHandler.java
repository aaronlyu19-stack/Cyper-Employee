package cn.caijiajia.channelcore.openapi.handle.dxm;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.defaults.handle.lend.LendQueryV2HandlerService;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderPayVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderRefundInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderRefundVO;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.payment.PaymentDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmBankCode;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQueryPayResultRequest;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmQueryPayResultResponse;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.paymentengine.common.response.CardBinResp;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;

import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_TIME_FORMAT;

/**
 * @author lianting
 * @date 2025/0715 16:50
 */
@RestFulHandler(name = "dxmQueryPayResult", describe = "【接口】度小满权益订单查询支付/退款结果接口")
public class DxmQueryPayResultHandler extends AbsRestFulHandlerService<DxmQueryPayResultRequest, DxmQueryPayResultResponse> {
    @Autowired
    private LendQueryV2HandlerService lendQueryV2HandlerService;

    @Autowired
    private PaymentDelegator paymentDelegator;

    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public void verifyParameter(DxmQueryPayResultRequest dxmQueryPayResultRequest) throws BizException {
        LendQueryRequest lendQueryRequest = new LendQueryRequest();
        lendQueryRequest.setUserId(dxmQueryPayResultRequest.getUserId());
        lendQueryRequest.setChannelEquityOrderNo(dxmQueryPayResultRequest.getInstPrimeOrderId());
        lendQueryV2HandlerService.verifyParameter(lendQueryRequest);
    }

    @Override
    public DxmQueryPayResultResponse handle(DxmQueryPayResultRequest request) throws ServiceException {

        LendOrderExt lendOrderExt = lendBasicService.queryExtByChannelEquityOrderNoAndChannel(request.getInstPrimeOrderId(), HttpReqContextLocal.getChannel());
        if (lendOrderExt == null) {
            throw new BizException("订单不存在");
        }
        LendQueryRequest lendQueryRequest = new LendQueryRequest();
        lendQueryRequest.setUserId(request.getUserId());
        lendQueryRequest.setThirdOrderNo(lendOrderExt.getSerial());
        lendQueryRequest.setChannelEquityOrderNo(request.getInstPrimeOrderId());
        LendQueryResponse lendQueryResponse = lendQueryV2HandlerService.handle(lendQueryRequest);
        EquityOrderInfoVO equityOrderInfo = lendQueryResponse.getEquityOrderInfo();
        DxmQueryPayResultResponse dxmQueryPayResultResponse = new DxmQueryPayResultResponse();
        dxmQueryPayResultResponse.setInstPrimeOrderId(lendOrderExt.getChannelEquityOrderNo());
        dxmQueryPayResultResponse.setCustomerId(lendQueryResponse.getUserId());
        String instPayNo  = request.getInstPayNo();
        if (equityOrderInfo != null && StringUtils.isNotBlank(instPayNo)) {
            EquityOrderPayVO equityOrderPayVO   = equityOrderInfo.getPayInfo();
            EquityOrderRefundVO refundInfo      = equityOrderInfo.getRefundInfo();
            if (equityOrderPayVO != null  && instPayNo.equals(equityOrderPayVO.getTransLogId())) {
                //获取支付流水号，判断请求参数流水号与支付流水号一致，则为支付成功
                dxmQueryPayResultResponse.setInstPayNo(equityOrderPayVO.getTransLogId());
                dxmQueryPayResultResponse.setBizOrderType(1);
                dxmQueryPayResultResponse.setAmount(equityOrderPayVO.getAmount());
                dxmQueryPayResultResponse.setProfitAmount(equityOrderPayVO.getAmount());
                dxmQueryPayResultResponse.setStatus(convertStatus(equityOrderPayVO.getStatus()));
                dxmQueryPayResultResponse.setPayTime(DateUtil.convert2Str(equityOrderPayVO.getPayAt(), STANDARD_DATE_TIME_FORMAT));
            }
            if (refundInfo != null && instPayNo.equals(refundInfo.getRefundId())) {
                //获取退款流水号，判断请求参数流水号与退款流水号一致，则为退款成功，覆盖一遍订单信息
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

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
