package cn.caijiajia.fundcore.service.job;

import cn.caijiajia.fundcore.bo.fundcorebo.CommonContractAndImageBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.stereotype.Service;

/**
 * zycfcv6补充协议上传服务
 *
 * @author huchen
 * @date 2025/08/11
 */
@Service
public class ZYCFCV6SupplementalProtocolUploadService implements ISupplementalProtocolUploadService{
    @Override
    public void processParam(LendProcessParam lendProcessParam, StageOrder stageOrder, CommonContractAndImageBo commonContractAndImageBo) {
        lendProcessParam.getLendResult().setContractNo(lendProcessParam.getLoanBizNo());
    }

    @Override
    public String getName() {
        return BankEnum.ZYCFCV6.name();
    }
}
