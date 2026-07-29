package cn.caijiajia.fundcore.service.job;

import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.CommonContractAndImageBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.domain.CreditInfoSnapshotWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoSnapshotService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Hbcfc补充协议上传服务
 *
 * @author huchen
 * @date 2025/08/11
 */
@Service
public class HBCFCSupplementalProtocolUploadService implements ISupplementalProtocolUploadService {
    @Autowired
    private CreditInfoSnapshotService creditInfoSnapshotService;

    @Override
    public void processParam(LendProcessParam lendProcessParam, StageOrder stageOrder, CommonContractAndImageBo commonContractAndImageBo) {
        CreditInfoSnapshotWithBLOBs creditInfoSnapshotWithBLOBs = creditInfoSnapshotService.queryCreditInfoSnapshotBlobsByApplyNo(stageOrder.getCreditApplyNo());
        if (StringUtils.isNotEmpty(creditInfoSnapshotWithBLOBs.getResponseInfo())) {
            JSONObject json = JSONObject.parseObject(creditInfoSnapshotWithBLOBs.getResponseInfo());
            CreditApplyResult creditApplyResult = CreditApplyResult.builder().bankCreditContractNo(json.getString("bankCreditContractNo")).build();
            lendProcessParam.setCreditResult(creditApplyResult);
        }
    }

    @Override
    public String getName() {
        return BankEnum.HBCFC.name();
    }
}
