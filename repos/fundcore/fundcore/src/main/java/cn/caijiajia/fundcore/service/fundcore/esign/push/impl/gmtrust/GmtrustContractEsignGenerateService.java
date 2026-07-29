package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.gmtrust;

import cn.caijiajia.bankgateway.common.form.LendForm;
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

import java.util.List;

@Slf4j
@Service
@SupportBank(BankEnum.GMTRUST)
public class GmtrustContractEsignGenerateService implements IContractEsignGenerateService {

    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;

    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {
        BankContractCreatedReq bankContractCreatedReq = contractEsignGenerateService.encapsulateMsg(lendTransBo, processContext);
        if (bankContractCreatedReq != null && BizSupportEnum.LEND == lendTransBo.getBizSupport()) {
            LendForm lendForm = lendTransBo.getLendForm();
            List<StagePlanBo> planList = lendForm.getPlanList();
            BankContractCreatedReq.LendInfo lendInfo = bankContractCreatedReq.getLendInfo();
            lendInfo.setShuhefuwufeiall(planList.stream().mapToInt(StagePlanBo::getWarrentyFee).sum());//数禾服务费重置
        }
        return bankContractCreatedReq;
    }
}
