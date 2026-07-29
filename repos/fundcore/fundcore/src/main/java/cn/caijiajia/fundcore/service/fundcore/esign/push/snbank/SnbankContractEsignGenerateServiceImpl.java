package cn.caijiajia.fundcore.service.fundcore.esign.push.snbank;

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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.fundcore.enums.BizSupportEnum.LEND;

/**
 * 苏宁银行协议生成参数
 *
 * @author liuchenglong
 * @date 2024/03/07/10:50
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.SNBANK,supportBanks = {BankEnum.HYCFC})
public class SnbankContractEsignGenerateServiceImpl implements IContractEsignGenerateService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ContractEsignGenerateService contractEsignGenerateService;

    @Override
    public BankContractCreatedReq encapsulateMsg(LendTransBo lendTransBo, ProcessContext processContext) {
        BankContractCreatedReq bankContractCreatedReq = contractEsignGenerateService.encapsulateMsg(lendTransBo, processContext);
        if (bankContractCreatedReq == null || !Objects.equals(lendTransBo.getBizSupport(), LEND)) {
            return bankContractCreatedReq;
        }
        // 放款协议取订单表记录的，资方返回的合同编号
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(lendTransBo.getStageOrderNo());
        Optional.ofNullable(stageOrder)
                .map(StageOrder::getFundAccountNo)
                .ifPresent(v -> bankContractCreatedReq.getLendInfo().setContractNoNew(v));
        return bankContractCreatedReq;
    }
}
