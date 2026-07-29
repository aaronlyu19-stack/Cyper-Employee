package cn.caijiajia.repayengine.service.dcp.service;

import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.ProductGroupEnum;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/10/28
 */
@Slf4j
@Service
public class DcpLoanCoreService {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private LoanCoreQueryService loanCoreQueryService;

    @Autowired
    private ProductMappingService productMappingService;

    public List<StageOrderWrapper> fetchStageOrderWrapperList(String uid, List<RepayTrialPlanListComponent> repayTrialPlanListComponentList, List<StageOrderStatus> stageOrderStatusList) {
        return fetchStageOrderWrapperList(uid,
                repayTrialPlanListComponentList.stream()
                        .map(RepayTrialPlanListComponent::getStagePlanRepayComponentList)
                        .flatMap(Collection::stream)
                        .map(StagePlanRepayComponent::getStageOrderNo)
                        .distinct()
                        .collect(Collectors.toList()),
                repayTrialPlanListComponentList.stream()
                        .map(RepayTrialPlanListComponent::getStagePlanRepayComponentList)
                        .flatMap(Collection::stream)
                        .map(StagePlanRepayComponent::getStagePlanNo)
                        .distinct()
                        .collect(Collectors.toList()),
                stageOrderStatusList);
    }

    public List<StageOrderWrapper> fetchStageOrderWrapperList(String uid, List<String> stageOrderNoList, List<String> stagePlanNoList, List<StageOrderStatus> stageOrderStatusList) {
        List<StageOrderWrapper> stageOrderWrapperList = simpleFetchStageOrderWrapperList(uid, stageOrderNoList, stagePlanNoList, stageOrderStatusList);

        // 判断分期必须属于同一个账期才可以还款
        for (StageOrderWrapper stageOrderWrapper : stageOrderWrapperList) {
            List<String> billCycleList = stageOrderWrapper.getStagePlanList().stream()
                    .map(StageOrderWrapper.StagePlan::getBillCycle).distinct().collect(Collectors.toList());
            // 每个订单的当前剩余应还款金额（仅就本次还款申请而言）

            if (CollectionUtils.isEmpty(billCycleList) || billCycleList.size() > 1) {
                throw REExceptionUtils.newClientException(ErrorCode.BILLS_NOT_EXIST_OR_NOT_SUPPORT,
                        stageOrderWrapper.getStageOrderNo());
            }
            stageOrderWrapper.setBillCycle(billCycleList.get(0));
        }
        if (CollectionUtils.isEmpty(stageOrderWrapperList)) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_TRIAL_BILL_ORDER_NOT_FOUND.getMsg() + " : " + JSON.toJSONString(stageOrderNoList), stagePlanNoList));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_BILL_ORDER_NOT_FOUND);
        }
        return stageOrderWrapperList;
    }

    public List<StageOrderWrapper> simpleFetchStageOrderWrapperList(String uid, List<String> stageOrderNoList, List<String> stagePlanNoList, List<StageOrderStatus> stageOrderStatusList) {
        if (CollectionUtils.isEmpty(stageOrderNoList)) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_TRIAL_BILL_ORDER_NOT_FOUND.getMsg() + " : " + JSON.toJSONString(stageOrderNoList), stagePlanNoList));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_BILL_ORDER_NOT_FOUND);
        }
        return loanCoreQueryService.listStageOrderWrapper(uid, stageOrderNoList,
                stagePlanNoList, ContractQueryRangeEnum.BNP.getRange(), Lists.newArrayList(ProductGroupEnum.DCP_GROUP.name()),
                null,
                stageOrderStatusList);
    }

    public List<StageOrderWrapper> queryStageOrderWrapperList(String uid, List<RepayTrialPlanListComponent> repayTrialPlanListComponentList, List<StageOrderStatus> stageOrderStatusList) {
        return queryStageOrderWrapperList(uid,
                repayTrialPlanListComponentList.stream()
                        .map(RepayTrialPlanListComponent::getStagePlanRepayComponentList)
                        .flatMap(Collection::stream)
                        .map(StagePlanRepayComponent::getStageOrderNo)
                        .distinct()
                        .collect(Collectors.toList()),
                repayTrialPlanListComponentList.stream()
                        .map(RepayTrialPlanListComponent::getStagePlanRepayComponentList)
                        .flatMap(Collection::stream)
                        .map(StagePlanRepayComponent::getStagePlanNo)
                        .distinct()
                        .collect(Collectors.toList()),
                stageOrderStatusList);
    }

    public List<StageOrderWrapper> queryStageOrderWrapperList(String uid, List<String> stageOrderNoList, List<String> stagePlanNoList, List<StageOrderStatus> stageOrderStatusList) {
        List<StageOrderWrapper> stageOrderWrapperList = simpleFetchStageOrderWrapperList(uid, stageOrderNoList, stagePlanNoList, stageOrderStatusList);
        if (CollectionUtils.isEmpty(stageOrderWrapperList)) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_TRIAL_BILL_ORDER_NOT_FOUND.getMsg() + " : " + JSON.toJSONString(stageOrderNoList), stagePlanNoList));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_BILL_ORDER_NOT_FOUND);
        }
        return stageOrderWrapperList;
    }
}
