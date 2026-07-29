package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.citiccfc;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IContractEsignGenerateService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

import static cn.caijiajia.fundcore.enums.BizSupportEnum.LEND;

/**
 * 中信消金协议参数，个性化设置
 */
@Slf4j
@Service
@SupportBank(BankEnum.CITICCFC)
public class CiticcfcContractEsignGenerateServiceImpl  implements IContractEsignGenerateService {

    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {
        BankContractCreatedReq bankContractCreatedReq = contractEsignGenerateService.encapsulateMsg(lendTransBo, processContext);
        if (bankContractCreatedReq == null || !Objects.equals(lendTransBo.getBizSupport(), LEND)) {
            return bankContractCreatedReq;
        }
        convertPlanList(bankContractCreatedReq,lendTransBo.getStageOrderNo());
        return bankContractCreatedReq;
    }

    /**
     * 中信消金首期还款日
     * @param bankContractCreatedReq
     */
    private void convertPlanList(BankContractCreatedReq bankContractCreatedReq,String stageOrderNo){
        List<BankContractCreatedReq.StagePlanInfo> stagePlanList =
                Optional.ofNullable(bankContractCreatedReq.getLendInfo())
                        .map(BankContractCreatedReq.LendInfo::getStagePlanInfoList)
                        .orElse(new ArrayList<>());
        if(CollectionUtils.isEmpty(stagePlanList)){
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            Date currentDate = new Date();
            if (order.getBizDate() != null) {
                currentDate = order.getBizDate();
            }
            BankContractCreatedReq.StagePlanInfo stagePlanInfo = new BankContractCreatedReq.StagePlanInfo();
            stagePlanInfo.setBankPlanRepayDate(new DateTime(currentDate).plusMonths(1).toDate());
            stagePlanInfo.setStageNo(1);
            bankContractCreatedReq.getLendInfo().setStagePlanInfoList(Arrays.asList(stagePlanInfo));
        }
    }
}