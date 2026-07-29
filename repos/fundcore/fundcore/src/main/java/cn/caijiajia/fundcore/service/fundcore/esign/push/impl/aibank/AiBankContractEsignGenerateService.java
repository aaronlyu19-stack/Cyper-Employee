package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.aibank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.contract.common.req.BankContractCreatedReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ContractEsignGenerateService;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

/**
 * @author bazhandao
 * @date 2024-01-23
 * 百信银行协议化请求，个性传参实现
 */
@Slf4j
@Service
@SupportBank(BankEnum.AIBANK)
public class AiBankContractEsignGenerateService extends ContractEsignGenerateService {

    /**
     * @param lendTransBo
     * @param processContext
     * @return
     * @author bazhandao
     * @date 2023-01-23
     */
    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {
        BankContractCreatedReq req = super.encapsulateMsg(lendTransBo, processContext);
        // 联合贷百信不用覆盖字段
        if (lendTransBo.getLendProcess() != null && !BooleanUtils.isTrue(lendTransBo.getLendProcess().getJointLoan())) {
            // 将bizSerial设置的协议请求参数
            req.getLendInfo().setContractNoNew(lendTransBo.getBizSerial());
        }

        return req;
    }
}
