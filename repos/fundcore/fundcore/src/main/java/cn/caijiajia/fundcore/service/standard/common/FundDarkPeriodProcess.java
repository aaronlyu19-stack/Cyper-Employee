package cn.caijiajia.fundcore.service.standard.common;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.trans.IDarkCheckTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.FunctionGraySwitchKeyEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.limit.FundLimitRateService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.FunctionGraySwitchUtil;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

/**
 * 黑暗期读取
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundDarkPeriodProcess extends AbstractStandardBizFlowProcess<IDarkCheckTransBo> {

    @Autowired
    private ConfigurationService configurationService;

    @Autowired
    private FundConfigService fundConfigService;

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_DARK, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<IDarkCheckTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }

    @Autowired
    private Configs configs;
    @Autowired
    private FundLimitRateService fundLimitRateService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<IDarkCheckTransBo> processContext, IDarkCheckTransBo context) {
        String bizType = context.getBizSupport().name();

        // 非轻资产授信走放款的黑暗期配置
        if (BizSupportEnum.CREDIT.name().equals(bizType) && !fundConfigService.ifLightAsset(context.getBank())) {
            bizType = BizSupportEnum.LEND.name();
        }
        boolean darkness = configurationService.isDarkness(context.getBank(), context.getAssetId(), bizType);
        if (darkness && !isUnLimitedDarkPeriodByUid(context.getDarkCheckExtInfoMap())) {
            processContext.getFacts().put(getName(), BizFlowStatus.PAUSED.name());
            return createPausedProcessResult(context.getBank() + "资方黑暗期，暂停业务" + context.getBizSupport());
        }

        if (checkDarkLimit(processContext.getFacts(), context)) {
            return createPausedProcessResult(context.getBank() + "资方黑暗期后限流，暂停业务" + context.getBizSupport());
        }
        return createSuccessProcessResult();
    }

    public boolean checkDarkLimit(Map<String, Object> facts, IDarkCheckTransBo context) {
        return facts.containsKey(getName()) && fundLimitRateService.ifLimit(context.getBank(), context.getBizSupport());
    }

    public boolean isUnLimitedDarkPeriodByUid(Map<String, Object> darkCheckExtInfoMap) {
        if (darkCheckExtInfoMap == null) {
            return false;
        }
        String uid = Optional.ofNullable(darkCheckExtInfoMap).map(map -> map.get("uid")).map(String::valueOf).orElse(null);
        if (Strings.isNullOrEmpty(uid)) {
            return false;
        }

        return FunctionGraySwitchUtil.isSwitchOn(FunctionGraySwitchKeyEnum.UNLIMITED_DARK_PERIOD_CONFIG_SWITCH, uid, configs.getFunGrayConfig());
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
