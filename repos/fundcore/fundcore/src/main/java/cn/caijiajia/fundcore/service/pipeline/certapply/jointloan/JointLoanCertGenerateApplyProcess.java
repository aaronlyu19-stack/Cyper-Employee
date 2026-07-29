package cn.caijiajia.fundcore.service.pipeline.certapply.jointloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.req.create.BankVoucherCreatedReq;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.fundcore.bo.cert.config.CertConfigBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.contract.ContractSystemService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.pipeline.certapply.service.DefaultCerParamGenerateService;
import cn.caijiajia.fundcore.service.pipeline.certapply.service.ICerParamGenerateService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standcert.FundStandCertService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 待重启
 *
 * @author 黄士民
 * @date 2025/6/11 15:07
 */
@Slf4j
@Component
public class JointLoanCertGenerateApplyProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private ContractSystemService contractSystemService;
    @Autowired
    private List<ICerParamGenerateService> cerParamServices;
    @Autowired
    private DefaultCerParamGenerateService defaultCerParamGenerateService;
    @Autowired
    private ContractSignLogService contractSignLogService;
    @Autowired
    private FundStandCertService fundStandCertService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        // 标准参数生成
        BankVoucherCreatedReq req = defaultCerParamGenerateService.buildReqParams(lendTransBo);
        ICerParamGenerateService analysisService = ServiceSupportUtils.getAnalysisService(cerParamServices,
                BankEnum.valueOf(lendTransBo.getBank()), new ICerParamGenerateService() {});
        // 资方个性化参数处理
        req = analysisService.buildReqParams(req, lendTransBo);
        ContractCreatedRespV2 contractCreatedRespV2 = contractSystemService.voucherContractCreated(req);
        log.info("联合贷凭证生成响应参数,{}", JSONObject.toJSONString(contractCreatedRespV2));
        if (contractCreatedRespV2 == null || CollectionUtils.isEmpty(contractCreatedRespV2.getSnapshotRespList())) {
            return createPausedProcessResult("凭证生成失败，待重试");
        }
        CertConfigBo certConfigBo = fundStandCertService.getCertConfig(
                lendTransBo.getBank(),
                lendTransBo.getAssetId(),
                lendTransBo.getCertTypeEnum().name()
        );
        // 申请成功保存到contractInfo中，状态为INIT
        contractCreatedRespV2.getSnapshotRespList().forEach(snapshotResp -> {
            contractLogService.insertContractLog(lendTransBo, snapshotResp.getTemplateCode());
            // 需要回灌协议系统
            if (certConfigBo != null && certConfigBo.isCertNeedReCharge()) {
                // 插入回灌记录表
                contractSignLogService.insertSelectiveByContractSignLog(lendTransBo.getStageOrderNo(), snapshotResp.getTemplateCode(), lendTransBo.getBank());
            }
        });

        lendTransBo.setContractNames(contractCreatedRespV2.getSnapshotRespList().stream().map(ContractCreatedRespV2.SnapshotResp::getTemplateCode).collect(Collectors.toList()));

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
