package cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.creditrepay.util;

import cn.caijiajia.allinpay.bo.AllinpayInfo;
import cn.caijiajia.allinpay.bo.AllinpayRequestBo;
import cn.caijiajia.payment.service.paychannel.allinpay.AllinPayTransService;
import cn.caijiajia.payment.service.paychannel.allinpay.constants.AllInPayTransCode;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.innerreq.creditrepay.AllInPayCreditCardRepayResultInnerReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.innerreq.creditrepay.AllInPayCreditCardRepaySubmitInnerReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.CreditCardRepayResultReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.CreditCardRepaySubmitReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.creditrepay.CreditCardRepayResultResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.creditrepay.CreditCardRepaySubmitResp;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.payment.service.paychannel.allinpay.delegator.util.AllInPayBaseBuilderUtils.*;

/**
 * @author liMingLiang
 * @date 2019/11/22
 */
public class AllInPayCreditRepayRequestBuilder {

    private AllInPayCreditRepayRequestBuilder() {
    }


    public static void assembleCreditCardRepaySubmitReq(CreditCardRepaySubmitReq req, AllinpayRequestBo allinpayRequestBo, AllinPayTransService allinPayTransService) {
        List<Object> list = Lists.newArrayList();
        allinpayRequestBo.setDatas(list);
        LocalDateTime launchTime = LocalDateTime.ofInstant(req.getSubmitTime().toInstant(), ZoneId.systemDefault());

        AllinpayInfo info = allinpayRequestBo.getAllinpayInfo();
        info.setReqSn(req.getBizSerial());
        assembleTransCode(info, AllInPayTransCode.CREDIT_CARD_REPAY_SUBMIT);

        AllInPayCreditCardRepaySubmitInnerReq innerReq = AllInPayCreditCardRepaySubmitInnerReq.builder()
            .businessCode(allinpayRequestBo.getBusinessCode())
            .merchantId(allinpayRequestBo.getMerchantId())
            .submitTime(launchTime.format(DATE_TIME_FORMATTER))
            .accountName(req.getUserName())
            .fromAccountNo(req.getSrcDebitCardNo())
            .toAccountNo(req.getTargetCreditCardNo())
            .fromBankCode(allinPayTransService.queryBankCode(req.getSrcDebitCardBankName()))
            .toBankCode(allinPayTransService.queryBankCode(req.getTargetCreditCardBankName()))
            .deductAmount(req.getDebitDeductAmount())
            .repayAmount(req.getCreditRepayAmount())
            .idNo(req.getIdNo())
            .build();
        list.add(innerReq);
    }

    public static void assembleCreditCardRepayResultReq(CreditCardRepayResultReq req, AllinpayRequestBo allinpayRequestBo) {
        List<Object> list = Lists.newArrayList();
        allinpayRequestBo.setDatas(list);

        AllinpayInfo info = allinpayRequestBo.getAllinpayInfo();
        info.setReqSn(IDUtils.genUUID());
        assembleTransCode(info, AllInPayTransCode.CREDIT_CARD_REPAY_RESULT);

        AllInPayCreditCardRepayResultInnerReq innerReq = AllInPayCreditCardRepayResultInnerReq.builder()
            .merchantId(allinpayRequestBo.getMerchantId())
            .reqNo(req.getBizSerial())
            .build();
        list.add(innerReq);
    }

    public static CreditCardRepaySubmitResp buildCreditCardRepaySubmitResp(Map<String, Object> rawResp) {
        CreditCardRepaySubmitResp resp = new CreditCardRepaySubmitResp();
        assembleBaseResp(rawResp, resp);
        Object transResp = rawResp.get("TRANSRET");
        if (transResp instanceof Map) {
            JSONObject transDetail = JSON.parseObject(JSON.toJSONString(transResp));
            if (transDetail != null) {
                resp.setVoucherNo(transDetail.getString("VOUCHERNO"));
                resp.setBizRespCode(transDetail.getString("RET_CODE"));
                resp.setBizRespMsg(transDetail.getString("ERR_MSG"));
            }
        }
        return resp;
    }

    public static CreditCardRepayResultResp buildCreditCardRepayResultResp(Map<String, Object> rawResp) {
        CreditCardRepayResultResp resp = new CreditCardRepayResultResp();
        assembleBaseResp(rawResp, resp);
        Object transResp = rawResp.get("QTSFRSP");
        if (transResp instanceof Map) {
            Object orderStatusObj = ((Map) transResp).get("ORDERSTATUS");
            if (orderStatusObj != null) {
                resp.setOrderStatus(orderStatusObj.toString());
            }
            JSONObject transDetail = JSON.parseObject(JSON.toJSONString(((Map) transResp).get("TSFDTL")));
            if (transDetail != null) {
                resp.setVoucherNo(transDetail.getString("VOUCHERNO"));
                resp.setBizRespCode(transDetail.getString("RET_CODE"));
                resp.setBizRespMsg(transDetail.getString("ERR_MSG"));
            }
        }
        return resp;
    }
}
