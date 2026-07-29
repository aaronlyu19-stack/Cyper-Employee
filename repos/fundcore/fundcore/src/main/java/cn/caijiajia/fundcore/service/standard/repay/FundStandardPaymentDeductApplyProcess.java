package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepaySplitAccountService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.impl.RepaySplitAccountFactory;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.common.req.UserPayFormReq;
import cn.caijiajia.payment.common.resp.UserPayResultResp;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * payment扣款申请
 *
 * @author liuchenglong
 * @date 2023/12/08/11:04
 */
@Slf4j
@Service
public class FundStandardPaymentDeductApplyProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    private static final String USER_APPLY_INFO_RESP = "userApplyInfoResp";

    @Value("${spring.application.name}")
    private String applicationName;

    @Autowired
    private BankInfoConfigs bankInfoConfigs;
    @Autowired
    private PaymentFeignClient paymentFeignClient;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private RepaySplitAccountFactory repaySplitAccountFactory;

    @Autowired
    private FundDeductionRecordService fundDeductionRecordService;

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            repayTransBo.getDataJson().put("paymentDeduct", true);
            UserPayResultResp userPayResultResp = paymentRepay(repayTransBo);
            setPaymentResultBo(repayTransBo, userPayResultResp);

        } catch (Exception e) {
            log.warn("payment扣款申请异常,bizSerial={}", repayTransBo.getBizSerial(), e);
        }
        return createSuccessProcessResult();
    }

    /**
     * 核心扣款
     *
     * @param repayTransBo 还款业务流参数
     * @return 扣款结果
     */
    private UserPayResultResp paymentRepay(RepayTransBo repayTransBo) {
        RepayReq repayReq = repayTransBo.getRepayReq();
        UserApplyInfoResp user = userApplyInfoResp(repayReq.getUid(), repayTransBo.getDataJson());
        String bank = repayReq.getBank();
        Integer amount = Optional.ofNullable(repayTransBo.getDeductAmount())
                .map(BigDecimal::intValue).orElse(repayReq.getRepayTotal());
        String bizCode;
        // payment需要assetId时
        if (Objects.equals(paymentUseAssetId(bank), Boolean.TRUE)) {
            bizCode = repayTransBo.getAssetId();
        } else {
            // 走担保方扣款时，需要上游告诉你bizCode
            bizCode = repayReq.getExt().getString("bizCode");
        }
        IRepaySplitAccountService repaySplitAccountService = repaySplitAccountFactory.findOrDefault(bank);
        List<MulShareInfo> mulShareInfos = repaySplitAccountService.mulShareInfos(repayTransBo);

        UserPayFormReq userPayFormReq = new UserPayFormReq();
        userPayFormReq.setUid(user.getUid());
        userPayFormReq.setAmount(amount);
        userPayFormReq.setBizCode(bizCode);
        userPayFormReq.setCardNo(repayReq.getCardNo());
        userPayFormReq.setCardType(CardTypeEnum.DEBIT);
        userPayFormReq.setCertificateNo(user.getIdentificationNo());
        userPayFormReq.setCertificateType(CertificateType.ID_CARD);
        userPayFormReq.setBizSerial(repayReq.getBizSerial());
        userPayFormReq.setName(user.getName());
        userPayFormReq.setTransactionChannelSource(applicationName);
        userPayFormReq.setMulShareInfos(mulShareInfos);
        userPayFormReq.setCollaborativeEntity(Optional.ofNullable(stageOrderService.getStageOrderByStageOrderNo(repayReq.getOrderNo()))
                .map(v->v.getCollaborativeEntity()).orElse("SHKJ"));

        log.info("payment扣款申请, bizSerial:{}, UserPayFormReq:{}",
                repayTransBo.getBizSerial(), JSONObject.toJSONString(userPayFormReq));
        return paymentFeignClient.userPayV2(userPayFormReq);
    }

    private void setPaymentResultBo(RepayTransBo repayTransBo, UserPayResultResp userPayResultResp) {
        if (Objects.isNull(repayTransBo.getDataJson())) {
            repayTransBo.setDataJson(new JSONObject());
        }
        repayTransBo.getDataJson().put("deductApplyResult", userPayResultResp);
    }

    private Boolean paymentUseAssetId(String bank) {
        return Optional.ofNullable(bankInfoConfigs.getBankInfoConfig())
                .map(v -> v.get(bank))
                .map(BankInfoConfig::getPaymentUseAssetId)
                .orElse(false);
    }

    private UserApplyInfoResp userApplyInfoResp(String uid, JSONObject dataJson) {
        UserApplyInfoResp user = null;
        if (dataJson != null && dataJson.containsKey(USER_APPLY_INFO_RESP)) {
            user = JSON.parseObject(JSON.toJSONString(dataJson.get(USER_APPLY_INFO_RESP)), UserApplyInfoResp.class);
        }
        if (user != null) {
            return user;
        }
        return obtainUserInfoService.getUserInfo(uid);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
