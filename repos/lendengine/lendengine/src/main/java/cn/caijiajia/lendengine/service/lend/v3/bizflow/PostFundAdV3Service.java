package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.PeriodAmountMapping;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.FundInfoV3;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.common.bo.StageBoV3;
import cn.caijiajia.lendengine.common.constant.LendNodeName;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import cn.caijiajia.lendengine.lendfront.constants.LFConstants;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.kafka.KafkaTrackUtil;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.FlowOrder;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3FunctionService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import cn.caijiajia.lendengine.service.tracking.TrackingService;
import cn.caijiajia.tradecommon.logmonitor.service.TraceMonitor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.lendengine.lendcommonservice.util.TraceNodeConstants.FUND_ADMISSION;

@Service
@Slf4j
public class PostFundAdV3Service extends BizFlowLendService {

    @Autowired
    LendRouteV3FunctionService functionService;
    @Autowired
    private TrackingService trackingService;

    @Autowired
    private FundConfigService fundConfigService;

    @Override
    public String getBizNodeName() {
        return "准入后置节点";
    }

    @Override
    @FlowOrder
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        doAfterAdmission(processContext, context);
        functionService.syncInvokeSparkingAdProcess(processContext, context);
        TraceMonitor.addStep(context.getLendRouteBoV3().getTraceSerial(), FUND_ADMISSION);
        KafkaTrackUtil.sendCostTimeNode(context.getLendRouteBoV3().getCostTrackBizId(), LendNodeName.DO_ACCESS_NODE, context.getLendRouteBoV3());
        // 打印准入策略后结果埋点
        trackingService.trackingADRecord(context);
        return createSuccessProcessResult();
    }


    public void doAfterAdmission(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        buildStage(context);
        // 预借款做构建分期处理
        if (LeBizUtils.lendRoutePreLend(context.getLendRouteBoV3())) {
            buildRepayTypes(context);
        }
    }

    private void buildRepayTypes(LendRouteContextV3 context) {
        FundInfoV3 fundInfo = context.getFundInfoV3();
        RepayTypeBoV3 planRepayBo = LendRouteV3Utils.buildRepayTypeBoV3(RepaymentEnum.PLAN_REPAY);
        RepayTypeBoV3 anyRepayBo = LendRouteV3Utils.buildRepayTypeBoV3(RepaymentEnum.ANY_REPAY);
        List<RepayTypeBoV3> defaultRepayTypes = new ArrayList<>();
        defaultRepayTypes.add(planRepayBo);
        defaultRepayTypes.add(anyRepayBo);
        for (String bankAssetId : fundInfo.getProcessAfterAdmission()) {
            FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(bankAssetId);
            List<StageBoV3> stageList = lendConfig.getFundBasicConfigModule().getPeriodAmountMapping().stream().map(this::transToStageV3).collect(Collectors.toList());
            if (!ObjectUtils.isEmpty(lendConfig)) {
                planRepayBo.getStageBoV3List().addAll(stageList);
                if (FundConfigService.supportLoanAndPay(lendConfig)) {
                    anyRepayBo.getStageBoV3List().addAll(stageList);
                }
            }
        }
        fundInfo.setAssetRepayTypes(defaultRepayTypes);
    }

    public void buildStage(LendRouteContextV3 context) {
        FundInfoV3 fundInfo = context.getFundInfoV3();
        Integer fundMinLendAmount = null;
        Integer fundMaxLendAmount = null;

        LinkedHashSet<StageBoV3> fundStages = new LinkedHashSet<>(16);
        for (String bankAssetId : fundInfo.getProcessAfterAdmission()) {
            FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(bankAssetId);
            if (!ObjectUtils.isEmpty(lendConfig)) {
                for (PeriodAmountMapping period : lendConfig.getFundBasicConfigModule().getPeriodAmountMapping()) {
                    fundMinLendAmount = findMin(fundMinLendAmount, period);
                    fundMaxLendAmount = findMax(fundMaxLendAmount, period);
                    List<StageBoV3> stageList = lendConfig.getFundBasicConfigModule().getPeriodAmountMapping().stream().map(this::transToStageV3).collect(Collectors.toList());
                    fundStages.addAll(stageList);
                }
            }
        }

        fundInfo.setAssetMaxLendLimit(fundMaxLendAmount);
        fundInfo.setAssetMinLendLimit(fundMinLendAmount);
        fundInfo.setAssetStages(Lists.newArrayList(fundStages.iterator()));

    }

    private StageBoV3 transToStageV3(PeriodAmountMapping period) {
        StageBoV3 stageBoV3 = new StageBoV3();
        stageBoV3.setStage(period.getPeriod());
        stageBoV3.setMin(period.getMinAmt().intValue() * LFConstants.MULTIPLE_BAI);
        stageBoV3.setMax(period.getMaxAmt().intValue() * LFConstants.MULTIPLE_BAI);
        return stageBoV3;
    }


    private Integer findMin(Integer fundMinLendAmount, PeriodAmountMapping period) {
        if (ObjectUtils.isEmpty(fundMinLendAmount)) {
            fundMinLendAmount = period.getMinAmt().intValue() * LFConstants.MULTIPLE_BAI;
        }
        if (!ObjectUtils.isEmpty(period.getMinAmt()) && fundMinLendAmount >= period.getMinAmt().intValue() * LFConstants.MULTIPLE_BAI) {
            fundMinLendAmount = period.getMinAmt().intValue() * LFConstants.MULTIPLE_BAI;
        }
        return fundMinLendAmount;
    }


    private Integer findMax(Integer fundMaxLendAmount, PeriodAmountMapping period) {
        if (ObjectUtils.isEmpty(fundMaxLendAmount)) {
            fundMaxLendAmount = period.getMaxAmt().intValue() * LFConstants.MULTIPLE_BAI;
        }
        if (!ObjectUtils.isEmpty(period.getMaxAmt()) && period.getMaxAmt().intValue() * LFConstants.MULTIPLE_BAI >= fundMaxLendAmount) {
            fundMaxLendAmount = period.getMaxAmt().intValue() * LFConstants.MULTIPLE_BAI;
        }
        return fundMaxLendAmount;
    }


}
