package cn.caijiajia.fundcore.service.fundcore.esign.push.xwbank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IContractEsignGenerateService;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 新网银行协议生成参数生成个性实现
 *
 * @author liuchenglong
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.XWBANK)
public class XwbankEsignGenerateServiceImpl implements IContractEsignGenerateService {

    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;

    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {
        BankContractCreatedReq bankContractCreatedReq = contractEsignGenerateService.encapsulateMsg(lendTransBo, processContext);
        if (bankContractCreatedReq != null && BizSupportEnum.LEND == lendTransBo.getBizSupport()) {
            List<StagePlanBo> planList = lendTransBo.getLendForm().getPlanList();
            BankContractCreatedReq.LendInfo lendInfo = bankContractCreatedReq.getLendInfo();
            lendInfo.setShuhefuwufeiall(planList.stream().mapToInt(StagePlanBo::getWarrentyFee).sum());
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

            // 联合贷款资方名称--为空设置空字符串
            if (lendInfo.getUnionLender() == null) {
                lendInfo.setUnionLender(" ");
            }
        }

        return bankContractCreatedReq;
    }
}
