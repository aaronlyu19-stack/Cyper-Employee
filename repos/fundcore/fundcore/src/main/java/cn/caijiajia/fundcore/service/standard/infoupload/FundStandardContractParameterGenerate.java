package cn.caijiajia.fundcore.service.standard.infoupload;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.*;
import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.STRING_CONNECTOR_UNDERLINE;
import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.UPLOAD_INFO;

/**
 * @author yuboyang
 * @date 2023/1/17
 */
@Slf4j
@Service
public class
FundStandardContractParameterGenerate extends AbstractStandardBizFlowProcess<LendTransBo> {
    private static final String OUT_PUT = "OUTPUT";

    @Autowired
    private CommonConfigs commonConfigs;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        SparklingStrategyOutBo sparklingStrategyOutBo = new SparklingStrategyOutBo();
        String bank = lendTransBo.getBank();
        List<SparklingStrategyOutBo.FileGenerateConfig> fileGenerateConfigList = commonConfigs.getFundcoreContractParamGenerateConfig().get(bank);
        log.info("配置取数参数为:{}", fileGenerateConfigList);
        if (!CollectionUtils.isEmpty(fileGenerateConfigList)) {
            sparklingStrategyOutBo.setFileGenerateConfigs(fileGenerateConfigList);
            // 资料上传输入项产出
            buildUploadFacts(processContext, sparklingStrategyOutBo);
        }
        if (ObjectUtils.isEmpty(sparklingStrategyOutBo)) {
            return createErrorProcessResult("参数取值为空");
        }
        return createSuccessProcessResult();

    }

    /**
     * 设置文件上传节点和上传的资料内容
     *
     * @param processContext         上下文
     * @param sparklingStrategyOutBo 策略
     */
    public void buildUploadFacts(ProcessContext processContext, SparklingStrategyOutBo sparklingStrategyOutBo) {
        Map<String, List<SparklingStrategyOutBo.FileGenerateConfig>> fileUploadConfig = sparklingStrategyOutBo.getFileGenerateConfigs().stream()
                .collect(Collectors.groupingBy(fileGenerateConfig -> fileGenerateConfig.getActionPhase() + STRING_CONNECTOR_UNDERLINE + fileGenerateConfig.getTimePhase()));

        // 授信前输入项设置
        if (fileUploadConfig.containsKey(BizSupportEnum.CREDIT.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.BEFORE)) {
            processContext.addFact(CREDIT_BEFORE_UPLOAD_INFO_FLAG, YesNoEnum.YES.name());
            processContext.addFact(BizSupportEnum.CREDIT.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.BEFORE + STRING_CONNECTOR_UNDERLINE + UPLOAD_INFO,
                    fileUploadConfig.get(BizSupportEnum.CREDIT.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.BEFORE));
        }
        // 授信后输入项设置
        if (fileUploadConfig.containsKey(BizSupportEnum.CREDIT.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.AFTER)) {
            processContext.addFact(CREDIT_AFTER_UPLOAD_INFO_FLAG, YesNoEnum.YES.name());
            processContext.addFact(BizSupportEnum.CREDIT.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.AFTER + STRING_CONNECTOR_UNDERLINE + UPLOAD_INFO,
                    fileUploadConfig.get(BizSupportEnum.CREDIT.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.AFTER));
        }
        // 放款前输入项设置
        if (fileUploadConfig.containsKey(BizSupportEnum.LEND.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.BEFORE)) {
            processContext.addFact(LEND_BEFORE_UPLOAD_INFO_FLAG, YesNoEnum.YES.name());
            processContext.addFact(BizSupportEnum.LEND.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.BEFORE + STRING_CONNECTOR_UNDERLINE + UPLOAD_INFO,
                    fileUploadConfig.get(BizSupportEnum.LEND.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.BEFORE));
        }
        // 放款后输入项设置
        if (fileUploadConfig.containsKey(BizSupportEnum.LEND.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.AFTER)) {
            processContext.addFact(LEND_AFTER_UPLOAD_INFO_FLAG, YesNoEnum.YES.name());
            processContext.addFact(BizSupportEnum.LEND.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.AFTER + STRING_CONNECTOR_UNDERLINE + UPLOAD_INFO,
                    fileUploadConfig.get(BizSupportEnum.LEND.name() + STRING_CONNECTOR_UNDERLINE + BizFlowFactsConstants.AFTER));
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}

