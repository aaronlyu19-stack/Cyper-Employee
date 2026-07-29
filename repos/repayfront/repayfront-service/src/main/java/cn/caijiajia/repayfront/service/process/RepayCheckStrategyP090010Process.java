package cn.caijiajia.repayfront.service.process;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.repay.RepayCheckModule;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.common.constant.SparklingParamsConstants;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.service.IRepayRuleConfigService;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 还款校验规则策略入参
 * @author: wuqingwu
 * @create: 2023/07/28 10:34
 */
@Slf4j
@Service("repayCheckStrategyP090010")
public class RepayCheckStrategyP090010Process extends BaseBizFlowProcess<RepayOrderBo> {

    @Autowired
    private IFundConfigGather fundConfigGather;
    @Autowired
    private IRepayRuleConfigService repayRuleConfigService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayOrderBo> processContext, RepayOrderBo repayOrderBo) {

        Map<String, Object> routeFactMap = Maps.newHashMap();
        routeFactMap.put(SparklingParamsConstants.UID,repayOrderBo.getUid());
        routeFactMap.put(SparklingParamsConstants.BANK,repayOrderBo.getAssetBank());
        routeFactMap.put(SparklingParamsConstants.ASSET_ID,repayOrderBo.getAssetId());
        routeFactMap.put(SparklingParamsConstants.PRODUCT_CD,repayOrderBo.getProductType());
        routeFactMap.put(SparklingParamsConstants.ORDER_TYPE, RepayCategory.STAGE.name());
        routeFactMap.put(SparklingParamsConstants.ORDER_NO,repayOrderBo.getOrderNo());
        routeFactMap.put(SparklingParamsConstants.PLAN_NO_LIST,repayOrderBo.getRepayPlanBoList().stream().map(StagePlanBo::getStagePlanNo).collect(Collectors.toList()));
        routeFactMap.put(SparklingParamsConstants.SUPPORT_PAYMENT_DEDUCT,checkSupportPayment(repayOrderBo.getAssetBank(),repayOrderBo.getAssetId(), repayOrderBo.getUid()));
        routeFactMap.put(SparklingParamsConstants.CLEAR_REPAY,repayOrderBo.isClearRepay() ? Constants.STRING_Y : Constants.STRING_N);
        routeFactMap.put(SparklingParamsConstants.EARLY_CLEAR_REPAY,repayOrderBo.isEarlyClearRepay() ? Constants.STRING_Y : Constants.STRING_N);
        routeFactMap.put(SparklingParamsConstants.PART_REPAY,repayOrderBo.getRepayPlanBoList().stream().anyMatch(StagePlanBo::isEarlyPartRepay) ? Constants.STRING_Y : Constants.STRING_N);
        processContext.getFacts().putAll(routeFactMap);
        return createSuccessProcessResult();


    }

    private String checkSupportPayment(String assetBank, String assetId, String uid) {
        RepayCheckModule repayCheckModule = repayRuleConfigService.getRepayCheckModule(assetBank, assetId, uid);
        if(repayCheckModule != null && repayCheckModule.getFundSettlePocketDeduction() != null){
            return Boolean.TRUE.equals(repayCheckModule.getFundSettlePocketDeduction()) ? Constants.STRING_Y : Constants.STRING_N;
        }
        //产品已确认 默认true
        return Constants.STRING_Y;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }



}
