package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.preprocessor;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeHandlerType;
import cn.caijiajia.fundcore.service.fundcore.repay.income.InComeNotifyAdapterService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.adapter.DefaultIncomeNotifyAdapterServiceImpl;
import cn.caijiajia.fundcore.service.fundcore.repay.income.personalized.IncomeNotifyPersonalizedServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.BaseStandIncomeNotifyHandler;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.preprocessor.sceneprehandler.IncomeScenePreHandler;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.scenesorter.StandIncomeBizSceneSorter;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Slf4j
@Component
class StandIncomePreProcessorHandler implements BaseStandIncomeNotifyHandler {


    @Autowired
    private DefaultIncomeNotifyAdapterServiceImpl defaultIncomeNotifyAdapterService;
    @Autowired
    private List<InComeNotifyAdapterService> inComeNotifyAdapterServices;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private List<IncomeScenePreHandler> incomeScenePreHandlers;
    @Autowired
    private IncomeNotifyPersonalizedServiceFactory personalizedServiceFactory;
    @Autowired
    protected StandIncomeBizSceneSorter bizSceneSorter;

    @Override
    public boolean support(StandIncomeNotifyContext context, IncomeNotify oriReq) {
        return false;
    }

    /**
     * 标准入账-前置数据处理器
     * a. 前置预处理器
     *  1. 单期多笔还款，结清后，合并所有还款到本次入账
     * b. 资方个性化更新资方状态
     * c. 入账前置处理（旧的）
     */
    @Override
    public void execute(StandIncomeNotifyContext context, IncomeNotify oriReq) {

        incomeScenePreHandlers.stream().sorted(Comparator.comparingInt(v -> v.preType().getSort())).filter(v -> v.support(context)).forEach(v -> {
            v.hand(context);
        });

        // 资方个性化更新资方状态
        personalizedServiceFactory.updateStagePlanFundStatus(oriReq, context.getStageOrder());

        // 入场场景过滤分类
        // 过滤场景：1.可入账分期计划 2.不可入账（不推送or资方已结清）
        bizSceneSorter.process(context);

        incomeNotifyRunBizFlowBefore(oriReq);

    }


    private void incomeNotifyRunBizFlowBefore(IncomeNotify oriReq) {
        List<InComeNotifyAdapterService> inComeNotifyAdapterServiceList = ServiceSupportUtils.getServices(inComeNotifyAdapterServices, BankEnum.valueOf(oriReq.getBank()));
        if (CollectionUtils.isNotEmpty(inComeNotifyAdapterServiceList)) {
            inComeNotifyAdapterServiceList.get(0).incomeNotifyRunBizFlowBefore(oriReq, StatusEnum.SUCCESS);
        } else if (repayConfigs.getStandardBatchDeductNotifyBanks().contains(oriReq.getBank())) {
            InComeNotifyAdapterService analysisService = ServiceSupportUtils.getAnalysisService(inComeNotifyAdapterServices, BankEnum.valueOf(oriReq.getBank()), defaultIncomeNotifyAdapterService);
            analysisService.incomeNotifyRunBizFlowBefore(oriReq, StatusEnum.SUCCESS);
        }
    }

    @Override
    public boolean ifBase() {
        return true;
    }

    @Override
    public StandIncomeHandlerType handlerType() {
        return StandIncomeHandlerType.PRE_PROCESSOR;
    }
}
