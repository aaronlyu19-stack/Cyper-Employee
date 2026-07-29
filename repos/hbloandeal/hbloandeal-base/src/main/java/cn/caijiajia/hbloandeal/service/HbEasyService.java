package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.defaultcard.DefaultDebitCardQueryReq;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.feign.proxy.SignDebitCardFeignClientProxy;
import cn.caijiajia.hbloandeal.bo.constant.HbloandealCommonConstant;
import cn.caijiajia.hbloandeal.common.constant.BusinessTypeEnum;
import cn.caijiajia.hbloandeal.common.constant.LendAccountTypeEnum;
import cn.caijiajia.hbloandeal.common.constant.LoanProductConstants;
import cn.caijiajia.hbloandeal.common.constant.RepaymentWithoutWorryLendResultEnum;
import cn.caijiajia.hbloandeal.common.req.RepaymentWithoutWorryReq;
import cn.caijiajia.hbloandeal.common.resp.RepaymentWithoutWorryResp;
import cn.caijiajia.hbloandeal.delegator.CardEngineFeignClient;
import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.lendengine.common.req.GetLendResultReq;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.common.req.LendSchemeTrailReq;
import cn.caijiajia.lendengine.common.req.LendSubmitReq;
import cn.caijiajia.lendengine.common.resp.GetLendResultResp;
import cn.caijiajia.lendengine.common.resp.LendConfirmResp;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.lendengine.common.resp.LendSubmitResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Optional;
import com.google.common.collect.ImmutableMap;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class HbEasyService {

    @Autowired
    private CardEngineFeignClient cardEngineDelegator;

    @Autowired
    private LendEngineFeignClient lendEngineFeignClient;

    @Autowired
    private CardEngineFeignClient cardEngineFeignClient;

    @Autowired
    private SignDebitCardFeignClientProxy signDebitCardFeignClientProxy;
    /**
     * 还呗无忧接口
     *
     * @param req
     * @return
     */
    public RepaymentWithoutWorryResp getRepaymentWithoutWorryInfo(RepaymentWithoutWorryReq req) {
        DefaultDebitCardQueryReq defaultDebitCardQueryReq = new DefaultDebitCardQueryReq();
        defaultDebitCardQueryReq.setUid(req.getUid());
        defaultDebitCardQueryReq.setSystemNo(SystemNoCode.HB);
        defaultDebitCardQueryReq.setBizType(cn.caijiajia.cardengine.common.constant.BizTypeCode.BALANCE_TRANSFER);
        defaultDebitCardQueryReq.setRequestSource("loanproduct");

        // 取默认还款储蓄卡
        Map params = JSON.parseObject(JSON.toJSONString(defaultDebitCardQueryReq),Map.class);
        DefaultDebitCardResp defaultDebitCardResp = signDebitCardFeignClientProxy.fetchDefaultDebitCard(params);
        Optional<DefaultDebitCardResp> defaultDebitCardRespOpt = Optional.fromNullable(defaultDebitCardResp);
        boolean defaultDebitCardNotExit = !defaultDebitCardRespOpt.isPresent() || StringUtils.isEmpty(defaultDebitCardRespOpt.get().getCardId());
        if (defaultDebitCardNotExit) {
            return RepaymentWithoutWorryResp.builder()
                    .repaymentWithoutWorryLendResultEnum(RepaymentWithoutWorryLendResultEnum.LEND_FAILED)
                    .message(LoanProductConstants.REPAY_WITHOUT_WORRY_HAS_NOT_BIND_DEBIT_CARD)
                    .build();
        }

        LendSubmitReq lendSubmitReq = new LendSubmitReq();
        lendSubmitReq.setUid(req.getUid());
        lendSubmitReq.setLendCardId(req.getLendCardId());
        lendSubmitReq.setRepayCardId(defaultDebitCardRespOpt.get().getCardId());
        lendSubmitReq.setLendAmount(req.getLendAmount());
        lendSubmitReq.setStage(req.getLendStage());
        lendSubmitReq.setLendAccountType(LendAccountTypeEnum.BT.name());
        lendSubmitReq.setBizType(BusinessTypeEnum.BALANCE_TRANSFER.name());
        lendSubmitReq.setLendSource(HbloandealCommonConstant.CHANNEL_NAME_APP);

//        Optional<LendSubmitResp> lendSubmitRespOpt = Optional.fromNullable(lendRpc.submitLend(lendSubmitReq));
        Optional<LendSubmitResp> lendSubmitRespOpt = Optional.fromNullable(lendEngineFeignClient.submitLend(lendSubmitReq));

        // 还呗无忧-调用借款step3，未路由出资方信息，直接返回失败信息
        boolean lendAssetBankNotExit = !lendSubmitRespOpt.isPresent() || StringUtils.isEmpty(lendSubmitRespOpt.get().getAssetBank());
        if (lendAssetBankNotExit) {
            return RepaymentWithoutWorryResp.builder()
                    .repaymentWithoutWorryLendResultEnum(RepaymentWithoutWorryLendResultEnum.LEND_FAILED)
                    .message(lendSubmitRespOpt.isPresent() ? lendSubmitRespOpt.get().getRespMsg() : LoanProductConstants.LEND_TIMEOUT_SECURITY_WORD)
                    .build();
        }

        // 还呗无忧-调用借款step4，调用前自动生成bizSerial传给LendEngine
        String bizSerial = UUID.randomUUID().toString();

        // 还呗无忧-调用借款step4，添加标识标记为"还呗无忧"
        Map<String, Object> extField = ImmutableMap.<String, Object>builder()
                .put("repayWithoutWorryLendTag", req.getLendTagEnum())
                .put("bizSerial", bizSerial)
                .build();

        LendConfirmReq lendConfirmReq = new LendConfirmReq();
        lendConfirmReq.setBizSerial(bizSerial);
        lendConfirmReq.setUid(req.getUid());
        lendConfirmReq.setLendCardId(req.getLendCardId());
        lendConfirmReq.setLendAmount(req.getLendAmount());
        lendConfirmReq.setStage(req.getLendStage());
        lendConfirmReq.setAssetBank(lendSubmitRespOpt.get().getAssetBank());
        lendConfirmReq.setAssetProductId(lendSubmitRespOpt.get().getAssetProductId());
        lendConfirmReq.setExtField(extField);
        lendConfirmReq.setLendAccountType(LendAccountTypeEnum.BT.name());
        lendConfirmReq.setBizType(BusinessTypeEnum.BALANCE_TRANSFER.name());
        lendConfirmReq.setLendSource(HbloandealCommonConstant.CHANNEL_NAME_APP);
        lendConfirmReq.setSkipVcode(true);

//        Optional<LendConfirmResp> lendConfirmRespOpt = Optional.fromNullable(lendRpc.confirmLend(lendConfirmReq));
        Optional<LendConfirmResp> lendConfirmRespOpt = Optional.fromNullable(lendEngineFeignClient.confirmLend(lendConfirmReq));

        // 还呗无忧-调用借款step4，调用LendEngine返回数据为空时，直接查询借款结果的信息
        if (!lendConfirmRespOpt.isPresent()) {
//            Optional<GetLendResultResp> getLendResultRespOpt = Optional.fromNullable(lendRpc.getLendResult(GetLendResultReq.builder()
//                    .bizSerial(bizSerial)
//                    .build()));

            Optional<GetLendResultResp> getLendResultRespOpt = Optional.fromNullable(lendEngineFeignClient.getLendResult(GetLendResultReq.builder()
                    .bizSerial(bizSerial)
                    .build()));

            if (getLendResultRespOpt.isPresent()) {
                return RepaymentWithoutWorryResp.builder()
                        .repaymentWithoutWorryLendResultEnum(RepaymentWithoutWorryLendResultEnum.LEND_PROCESSING)
                        .bizSerial(bizSerial)
                        .build();
            }

            return RepaymentWithoutWorryResp.builder()
                    .repaymentWithoutWorryLendResultEnum(RepaymentWithoutWorryLendResultEnum.LEND_FAILED)
                    .message(LoanProductConstants.LEND_TIMEOUT_SECURITY_WORD)
                    .bizSerial(bizSerial)
                    .build();
        }

        // 还呗无忧-调用借款step4，借款是否成功
        boolean lendAuditStatusFailed = StringUtils.equals(LoanAuditStatusEnum.REJECT.name(), lendConfirmRespOpt.get().getLoanAuditStatus()) ||
                StringUtils.equals(LoanAuditStatusEnum.FAIL.name(), lendConfirmRespOpt.get().getLoanAuditStatus());
        if (lendAuditStatusFailed) {
            return RepaymentWithoutWorryResp.builder()
                    .repaymentWithoutWorryLendResultEnum(RepaymentWithoutWorryLendResultEnum.LEND_FAILED)
                    .message(lendConfirmRespOpt.get().getRefuseReason())
                    .bizSerial(bizSerial)
                    .build();
        }

        return RepaymentWithoutWorryResp.builder()
                .repaymentWithoutWorryLendResultEnum(RepaymentWithoutWorryLendResultEnum.LEND_PROCESSING)
                .bizSerial(bizSerial)
                .build();
    }


    /**
     * 还款无忧-获取费率
     *
     * @param params
     * @return
     */
    public String getFeeRate(Map<String, String> params) {
        String uid = params.get("uid");
        String lendAmount = params.get("lendAmount");
        String stage = params.get("lendStage");

        if (StringUtils.isEmpty(uid)) {
            throw new CjjClientException(9999, "uid获取失败！无法获取费率");
        }
        if (StringUtils.isEmpty(lendAmount)) {
            throw new CjjClientException(9999, "lendAmount获取失败！无法获取费率");
        }
        if (StringUtils.isEmpty(stage)) {
            throw new CjjClientException(9999, "stage获取失败！无法获取费率");
        }

        LendSchemeTrailReq req = new LendSchemeTrailReq();
        req.setUid(uid);
        req.setLendAmount(Integer.parseInt(lendAmount));
        req.setStage(Integer.parseInt(stage));
        req.setLendAccountType(LendAccountTypeEnum.BT.name());
        req.setBizType(BusinessTypeEnum.BALANCE_TRANSFER.name());
        req.setLendSource(HbloandealCommonConstant.CHANNEL_NAME_APP);

//        Optional<LendSchemeTrailResp> lendTrialRespOpt = Optional.fromNullable(lendRpc.trailLendScheme(req));
        Optional<LendSchemeTrailResp> lendTrialRespOpt = Optional.fromNullable(lendEngineFeignClient.trailLendScheme(req));
        if (lendTrialRespOpt.isPresent()) {
            return lendTrialRespOpt.get().getFeeRate();
        }

        return null;
    }
}
