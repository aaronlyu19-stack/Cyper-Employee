package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.*;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendfront.util.BizFLowUtils;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.FlowOrder;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.repayengine.common.constant.BizTypeTag;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Slf4j
@Service
public class PostCusStV3Service extends BizFlowLendService {

    @Autowired
    private FundConfigService fundConfigService;

    @Override
    public String getBizNodeName() {
        return "后置客群策略节点";
    }

    @Override
    @FlowOrder
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        parseCustomerStrategy(context);
        // 初始化还款方式-产品cd映射
        initRepayTypeProductCdMap(context);
        // 通过productCd构建资方支持的借款方案
        LendRouteV3Utils.buildFundRepayTypesByProductCd(context, fundConfigService);
        return createSuccessProcessResult();
    }

    public void parseCustomerStrategy(LendRouteContextV3 context) {
        CustomerStrategyBoV3 customerStrategy = setCustomerStrategy(context);
        setRepayAndStage(customerStrategy, context.getLendRouteBoV3());
    }

    private void initRepayTypeProductCdMap(LendRouteContextV3 context) {
        Map<String, String> repayTypeProductCdMap = context.getLendRouteBoV3().fetchRepayTypeProductCdMap();
        context.getCustomerStrategyV3Bo().getProcessRepayTypes().forEach(x -> repayTypeProductCdMap.put(x.getRepayTypCode(), x.getProductCd()));
    }

    private void setRepayAndStage(CustomerStrategyBoV3 customerStrategy, LendRouteV3Bo lendRouteBoV3) {
        LinkedHashSet<StageBoV3> stages = new LinkedHashSet<>(256);
        LinkedHashSet<RepayTypeBoV3> repayTypes = new LinkedHashSet<>(256);
        Set<Integer> minValueSet = new HashSet<>(64);
        Set<Integer> maxValueSet = new HashSet<>(64);
        List<RepaymentMethodBo> repaymentMethods = customerStrategy.getSourceRepaymentMethodRespList();
        repaymentMethods.forEach(repayType ->
                buildProcessLogic(stages, repayTypes, minValueSet, maxValueSet, repayType, lendRouteBoV3.getBizType(), lendRouteBoV3.getLendSource()));

        //期数集合
        customerStrategy.setProcessSupportStages(new ArrayList<>(stages));
        //还款方式集合
        customerStrategy.setProcessRepayTypes(new ArrayList<>(repayTypes));
        customerStrategy.setMinLendAmount(minValueSet.stream().min(Integer::compareTo).orElse(0));
        customerStrategy.setMaxLendAmount(maxValueSet.stream().max(Integer::compareTo).orElse(customerStrategy.getSourceAvailableLimit()));
    }


    public CustomerStrategyBoV3 setCustomerStrategy(LendRouteContextV3 context) {
        CustomerStrategyBoV3 customerStrategy = context.getCustomerStrategyV3Bo();
        customerStrategy.setSourceRepaymentMethodRespList(BizFLowUtils.transToRepayBoList(customerStrategy.getSourceLoanPlanResp()));
        customerStrategy.setSourceAvailableLimit(customerStrategy.getSourceLoanPlanResp().getAvailableLimit().intValue());
        context.setCustomerStrategyV3Bo(customerStrategy);
        return customerStrategy;
    }


    private void buildProcessLogic(LinkedHashSet<StageBoV3> stages,
                                   LinkedHashSet<RepayTypeBoV3> repayTypes,
                                   Set<Integer> minValueSet,
                                   Set<Integer> maxValueSet,
                                   RepaymentMethodBo repayType,
                                   String bizType,
                                   String lendSource) {

        String productCd = repayType.getProductCd();
        // 直销业务需要重新计算productCd
        if (StringUtils.isBlank(productCd) || LendSourceService.isHbDs(lendSource)) {
            productCd = calcProductCd(repayType.getRepaymentMethodCode(), bizType, lendSource);
        }
        // 如果无法计算到productCd，会过滤掉此还款方式
        if (StringUtils.isBlank(productCd)) {
            LELog.warn(log, null, () -> String.format("营销方案没有返回productCd.还款方式:%s,bizType:%s", repayType.getRepaymentMethodName(), bizType));
            return;
        }
        List<StageBoV3> stageBoV3List = Lists.newArrayList();

        //主选方案
        if (!CollectionUtils.isEmpty(repayType.getRecommendedPeriodList())) {
            repayType.getRecommendedPeriodList().forEach(stage -> {
                stages.add(transToStageBoV3(stage));
                stageBoV3List.add(transToStageBoV3(stage));
                minValueSet.add(stage.getLoanAmountLimitMin());
                maxValueSet.add(stage.getLoanAmountLimitMax());
            });
        }

        //备选方案
        if (!CollectionUtils.isEmpty(repayType.getOptionalPeriodList())) {
            repayType.getOptionalPeriodList().forEach(stage -> {
                stages.add(transToStageBoV3(stage));
                stageBoV3List.add(transToStageBoV3(stage));
                minValueSet.add(stage.getLoanAmountLimitMin());
                maxValueSet.add(stage.getLoanAmountLimitMax());
            });
        }
        //还款方式
        RepayTypeBoV3 repayTypeBo = new RepayTypeBoV3();
        repayTypeBo.setRepayTypCode(repayType.getRepaymentMethodCode());
        repayTypeBo.setRepayTypName(repayType.getRepaymentMethodName());
        repayTypeBo.setRemark(repayType.getRemark());
        repayTypeBo.setCornerMark(repayType.getCornerMark());
        repayTypeBo.setPriority(repayType.getPriority());
        repayTypeBo.setStageBoV3List(stageBoV3List);
        repayTypeBo.setProductCd(productCd);
        repayTypes.add(repayTypeBo);
    }

    /**
     * 暂不兼容各种产品的提高版「{product}_SUPER」
     */
    private String calcProductCd(String repayType, String bizType, String lendSource) {
        return LEUtils.suppressException(() -> {
            if (!RepaymentEnum.isRepayAny(repayType) && !RepaymentEnum.isRepayByStagePlan(repayType)) {
                return null;
            }
            String bizTypeTag = RepaymentEnum.isRepayAny(repayType) ? BizTypeTag.REPAY_ANY : null;
            BizTypeCode bizTypeCode = calcBizType(bizType);
            return BizTypeToProductCdConverter.calcProductCd(null, bizTypeCode, null, bizTypeTag, lendSource);
        }, null, "丘比特路由入参productCd计算发生异常");
    }

    private BizTypeCode calcBizType(String bizType) {
        if (StringUtils.isBlank(bizType)) {
            throw ExceptionUtils.newClientException(ErrorRspCode.ENUM_CONVERT_EXCEPTION, BizTypeCode.class.getSimpleName(), bizType);
        }
        return EnumUtils.safetyConvert(BizTypeCode.class, bizType);
    }

    private StageBoV3 transToStageBoV3(PeriodBo periodBo) {
        StageBoV3 stageBoV3 = new StageBoV3();
        stageBoV3.setMin(periodBo.getLoanAmountLimitMin());
        stageBoV3.setMax(periodBo.getLoanAmountLimitMax());
        stageBoV3.setStage(periodBo.getPeriodCode());
        stageBoV3.setCornerMark(periodBo.getCornerMark());
        stageBoV3.setRecommendRemark(periodBo.getRecommendRemark());
        stageBoV3.setPriority(periodBo.getPriority());
        return stageBoV3;
    }


}
