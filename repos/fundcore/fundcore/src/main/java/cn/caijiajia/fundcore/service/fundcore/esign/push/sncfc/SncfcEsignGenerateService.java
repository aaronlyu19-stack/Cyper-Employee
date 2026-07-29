package cn.caijiajia.fundcore.service.fundcore.esign.push.sncfc;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IContractEsignGenerateService;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2022-04-20.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.SNCFC)
public class SncfcEsignGenerateService implements IContractEsignGenerateService {

    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {
        BankContractCreatedReq bankContractCreatedReq = contractEsignGenerateService.encapsulateMsg(lendTransBo, processContext);
        if (bankContractCreatedReq != null) {
            LendForm lendForm = lendTransBo.getLendForm();
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getStageOrderNo());
            lendForm.getPlanList().sort(Comparator.comparingInt(StagePlanBo::getStage));
            List<StagePlanBo> planList = lendForm.getPlanList();
            BankContractCreatedReq.LendInfo lendInfo = bankContractCreatedReq.getLendInfo();
            Date loanStartDate = stageOrder.getBizDate() != null ? stageOrder.getBizDate() : stageOrder.getCreatedAt();
            lendInfo.setLoanStartDate(stageOrder.getBizDate() != null ? stageOrder.getBizDate() : stageOrder.getCreatedAt());
            lendInfo.setLoanEndDate(new DateTime(loanStartDate).plusMonths(lendForm.getTotalStage()).toDate());
            lendInfo.setShuhefuwufeiall(planList.stream().mapToInt(StagePlanBo::getWarrentyFee).sum());
            lendInfo.setRepaymentDay(String.valueOf(new DateTime(planList.get(0).getRepayDate()).getDayOfMonth()));

            //分期还款计划
            List<BankContractCreatedReq.StagePlanInfo> listStagePlan = new ArrayList<>();
            planList.forEach(o -> {
                BankContractCreatedReq.StagePlanInfo stagePlanInfo = new BankContractCreatedReq.StagePlanInfo();
                stagePlanInfo.setBankPlanInterest(o.getInterest());
                stagePlanInfo.setStageNo(o.getStage());
                stagePlanInfo.setBankPlanPrincipal(o.getPrincipal());
                stagePlanInfo.setBankPlanRepayDate(o.getRepayDate());
                stagePlanInfo.setBankPlanTotalAmount(o.getTotalAmount());
                listStagePlan.add(stagePlanInfo);
            });
            lendInfo.setStagePlanInfoList(listStagePlan);
            bankContractCreatedReq.setSignDate(BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport()) ? creditInfo.getUpdatedAt() : loanStartDate);

        }

        return bankContractCreatedReq;
    }
}
