package cn.caijiajia.fundcore.service.standard.creditportrait;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.contract.scene.ContractSceneService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.CREDIT_AFTER_UPLOAD_INFO_FLAG;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.CREDIT_BEFORE_UPLOAD_INFO_FLAG;
import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.STRING_CONNECTOR_UNDERLINE;
import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.UPLOAD_INFO;

/**
 * 重资产授信策略处理
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardCreditPortraitStrategyProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    private static String OUT_PUT = "OUTPUT";
    @Autowired
    private ContractSceneService contractSceneService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        Map<String, Object> facts = processContext.getFacts();
        log.info("放款流程sparkling策略输出：{}", JSON.toJSONString(facts, SerializerFeature.DisableCircularReferenceDetect));
        // 从fact参数中取出策略返回值，并封装到上下文
        SparklingStrategyOutBo sparklingStrategyOutBo = Optional.ofNullable(facts.get(OUT_PUT))
                .map(out -> JSON.parseObject(JSON.toJSONString(out, SerializerFeature.DisableCircularReferenceDetect), SparklingStrategyOutBo.class))
                .orElse(null);

        if (ObjectUtils.isEmpty(sparklingStrategyOutBo)) {
            return createErrorProcessResult("sparkling策略输出为空");
        }
        lendTransBo.setSparklingStrategyOutBo(sparklingStrategyOutBo);

        // 资料上传输入项产出
        buildUploadFacts(processContext, sparklingStrategyOutBo, lendTransBo, lendTransBo.getGuaranteeModel());

        return createSuccessProcessResult();

    }

    /**
     * 根据策略文件上传，设置文件上传节点 和 上传的资料内容
     *
     * @param processContext         上下文
     * @param sparklingStrategyOutBo 策略取数
     */
    public void buildUploadFacts(ProcessContext processContext, SparklingStrategyOutBo sparklingStrategyOutBo,
                                 LendTransBo lendTransBo, String guaranteeModel) {
        List<SparklingStrategyOutBo.FileGenerateConfig> fileGenerateConfigList = contractSceneService
                .assembleContractScene(lendTransBo, guaranteeModel, sparklingStrategyOutBo.getFileGenerateConfigs());
        Map<String, List<SparklingStrategyOutBo.FileGenerateConfig>> fileUploadConfig = fileGenerateConfigList.stream()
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


    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
