package cn.caijiajia.fundcore.service.fundcore.esign.push.ajtrust;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.contract.common.constant.ScenePeriodsEnum;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IContractEsignGenerateService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by huangshimin on 2022-08-24.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.AJTRUST)
public class AjtrustEsignGenerateService implements IContractEsignGenerateService {

    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {
        BankContractCreatedReq bankContractCreatedReq = contractEsignGenerateService.encapsulateMsg(lendTransBo, processContext);
        if (bankContractCreatedReq != null && BizSupportEnum.LEND.equals(lendTransBo.getBizSupport())) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getLendForm().getStageOrderNo());
            // 判断当前是否是借款环节
            // 放款前，订单的状态肯定是放款中
            if (order != null && StagePlanStatusEnum.UNKNOWN.name().equals(order.getFundStatus())) {
                List<String> scenePeriods = new ArrayList<>();
                scenePeriods.add(ScenePeriodsEnum.LEND_BANK_B.name());
                bankContractCreatedReq.setScenePeriods(scenePeriods);
            }
        }
        return bankContractCreatedReq;
    }
}