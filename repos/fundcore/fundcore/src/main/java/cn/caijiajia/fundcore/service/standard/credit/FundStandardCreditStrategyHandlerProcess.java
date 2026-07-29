package cn.caijiajia.fundcore.service.standard.credit;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundconfig.common.workshop.constant.HbSharePaymentProtocolSceneEnum;
import cn.caijiajia.fundconfig.common.workshop.constant.NoPaymentProtocolHandleEnum;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.contract.scene.ContractSceneService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.credit.sync.ContractNoSyncService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.*;
import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.STRING_CONNECTOR_UNDERLINE;
import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.UPLOAD_INFO;

/**
 * 重资产授信策略处理
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardCreditStrategyHandlerProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    private static String OUT_PUT = "OUTPUT";

    @Autowired
    private ContractNoSyncService contractNoSyncService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Autowired
    private FundConfigService fundConfigService;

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
        buildUploadFacts(processContext, sparklingStrategyOutBo, lendTransBo,
                 lendTransBo.getGuaranteeModel());
        // 订单可能为空，后面需要判断
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getLendForm().getStageOrderNo());

        if (order != null && standardGrayChecker.support(StandardBusinessTypeEnum.REPAY_CHECK.name(), lendTransBo.getBank(), lendTransBo.getUid(), lendTransBo.getAssetId())) {
            log.info("放款流程校验协议号走资金配置中心:{}", lendTransBo.getBizSerial());
            handlerContractNo(lendTransBo, processContext, order);
        } else {
            // 判断是否需要协议号共享
            SparklingStrategyOutBo.FundConfiguration fundConfiguration = sparklingStrategyOutBo.getFundConfiguration();
            if (fundConfiguration != null && CollectionUtils.isNotEmpty(fundConfiguration.getCardNoContractChannel())) {
                Map<String, CreditContractInfo> contractNo = contractNoSyncService.getContractNo(order.getLendCardNo());
                List<CreditContractInfo> creditContractInfoList = fundConfiguration.getCardNoContractChannel().stream().filter(contractNo::containsKey).map(contractNo::get).collect(Collectors.toList());

                if (CollectionUtils.isEmpty(creditContractInfoList) && !fundConfiguration.isNoCardNoContractNoIsSkip()) {
                    lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder().status(StatusEnum.FAIL).retMsg("无协议号").build());
                    processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
                }

                lendTransBo.setCreditContractInfo(!CollectionUtils.isEmpty(creditContractInfoList) ? creditContractInfoList.get(0) : null);
            }
        }

        // 有接口，就通过单独的节点同步
        if (lendTransBo.getCreditContractInfo() != null && fundGatewayAdaptor.getFundGwConfigByKey(order.getFund(), TransCodeEnum.CONTRACT_NO_SYNC) != null) {
            processContext.addFact(FACT_CONTRACT_NO_SYNC, YesNoEnum.YES.name());
        }

        return createSuccessProcessResult();

    }

    /**
     * 通过资金配置中心判断是否需要同步协议号
     *
     * @param lendTransBo
     * @param processContext
     * @param order
     */
    private void handlerContractNo(LendTransBo lendTransBo, ProcessContext<LendTransBo> processContext, StageOrder order) {
        FundConfigFundRepayRule fundConfigFundRepayRule = fundConfigService.getFundConfigFundRepayRule(lendTransBo.getBank(), lendTransBo.getAssetId());
        List<String> hbSharePaymentProtocolScenes = fundConfigFundRepayRule.getFundDeductChannelAndProtocolModule().getHbSharePaymentProtocolScenes();
        if (CollectionUtils.isNotEmpty(hbSharePaymentProtocolScenes) && hbSharePaymentProtocolScenes.contains(HbSharePaymentProtocolSceneEnum.SHARE_IN_LEND.name())) {
            Map<String, CreditContractInfo> contractNo = contractNoSyncService.getContractNo(order.getLendCardNo());
            // 过滤一遍是否有匹配的渠道
            List<CreditContractInfo> creditContractInfoList = fundConfigFundRepayRule.getFundDeductChannelAndProtocolModule().getFundPaymentSignChannelList().stream().filter(contractNo::containsKey).map(contractNo::get).collect(Collectors.toList());
            // 未获取到协议号的处理逻辑
            List<String> noPaymentProtocolHandle = fundConfigFundRepayRule.getFundDeductChannelAndProtocolModule().getNoPaymentProtocolHandle();
            if (CollectionUtils.isEmpty(creditContractInfoList) && noPaymentProtocolHandle.contains(NoPaymentProtocolHandleEnum.SET_LEND_FAILED.name())) {
                lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder().status(StatusEnum.FAIL).retMsg("无协议号").build());
                processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
            }

            // 将协议号填充到上下文
            if (CollectionUtils.isNotEmpty(creditContractInfoList)) {
                lendTransBo.setCreditContractInfo(creditContractInfoList.get(0));
            }
        }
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
