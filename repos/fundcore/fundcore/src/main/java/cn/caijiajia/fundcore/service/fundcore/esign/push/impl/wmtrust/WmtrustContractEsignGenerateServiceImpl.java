package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.wmtrust;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IContractEsignGenerateService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.enums.BizSupportEnum.LEND;

/**
 * 外贸信托协议参数，个性化设置
 *
 * @author liuchenglong
 * @date 2023/09/15/10:40
 */
@Slf4j
@Service
@SupportBank(BankEnum.WMTRUST)
public class WmtrustContractEsignGenerateServiceImpl implements IContractEsignGenerateService {

    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;

    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {
        BankContractCreatedReq bankContractCreatedReq = contractEsignGenerateService.encapsulateMsg(lendTransBo, processContext);
        if (bankContractCreatedReq == null || !Objects.equals(lendTransBo.getBizSupport(), LEND)) {
            return bankContractCreatedReq;
        }
        fillRemainStagePlanInfo(bankContractCreatedReq);
        return bankContractCreatedReq;
    }

    /**
     * 不满12期的，补充剩余期数还款计划对象，数字为"0"，字符为"/"
     */
    private void fillRemainStagePlanInfo(BankContractCreatedReq bankContractCreatedReq) {
        List<BankContractCreatedReq.StagePlanInfo> stagePlanList =
                Optional.ofNullable(bankContractCreatedReq.getLendInfo())
                        .map(BankContractCreatedReq.LendInfo::getStagePlanInfoList)
                        .orElse(new ArrayList<>());
        if (CollectionUtils.isEmpty(stagePlanList)) {
            return;
        }
        Integer totalPrincial = bankContractCreatedReq.getLendInfo().getPrinciple();//贷款本金
        Integer prePrincial = 0;
        for(BankContractCreatedReq.StagePlanInfo stagePlan : stagePlanList){
            stagePlan.setBankPlanRemainingPrincipal(totalPrincial - prePrincial);
            prePrincial += stagePlan.getBankPlanPrincipal();//首期至当期的本金和
        }
        stagePlanList = stagePlanList.stream()
                .sorted(Comparator.comparing(BankContractCreatedReq.StagePlanInfo::getStageNo))
                .collect(Collectors.toList());
        Integer lastStageNo = stagePlanList.get(stagePlanList.size() - 1).getStageNo();
        int twelve = 12;
        if (lastStageNo != null && lastStageNo > 0 && lastStageNo < twelve) {
            for (int i = lastStageNo + 1; i <= twelve; i++) {
                BankContractCreatedReq.StagePlanInfo stagePlanInfo = new BankContractCreatedReq.StagePlanInfo();
                stagePlanInfo.setBankPlanInterest(0);
                stagePlanInfo.setStageNo(i);
                stagePlanInfo.setBankPlanPrincipal(0);
//                stagePlanInfo.setBankPlanRepayDate();
                stagePlanInfo.setBankPlanTotalAmount(0);
                stagePlanInfo.setBankPlanRemainingPrincipal(0);
                stagePlanList.add(stagePlanInfo);
            }
            bankContractCreatedReq.getLendInfo().setStagePlanInfoList(stagePlanList);
        }
    }
}
