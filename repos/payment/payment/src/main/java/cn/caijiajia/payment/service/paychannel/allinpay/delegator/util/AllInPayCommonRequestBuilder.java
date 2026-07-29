package cn.caijiajia.payment.service.paychannel.allinpay.delegator.util;

import cn.caijiajia.allinpay.bo.AllinpayInfo;
import cn.caijiajia.allinpay.bo.AllinpayRequestBo;
import cn.caijiajia.allinpay.constant.TrxCodeEnum;
import cn.caijiajia.payment.bo.allinpay.*;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.service.paychannel.allinpay.AllinPayTransService;
import cn.caijiajia.payment.service.paychannel.allinpay.constants.AllInPayTransCode;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.innerreq.merchpay.AllInPayMerchPaySubmitInnerReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.*;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.*;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.payment.service.paychannel.allinpay.delegator.util.AllInPayBaseBuilderUtils.*;

/**
 * @author liMingLiang
 * @date 2019-03-25
 */
public class AllInPayCommonRequestBuilder {

    private AllInPayCommonRequestBuilder() {
    }

    public static void assembleMerchPayReq(MerchPayReq req, AllinpayRequestBo allinpayRequestBo, AllinPayTransService allinPayTransService) {
        List<Object> list = Lists.newArrayList();
        allinpayRequestBo.setDatas(list);

        AllinpayInfo info = allinpayRequestBo.getAllinpayInfo();
        assembleTransCode(info, AllInPayTransCode.MERCH_PAY);
        info.setReqSn(req.getBizSerial());

        AllInPayMerchPaySubmitInnerReq innerReq = AllInPayMerchPaySubmitInnerReq.builder()
            .merchantId(req.getMerchantId())
            .submitTime(req.getSubmitTime().format(DATE_TIME_FORMATTER))
            .accountName(req.getUserName())
            .accountNo(req.getAccountNo())
            .amount(req.getAmount())
            .accountType(calcCardType(req.getCardType()))
            .bankCode(allinPayTransService.queryBankCode(req.getBankName()))
            .id(req.getIdNo())
            .build();
        list.add(innerReq);
    }

    public static void assembleBatchMerchPayReq(BatchMerchPayReq req, AllinpayRequestBo allinpayRequestBo) {
        List<Object> list = Lists.newArrayList();
        allinpayRequestBo.setDatas(list);
        LocalDateTime launchTime = LocalDateTime.ofInstant(req.getSubmitTime().toInstant(), ZoneId.systemDefault());
        LocalDateTime createTime = LocalDateTime.ofInstant(req.getCreatedAt().toInstant(), ZoneId.systemDefault()).minusDays(1);

        AllinpayInfo info = allinpayRequestBo.getAllinpayInfo();
        info.setReqSn(req.getBizSerial());
        assembleTransCode(info, AllInPayTransCode.BATCH_MERCH_PAY);

        AllInPayBatchMerchPayBo.TransSum transSum = AllInPayBatchMerchPayBo.TransSum.builder()
                .businessCode(allinpayRequestBo.getBusinessCode())
                .merchantId(allinpayRequestBo.getMerchantId())
                .submitTime(launchTime.format(DATE_TIME_FORMATTER))
                .totalItem(1)
                .totalSum(req.getAmount())
                .build();

        AllInPayBatchMerchPayBo.TransDetail transDetail = AllInPayBatchMerchPayBo.TransDetail.builder()
                .sn("0001")
                .userCode(null)
                .accountNo(req.getAccountNo())
                .bankCode(req.getBankCode())
                .accountName(req.getUserName())
                .accountProp(1)
                .amount(req.getAmount())
                .summary(createTime.format(SUMMARY_DATE_FORMATTER))
                .unionBank(req.getUnionBank())
                .build();
        if (!StringUtils.isBlank(req.getSummary())) {
            transDetail.setSummary(StringUtils.left(req.getSummary(), 140));
        }

        AllInPayBatchMerchPayBo bo = AllInPayBatchMerchPayBo.builder()
                .transDetailBo(AllInPayBatchMerchPayBo.TransDetailBo.builder().transDetail(transDetail).build())
                .transSum(transSum)
                .build();
        list.add(bo);
    }

    public static void assembleAccountInfoQuery(AccountInfoQueryReq req, AllinpayRequestBo allinpayRequestBo) {
        List<Object> list = Lists.newArrayList();
        allinpayRequestBo.setDatas(list);

        AllinpayInfo info = allinpayRequestBo.getAllinpayInfo();
        assembleTransCode(info, AllInPayTransCode.ACCOUNT_QUERY);
        info.setReqSn(req.getBizSerial());

        AccountInfoQueryReqBo accountInfoQueryReqBo = AccountInfoQueryReqBo.builder()
                .accountNo(req.getAccountNo())
                .build();
        list.add(accountInfoQueryReqBo);
    }

    public  static void assembleWithdraw(AccountWithDrawReq req, AllinpayRequestBo allinpayRequestBo) {
        List<Object> list = Lists.newArrayList();
        allinpayRequestBo.setDatas(list);

        AllinpayInfo info = allinpayRequestBo.getAllinpayInfo();
        assembleTransCode(info, AllInPayTransCode.ACCOUNT_WITHDRAW);
        info.setReqSn(req.getBizSerial());

        AccountWithDrawBo accountInfoQueryReqBo = AccountWithDrawBo.builder()
                .accountNo(req.getAccountNo())
                .bankAccountNo(req.getBankAccountNo())
                .amount(req.getAmount())
                .build();
        list.add(accountInfoQueryReqBo);
    }

    public static void accountCharge(AccountChargeReq req, AllinpayRequestBo allinpayRequestBo) {
        List<Object> list = Lists.newArrayList();
        allinpayRequestBo.setDatas(list);

        AllinpayInfo info = allinpayRequestBo.getAllinpayInfo();
        assembleTransCode(info, AllInPayTransCode.ACCOUNT_CHARGE);
        info.setReqSn(req.getBizSerial());

        AccountChargeBo accountChargeBo = AccountChargeBo.builder()
                .businessCode(allinpayRequestBo.getBusinessCode())
                .bankAccountNo(req.getBankAccountNo())
                .amount(req.getAmount())
                .build();
        list.add(accountChargeBo);
    }

    public static void assembleTransResultQuery(TransResultQueryReq req, AllinpayRequestBo allinpayRequestBo) {
        List<Object> list = Lists.newArrayList();
        allinpayRequestBo.setDatas(list);

        AllinpayInfo info = allinpayRequestBo.getAllinpayInfo();
        info.setTrxCode(TrxCodeEnum.WITHHOLD_QUERY.getCode());
        info.setVersion(TrxCodeEnum.WITHHOLD_QUERY.getVersion());
        info.setReqSn(IDUtils.genUUID());

        AllinPayUserPayQueryBo bo = new AllinPayUserPayQueryBo();
        bo.setMerchantId(allinpayRequestBo.getMerchantId());
        bo.setQuerySn(req.getBizSerial());
        list.add(bo);
    }

    public static MerchPayResp buildMerchPayResp(Map<String, Object> rawResp) {
        MerchPayResp resp = new MerchPayResp();
        assembleBaseResp(rawResp, resp);

        JSONObject transResp = JSON.parseObject(JSON.toJSONString(rawResp.get("TRANSRET")));
        if (transResp != null) {
            resp.setBizRespCode(transResp.getString("RET_CODE"));
            resp.setBizRespMsg(transResp.getString("ERR_MSG"));
        }
        return resp;
    }

    public static BatchMerchPayResp buildBatchMerchPayResp(Map<String, Object> rawResp) {
        BatchMerchPayResp merchPayResp = new BatchMerchPayResp();
        assembleBaseResp(rawResp, merchPayResp);
        JSONObject body = JSON.parseObject(JSON.toJSONString(rawResp.get("BODY")));
        if (body != null) {
            JSONObject retDetails = body.getJSONObject("RET_DETAILS");
            if (retDetails != null) {
                JSONObject retDetail = retDetails.getJSONObject("RET_DETAIL");
                if (retDetail != null) {
                    merchPayResp.setBizRespCode(retDetail.getString("RET_CODE"));
                    merchPayResp.setBizRespMsg(retDetail.getString("ERR_MSG"));
                }
            }
        }
        return merchPayResp;
    }

    public static AccountInfoQueryResp buildAccountInfoQueryResp(Map<String, Object> rawResp) {
        AccountInfoQueryResp resp = new AccountInfoQueryResp();
        assembleBaseResp(rawResp, resp);

        AccountInfoQueryRespBo respBo = JSON.parseObject(JSON.toJSONString(rawResp.get("ACQUERYREP")), AccountInfoQueryRespBo.class);
        if (respBo != null) {
            AccountInfoQueryRespBo.AcNode acNode = respBo.getAcNode();
            if (acNode != null) {
                resp.setAccountName(acNode.getAccountName());
                resp.setAccountNo(acNode.getAccountNo());
                resp.setAmount(acNode.getBalance());
                resp.setAvailableAmount(acNode.getUsableBalance());
                resp.setCanWithDraw(judge(acNode.getWithdrawJudge()));
            }
        }
        return resp;
    }

    public static AccountWithDrawResp buildAccountWithdrawResp(Map<String, Object> rawResp) {
        AccountWithDrawResp resp = new AccountWithDrawResp();
        assembleBaseResp(rawResp, resp);

        JSONObject cashRep = JSON.parseObject(JSON.toJSONString(rawResp.get("CASHREP")));
        if (cashRep != null) {
            resp.setAmount(cashRep.getLong("AMOUNT"));
        }
        return resp;
    }

    public static TransResultQueryResp buildTransResultQueryResp(Map<String, Object> rawResp) {
        TransResultQueryResp resp = new TransResultQueryResp();
        assembleBaseResp(rawResp, resp);
        Object transResp = rawResp.get("QTRANSRSP");
        if (transResp instanceof Map) {
            JSONObject transDetail = JSON.parseObject(JSON.toJSONString(((Map) transResp).get("QTDETAIL")));
            if (transDetail != null) {
                resp.setAmount(transDetail.getLong("AMOUNT"));
                resp.setBizRespCode(transDetail.getString("RET_CODE"));
                resp.setBizRespMsg(transDetail.getString("ERR_MSG"));
            }
        }
        return resp;
    }

    public static AccountChargeResp buildAccountChargeResp(Map<String, Object> rawResp) {
        AccountChargeResp resp = new AccountChargeResp();
        assembleBaseResp(rawResp, resp);
        Object transResp = rawResp.get("TRANSRET");
        if (transResp != null) {
            JSONObject transDetail = JSON.parseObject(JSON.toJSONString(transResp));
            if (transDetail != null) {
                resp.setBizRespCode(transDetail.getString("RET_CODE"));
                resp.setBizRespMsg(transDetail.getString("ERR_MSG"));
                resp.setSettleDay(transDetail.getString("SETTLE_DAY"));
            }
        }
        return resp;
    }

    private static Boolean judge(Integer value) {
        if (value == 1) {
            return true;
        } else if (value == 0) {
            return false;
        }
        return null;
    }

    private static String calcCardType(CardTypeEnum cardType) {
        switch (cardType) {
            case DEBIT:
                return "00";
            case CREDIT:
                return "02";
            default:
                throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.PARAMS_NOT_FOUND, cardType.toString());
        }
    }
}
