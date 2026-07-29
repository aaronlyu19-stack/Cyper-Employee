package cn.caijiajia.fundcore.service.job;

import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.CommonContractAndImageBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Service;

/**
 * Haiercash补充性协议上传服务
 *
 * @author huchen
 * @date 2025/08/11
 */
@Service
public class HAIERCASHSupplementalProtocolUploadService implements ISupplementalProtocolUploadService {
    @Override
    public void processParam(LendProcessParam lendProcessParam, StageOrder stageOrder, CommonContractAndImageBo commonContractAndImageBo) {
        //海尔消金的协议路径applyNo
        CreditApplyResult creditApplyResult = CreditApplyResult.builder().applyNo(stageOrder.getTransSerial()).build();
        lendProcessParam.setCreditResult(creditApplyResult);
    }

    @Override
    public String getName() {
        return BankEnum.HAIERCASH.name();
    }
}
