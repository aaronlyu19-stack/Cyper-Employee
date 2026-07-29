package cn.caijiajia.fundcore.service.pipeline.certapply.service;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.RepayDaySetOfMonthEndConfig;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.contract.common.req.create.BankVoucherCreatedReq;
import cn.caijiajia.fundconfig.common.workshop.constant.RepayDayTypeEnum;
import cn.caijiajia.fundcore.bo.clearing.jointloan.SubRepayPlanItemBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.SubLoanReceipt;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerCardService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubLoanReceiptService;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubRepayPlanService;
import cn.caijiajia.fundcore.util.UuidUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 默认cer参数生成服务
 *
 * @author huchen
 * @date 2025/11/24
 */
@Service
@Slf4j
public class DefaultCerParamGenerateService {
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private SubLoanReceiptService subLoanReceiptService;
    @Autowired
    private SubRepayPlanService subRepayPlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FundCoreCustomerCardService fundCoreCustomerCardService;

    /**
     * build req params
     *
     * @param lendTransBo lendTransBo
     * @return {@link BankVoucherCreatedReq }
     */
    public BankVoucherCreatedReq buildReqParams(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String orderNo = lendForm.getStageOrderNo();
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(orderNo);
        CertTypeEnum certTypeEnum = lendTransBo.getCertTypeEnum();
        BankVoucherCreatedReq req = new BankVoucherCreatedReq();
        req.setReqSerial(UuidUtils.getUuid());
        req.setBizSerial(orderNo);
        req.setSceneType("VOUCHER_STEP");
        req.setUid(uid);
        BankVoucherCreatedReq.Condition condition = new BankVoucherCreatedReq.Condition();
        condition.setBanks(Collections.singletonList(stageOrder.getFund()));
        condition.setAssetIds(Collections.singletonList(stageOrder.getAssetId()));
        req.setCondition(condition);
        List<SubLoanReceipt> subLoanReceiptList = subLoanReceiptService.querySubLoanReceiptByOrderId(stageOrder.getId());
        SubRepayPlanItemBo subRepayPlanItemBo = subRepayPlanService.querySubRepayPlanByOrderNoAndStageNo(stageOrder.getStageOrderNo(), stageOrder.getFund(), stageOrder.getTotalStage());
        // 参数需要by凭证类型传不同的参数
        BankVoucherCreatedReq.Param params = new BankVoucherCreatedReq.Param();
        if (CertTypeEnum.LOAN.equals(certTypeEnum)) {
            req.setScenePeriod("LOAN_VOUCHER");
            // 签署日期 放款凭据：放款成功实践，代偿：代偿时间 结清：结清时间
            req.setSignDate(stageOrder.getBizDate());
        }
        if (CertTypeEnum.COMPENSATION.equals(certTypeEnum)) {
            req.setScenePeriod("COMPENSATION_VOUCHER");
            req.setSignDate(subRepayPlanItemBo.getFundRepaidTime());
        }
        if (CertTypeEnum.SETTLE.equals(certTypeEnum)) {
            req.setScenePeriod("PAYOFF_VOUCHER");
            req.setSignDate(subRepayPlanItemBo.getFundRepaidTime());
        }
        params.setBankLendContractNo(stageOrder.getTransSerial());
        // 小写金额
        params.setPrincipal(stageOrder.getAmount());
        params.setStage(stageOrder.getTotalStage());
        params.setGuaranteeCutRate(stageOrder.getGuaranteeFeePointcut().toPlainString());
        params.setLoanStartDate(stageOrder.getBizDate());
        for (SubLoanReceipt subLoanReceipt : subLoanReceiptList) {
            if (BooleanUtils.isTrue(subLoanReceipt.getIsLeadBank())) {
                params.setLeadBankPrincipal(subLoanReceipt.getSubFundLoanAmount());
            } else {
                params.setJointBankPrincipal(subLoanReceipt.getSubFundLoanAmount());
            }
        }
        String repaymentDay = stageOrder.getBizDate() != null ? String.valueOf(new DateTime(stageOrder.getBizDate()).getDayOfMonth()) : String.valueOf(new DateTime().getDayOfMonth());
        Date loanEndDate = new DateTime(stageOrder.getBizDate()).plusMonths(stageOrder.getTotalStage()).toDate();
        //如果资金配资中心配置还款日是放款日对日&月末固定日,取配置中心内配置的月末固定值
        RepayDaySetOfMonthEndConfig repayDaySetOfMonthEndConfig = fundConfigService.repayDaySetOfMonthEndConfig(lendTransBo.getBank(), lendTransBo.getAssetId());
        if (repayDaySetOfMonthEndConfig != null && RepayDayTypeEnum.DAY2DAY_ME.name().equals(repayDaySetOfMonthEndConfig.getType()) && !CollectionUtils.isEmpty(repayDaySetOfMonthEndConfig.getMonthEndDays()) && repayDaySetOfMonthEndConfig.getFixedDay() != null) {
            if (repayDaySetOfMonthEndConfig.getMonthEndDays().contains(Integer.valueOf(repaymentDay))) {
                loanEndDate = new DateTime(stageOrder.getBizDate())
                        .plusMonths(stageOrder.getTotalStage())
                        .withDayOfMonth(repayDaySetOfMonthEndConfig.getFixedDay())
                        .toDate();
            }
        }
        params.setLoanEndDate(loanEndDate);
        CustomerCardInfoBo cardByCardNo = fundCoreCustomerCardService.getCardByCardNo(stageOrder.getUid(), stageOrder.getLendCardNo());
        if (cardByCardNo != null) {
            req.setLendCardId(cardByCardNo.getCardId());
        }
        req.setParam(params);
        return req;
    }

}
