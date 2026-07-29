package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.qinnobank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IContractEsignGenerateService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static cn.caijiajia.fundcore.enums.BizSupportEnum.LEND;

/**
 * 秦农银行协议参数，个性化设置
 */
@Slf4j
@Service
@SupportBank(BankEnum.QINNOBANK)
public class QinnobankContractEsignGenerateService implements IContractEsignGenerateService {

    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;

    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {
        BankContractCreatedReq bankContractCreatedReq = contractEsignGenerateService.encapsulateMsg(lendTransBo, processContext);
        if (bankContractCreatedReq == null) {
            return bankContractCreatedReq;
        }
        BankContractCreatedReq.LendInfo lendInfo = bankContractCreatedReq.getLendInfo();
        //秦农【qinnobank.dbh、qinnobank.grdkdbht】
        String contractNoNew = "HB"+lendInfo.getContractNoNew();
        lendInfo.setContractNoNew(contractNoNew);
        return bankContractCreatedReq;
    }
}