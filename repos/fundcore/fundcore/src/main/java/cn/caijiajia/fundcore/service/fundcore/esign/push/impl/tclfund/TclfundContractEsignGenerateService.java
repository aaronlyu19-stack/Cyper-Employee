package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.tclfund;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IContractEsignGenerateService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;


/**
 * @author huchen
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.TCLFUND, supportBanks = {BankEnum.JSBANK})
public class TclfundContractEsignGenerateService implements IContractEsignGenerateService {

    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;

    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {
        BankContractCreatedReq bankContractCreatedReq = contractEsignGenerateService.encapsulateMsg(lendTransBo, processContext);
        if (bankContractCreatedReq != null && BizSupportEnum.LEND == lendTransBo.getBizSupport()) {
            BankContractCreatedReq.LendInfo lendInfo = bankContractCreatedReq.getLendInfo();
            LendForm lendForm = lendTransBo.getLendForm();
            List<StagePlanBo> planList = lendForm.getPlanList();
            DateTime dateTime = new DateTime(lendInfo.getLoanStartDate()).plusMonths(lendInfo.getStage());
            if (BankEnum.TCLFUND.name().equals(lendTransBo.getBank())) {
                lendInfo.setShuhefuwufeiall(planList.stream().mapToInt(StagePlanBo::getWarrentyFee).sum());
            }
            if (dateTime.getDayOfMonth() > 28) {
                dateTime = dateTime.withDayOfMonth(28);
                lendInfo.setRepaymentDay("28");
            }
            lendInfo.setLoanEndDate(dateTime.toDate());
        }
        return bankContractCreatedReq;
    }
}
