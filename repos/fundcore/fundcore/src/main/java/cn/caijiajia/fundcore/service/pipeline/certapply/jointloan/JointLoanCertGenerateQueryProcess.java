package cn.caijiajia.fundcore.service.pipeline.certapply.jointloan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.req.ContractInfoQueryReqV2;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.service.contract.ContractSystemService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 待重启
 * @author 黄士民
 * @date 2025/6/11 15:08
 */
@Slf4j
@Component
public class JointLoanCertGenerateQueryProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private ContractSystemService contractSystemService;

    @Autowired
    private ContractLogService contractLogService;

    @Autowired
    private ContractSignLogService contractSignLogService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        CertTypeEnum certTypeEnum = lendTransBo.getCertTypeEnum();
        ContractInfoQueryReqV2 req = new ContractInfoQueryReqV2();
        req.setUid(lendForm.getUid());
        req.setBizSerial(lendForm.getStageOrderNo());
        req.setSceneType("VOUCHER_STEP");
        req.setTemplateCodeList(lendTransBo.getContractNames());
        req.setScenePeriods(covertScenePeriods(certTypeEnum));

        ContractCreatedRespV2 contractCreatedRespV2 = contractSystemService.querySnapshotsInfo(req);
        log.info(" 联合贷凭证生成查询响应参数,{}", JSONObject.toJSONString(contractCreatedRespV2));
        if (contractCreatedRespV2 == null || CollectionUtils.isEmpty(contractCreatedRespV2.getSnapshotRespList())
                || contractCreatedRespV2.getSnapshotRespList().stream().anyMatch(r -> !"S".equals(r.getStatus()))) {
            return createPausedProcessResult("凭证未生成，待重试");
        }
        // 生成成功更新contractInfo表，路径和状态
        List<ContractCreatedRespV2.SnapshotResp> snapshotRespList = contractCreatedRespV2.getSnapshotRespList();
        snapshotRespList.forEach(o -> {
            contractLogService.updateSuccessContractLogByEsignInterface(o.getBizSerial(), o.getTemplateCode(), o.getContractPath(), o.getBucketName());
            contractSignLogService.insertContractSignLogInCertContractQuery(o, lendTransBo.getBank(), lendTransBo.getUid());
        });

        return createSuccessProcessResult();
    }

    private List<String> covertScenePeriods(CertTypeEnum certTypeEnum) {
        switch (certTypeEnum) {
            case LOAN:
                return Collections.singletonList("LOAN_VOUCHER");
            case COMPENSATION:
                return Collections.singletonList("COMPENSATION_VOUCHER");
            case SETTLE:
                return Collections.singletonList("PAYOFF_VOUCHER");
            default:
                return Collections.emptyList();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
