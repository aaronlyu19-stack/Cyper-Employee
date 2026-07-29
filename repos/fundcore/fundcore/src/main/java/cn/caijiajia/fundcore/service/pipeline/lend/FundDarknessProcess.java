package cn.caijiajia.fundcore.service.pipeline.lend;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundPartner;
import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.trans.IDarkCheckTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.FundConfigs;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.FunctionGraySwitchKeyEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.FunctionGraySwitchUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Created by huangshimin on 2019-07-04.
 */
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_LIMITING)
public class FundDarknessProcess extends AutoNameProcess<IDarkCheckTransBo> {

    @Autowired
    private CommonService commonService;

    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private FundConfigs fundConfigs;

    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;

    @Autowired
    private Configs configs;

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_DARK, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<IDarkCheckTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }

    @Override
    protected ProcessResult doProcess(ProcessContext<IDarkCheckTransBo> processContext, IDarkCheckTransBo darkCheckTransBo) {
        String bank = Optional.ofNullable(darkCheckTransBo.getBank()).orElseGet(() -> DbKeyThreadlocalStore.getBankThreadLocal());

        if (FunctionGraySwitchUtil.isSwitchOn(FunctionGraySwitchKeyEnum.FUND_DARK_FROM_FUND_CONFIG_SWITCH, bank, configs.getFunGrayConfig())) {
            String assetId = darkCheckTransBo.getAssetId();
            if (assetId == null) {
                // 如果assetId为空，默认去找
                Map<String, FundsPartner> fundsPartnerMap = fundConfigs.getFundsPartnerMap();
                assetId = fundsPartnerMap.values().stream().filter(FundsPartner::isTotalSwitch)
                        .filter(FundsPartner::isPublishStatus)
                        .filter(fundsPartner -> bank.equals(fundsPartner.getBankCode()))
                        .findFirst()
                        .map(FundsPartner::getAssetId)
                        .orElse(null);
            }
            if (assetId != null) {
                String bizType = Optional.ofNullable(darkCheckTransBo.getBizSupport()).map(BizSupportEnum::name).orElseGet(() -> BizSupportEnum.LEND.name());
                FundConfigFundPartner fundPartnerConfig = fundWorkshopConfigClient.getFundPartnerConfig(darkCheckTransBo.getBank(), darkCheckTransBo.getAssetId());
                // 非轻资产授信走放款的黑暗期配置
                if (BizSupportEnum.CREDIT.name().equals(bizType) && !Objects.equals(fundPartnerConfig.getAssetAttribute(), "lightAsset")) {
                    bizType = BizSupportEnum.LEND.name();
                }
                if (configurationService.isDarkness(bank, assetId, bizType)) {
                    return createPausedProcessResult(bank + "资方黑暗期，暂停业务");
                }
                return createSuccessProcessResult();
            }
        }

        if (commonService.isDarkness(bank)) {
            return createPausedProcessResult(bank + "资方黑暗期，暂停业务");
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
