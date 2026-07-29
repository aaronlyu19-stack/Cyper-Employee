package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.gray.IGrayRouteService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialTool;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;


/**
 * @desc: 还款试算数据封装
 * @date: 2019-08-21 11:35
 * @author: lizhenjie
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayTrialBizFlowP010030ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private ConfigFunctions config;

    @Autowired
    private Configs configs;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private IGrayRouteService grayRouteService;

    @Autowired
    private RepayTrialTool repayTrialTool;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_TRIAL_PROCESS_NODE_P010030;
    }

    @Override
    public void destroy() {

    }


    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayContext repayContext = processContext.getRequestParam();
        if (repayContext instanceof RepayTrialContext) {
            RepayTrialContext repayTrialContext = (RepayTrialContext) repayContext;
            List<StageOrderWrapper> stageOrderWrapperList = repayTrialContext.getBo().getStageOrderWrapperList();
            // 不进灰度，直接返回
            if (!repayTrialTool.needRepayTrial(repayTrialContext)) {
                return;
            }

            // 1 需要调用试算  2 需要先判断是否提前结清的资方
            long dadiOrderCount = stageOrderWrapperList.stream().filter(stageOrder -> configFunctions.dadiAsset(stageOrder.getBank())).count();
            if (dadiOrderCount > 0) {
                processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_REPAY_TRIAL_STRATEGY, CommonConst.DADI_ASSET_REPAY_TRIAL_V2);
                if (stageOrderWrapperList.size() != dadiOrderCount) {
                    RE_LOG.error(null, LogPayLoad.of(ErrorCode.DADI_ASSET_REPAY_TRIAL_ORDER_COUNT_ERROR.getMsg(), stageOrderWrapperList.stream()
                            .map(StageOrderWrapper::getOrderNo)
                            .collect(Collectors.toList())));
                    throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.DADI_ASSET_REPAY_TRIAL_ORDER_COUNT_ERROR,
                            "dadiOrderCount:" + dadiOrderCount + ", stageOrderWrapperList.size():" + stageOrderWrapperList.size());
                }
                return;
            }

            long bgRepayTrial = stageOrderWrapperList.stream()
                    .filter(stageOrderWrapper -> config.bgRepayTrial(stageOrderWrapper.getBank()))
                    .filter(stageOrderWrapper -> configs.getFundcoreRepayTrialByEarlySettle().contains(stageOrderWrapper.getBank().name()))
                    .count();

            if (bgRepayTrial > 0 && RepayCategory.isStage(repayTrialContext.getBo().getRepayCategory())) {
                processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_REPAY_TRIAL_STRATEGY, CommonConst.BOTH_SIDES_REPAYTRIAL);
            }
        }
    }


    @Override
    public ProcessResult process(RepayTrialContext repayTrialContext) {
        return createSuccessProcessResult();
    }
}
