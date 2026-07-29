package cn.caijiajia.fundcore.service.job;

import cn.caijiajia.fundcore.bo.fundcorebo.CommonContractAndImageBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;

/**
 * Hecfc补充协议上传服务
 *
 * @author huchen
 * @date 2025/08/11
 */
@Service
public class HECFCSupplementalProtocolUploadService implements ISupplementalProtocolUploadService{
    @Override
    public void processParam(LendProcessParam lendProcess, StageOrder stageOrder, CommonContractAndImageBo commonContractAndImageBo) {
        LendProcessParam lendProcessParam = JSONObject.parseObject(stageOrder.getRespInfo(), LendProcessParam.class);
        if (lendProcessParam != null && lendProcessParam.getFundLendApplyNo() != null) {
            lendProcess.setFundLendApplyNo(lendProcessParam.getFundLendApplyNo());
        }
    }

    @Override
    public String getName() {
        return BankEnum.HECFC.name();
    }
}
