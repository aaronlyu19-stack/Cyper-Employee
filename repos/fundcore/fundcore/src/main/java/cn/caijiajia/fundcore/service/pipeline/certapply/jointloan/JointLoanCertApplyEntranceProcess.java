package cn.caijiajia.fundcore.service.pipeline.certapply.jointloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.esign.common.bo.SceneTemplateResp;
import cn.caijiajia.esign.common.bo.StaticMappingRuleResp;
import cn.caijiajia.esign.common.enums.JointModelEnum;
import cn.caijiajia.fundcore.bo.cert.config.CertConfigBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.contract.ContractSystemService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.service.standcert.FundStandCertService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.aliyun.openservices.shade.com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.cert.StandCertApplyProcessFactConstant.NEED_GENERATE_CONTRACT;

/**
 * @author 黄士民
 * @date 2025/9/18 15:52
 */
@Slf4j
@Component
public class JointLoanCertApplyEntranceProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    private static final Map<String, String> FUND_UPLOAD_TYPE = new HashMap<>();
    private static final List<String> needSendFundUploadResult = Lists.newArrayList(BankEnum.ZYCFCV6.name());
    private static final List<String> needFileTransferNotifyQuery = Lists.newArrayList();

    @Autowired
    private JointLoanService jointLoanService;

    private static final String FILE_TYPE = "contract";

    static {
        FUND_UPLOAD_TYPE.put(BankEnum.AIBANK.name(), "sftp");
        FUND_UPLOAD_TYPE.put(BankEnum.ZYCFCV6.name(), "http2");
        FUND_UPLOAD_TYPE.put(BankEnum.FBHYBANK.name(), "sftp");
    }

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        String bank = lendTransBo.getBank();
        String uploadType = FUND_UPLOAD_TYPE.get(bank);
        processContext.addFact(DecisionInputConstant.CONTRACT_TRANSFER_TYPE, uploadType);
        processContext.addFact(DecisionInputConstant.UPLOAD_TRANSFER_TYPE, uploadType);
        processContext.addFact(DecisionInputConstant.CONTRACT_INFO_NEED_FOR_UPLOAD,YesNoEnum.YES.name());
        if (needSendFundUploadResult.contains(bank)) {
            processContext.addFact(DecisionInputConstant.FACT_NEED_FILE_TRANSFER_NOTIFY, YesNoEnum.YES);
        }
        if (needFileTransferNotifyQuery.contains(bank)) {
            processContext.addFact(DecisionInputConstant.FACT_NEED_FILE_TRANSFER_NOTIFY_QUERY, YesNoEnum.YES);
        }
        // 优先查询凭证的模板
        SceneTemplateResp sceneTemplateResp = jointLoanService.getJointLoanCertStaticMappingRule(lendTransBo, processContext.getFacts());
        if (sceneTemplateResp == null) {
            return createPausedProcessResult("获取凭证模版异常！");
        }
        SparklingStrategyOutBo.FileGenerateConfig fileGenerateConfig = new SparklingStrategyOutBo.FileGenerateConfig();
        fileGenerateConfig.setActionPhase(BizSupportEnum.COMM_CERT_APPLY.name());
        fileGenerateConfig.setTimePhase(BizFlowFactsConstants.AFTER);
        fileGenerateConfig.setFileType(FILE_TYPE);
        fileGenerateConfig.setTransferType(uploadType);
        // 构建 FileNameConfig 列表: templateCode 作为 key, fundFileName 作为 value
        SparklingStrategyOutBo.FileNameConfig fileNameConfig = new SparklingStrategyOutBo.FileNameConfig();
        fileNameConfig.setFileNameKey(sceneTemplateResp.getTemplateCode());
        fileNameConfig.setFileNameValue(sceneTemplateResp.getFundFileName());
        fileGenerateConfig.setFileNameConfigs(Lists.newArrayList(fileNameConfig));
        processContext.addFact(BizFlowFactsConstants.ACTION_PHASE_KEY, fileGenerateConfig.getActionPhase());
        processContext.addFact(BizFlowFactsConstants.TIME_PHASE_KEY, fileGenerateConfig.getTimePhase());
        String uploadInfoKey = fileGenerateConfig.getActionPhase() + BizFlowFactsConstants.STRING_CONNECTOR_UNDERLINE + fileGenerateConfig.getTimePhase() + BizFlowFactsConstants.STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.UPLOAD_INFO;
        processContext.addFact(uploadInfoKey, Lists.newArrayList(fileGenerateConfig));

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
