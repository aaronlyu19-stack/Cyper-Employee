package cn.caijiajia.fundcore.service.job;

import cn.caijiajia.fundcore.bo.fundcorebo.CommonContractAndImageBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * Srcbank补充协议上传服务
 *
 * @author huchen
 * @date 2025/08/11
 */
@Service
public class SRCBANKSupplementalProtocolUploadService implements ISupplementalProtocolUploadService {

    @Override
    public void processParam(LendProcessParam lendProcessParam, StageOrder stageOrder, CommonContractAndImageBo commonContractAndImageBo) {
        if (Objects.equals(commonContractAndImageBo.getBizSupport(), BizSupportEnum.LEND.name())) {
            // 上海农商合同编号contractNoNew为资方返回的，取值为【stage_order.fund_account_no】,兼容后续的协议标准参数取值
            lendProcessParam.getLendResult().setContractNo(stageOrder.getFundAccountNo());
        }
    }

    @Override
    public String getName() {
        return BankEnum.SRCBANK.name();
    }
}
