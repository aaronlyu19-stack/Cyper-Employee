package cn.caijiajia.accountingoperation.bizflow.manualdeduct.trail;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.AccountingoperationConstants;
import cn.caijiajia.accountingoperation.constant.BusinessTypeEnum;
import cn.caijiajia.accountingoperation.constant.StageOrderStatusEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ApiChannelEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.accountingoperation.domain.ManualDeductionFlow;
import cn.caijiajia.accountingoperation.domain.ManualDeductionFlowExample;
import cn.caijiajia.accountingoperation.mapper.ManualDeductionFlowMapper;
import cn.caijiajia.accountingoperation.service.CheckCommonService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.common.vo.RepayOrderVo;
import cn.caijiajia.repayfront.common.vo.StagePlanVo;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 人工扣款试算前置校验处理器
 * <p>
 * 在人工扣款试算前执行各项业务规则校验，包括：
 * 1. 校验分期还款状态，不允许扣款中的分期进行试算
 * 2. 校验试算日期，某些资方不支持非当日试算
 * 3. 校验API渠道订单打包规则
 * 4. 校验甜橙渠道特殊规则
 * 5. 校验大地资方订单打包规则
 * 6. 调用repayfront进行规则校验
 * </p>
 *
 * @author Mr.Wang
 * @date 2021-08-02
 */
@Service("manualDeductTrailPreCheckProcess")
@Slf4j
public class ManualDeductTrailPreCheckProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {
    @Autowired
    private CheckCommonService checkCommonService;

    @Autowired
    private Configs configs;

    @Autowired
    private ManualDeductionFlowMapper manualDeductionFlowMapper;

    /**
     * 执行试算前置校验流程
     * <p>
     * 主要校验内容：
     * 1. 校验分期状态，不允许还款中的分期进行试算
     * 2. 校验试算日期，需要资方试算的订单不支持非当日试算
     * 3. 校验API订单打包规则：不同API渠道不可打包，API与非API订单不可打包
     * 4. 校验结清试算规则：甜橙不支持结清试算
     * 5. 校验甜橙订单特殊规则：未处理完成的订单不能重复提交，需勾选全部逾期和当天到期的分期
     * 6. 校验大地资方订单打包规则：大地订单不能和非大地订单打包试算
     * 7. 调用repayfront进行规则校验
     * </p>
     *
     * @param processContext 流程上下文
     * @param manualDeductContext 人工扣款上下文，包含订单信息、试算请求等
     * @return 处理结果
     */
    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        String deductTag = manualDeductContext.getTrailReq().getDeductTag();
        List<OrdersInfo> ordersInfoList = manualDeductContext.getOrdersInfoList();
        List<TrailOrderInfo> trailOrderInfoList = manualDeductContext.getTrailReq().getTrailOrderInfoList();

        //存在扣款中的分期，不支持试算
        ordersInfoList.forEach(ordersInfo -> {
            ordersInfo.getPlanInfoList().forEach(planInfo -> {
                if(StageOrderStatus.THIRD_PAYING.name().equals(planInfo.getLendStatus())){
                    throw new CjjClientException(12001, "分期：" + planInfo.getStagePlanNo() + "还款中,订单:"+ordersInfo.getOrderNo()+"无法发起扣款试算");
                }

            });
        });
        //1. 若试算日期不为当日，则需判断当前订单所属的资方是否调用资方试算。
        ordersInfoList.forEach(item -> {
            if (CollectionUtils.isNotEmpty(configs.getEarlySettleTrialBankConfig())
                    && configs.getEarlySettleTrialBankConfig().contains(item.getBank())
                    && DateUtil.compareDate(manualDeductContext.getTrailReq().getTrailDate(), new Date()) != 0) {
                throw new CjjClientException(12001, "订单：" + item.getOrderNo() + "不支持非当日试算");
            }
        });
        //2.api与非api订单不可打包试算
        Set<String> apiAssetChannels = ordersInfoList
                .stream()
                .filter(item -> BusinessTypeEnum.API_ASSET.name().equals(item.getBusinessType()))
                .map(OrdersInfo::getChannel).collect(Collectors.toSet());
        Set<String> loanChannels = manualDeductContext.getOrdersInfoList().stream().filter(item -> !BusinessTypeEnum.API_ASSET.name().equals(item.getBusinessType())).map(OrdersInfo::getChannel).collect(Collectors.toSet());
        if (apiAssetChannels.size() > 1) {
            throw new CjjClientException(12001, "不同API渠道接入订单不可一起试算");
        }
        if (apiAssetChannels.size() > 0 && loanChannels.size() > 0) {
            throw new CjjClientException(12001, "api与非api订单不可打包试算");
        }
        //3.逾期试算不可以包含未到期分期
//        if (DeductTagEnum.O.name().equals(deductTag)) {
//            trailOrderInfoList.forEach(it -> {
//                if (DateUtil.compareDate(planInfoMap.get(it.getStagePlanNo()).getRepaymentDate(), new Date()) > 0
//                        && AccountingoperationConstants.STATUS_LENDING_EXCEED.contains(planInfoMap.get(it.getStagePlanNo()).getLendStatus())) {
//                    throw new CjjClientException(12001, "逾期试算不可以包含未到期分期");
//                }
//            });
//        }
        //4. 甜橙不支持结清试算
        if (DeductTagEnum.A.name().equals(deductTag)) {
            if (manualDeductContext.getOrdersInfoList().stream().anyMatch(it -> ApiChannelEnum.TCJR.name().equals(it.getChannel()))) {
                throw new CjjClientException(12001, "甜橙不支持结清试算");
            }
            //需要资方试算的订单只允许还逾期或者提前结清
  /*          ordersInfoList.forEach(item -> {
                if (CollectionUtils.isNotEmpty(configs.getEarlySettleTrialBankConfig())
                        && configs.getEarlySettleTrialBankConfig().contains(item.getBank())) {
                    List<TrailOrderInfo> trailOrderInfos = trailOrderInfoListMap.get(item.getOrderNo());
                    boolean unDueTermList = trailOrderInfos.stream().anyMatch(it->
                            DateUtil.compareDate(planInfoMap.get(it.getStagePlanNo()).getRepaymentDate(), new Date())>0);
                    boolean dueTermList = trailOrderInfos.stream().anyMatch(it->
                            DateUtil.compareDate(planInfoMap.get(it.getStagePlanNo()).getRepaymentDate(), new Date())<=0);

                    if(unDueTermList && dueTermList){
                        throw new CjjClientException(12001, "订单：" + item.getOrderNo() + "需要资方试算，只允许还逾期或者提前结清");
                    }
                }
            });*/

        }

        List<OrdersInfo> tcjrOrders = ordersInfoList.stream()
                .filter(ordersInfo -> ApiChannelEnum.TCJR.name().equals(ordersInfo.getChannel()))
                .distinct()
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(tcjrOrders)) {
            // 5.校验甜橙订单-未处理完成的同订单号不能重复提交
            // 待处理状态
            List<String> statusList = Lists.newArrayList(cn.caijiajia.accountingoperation.common.constants.Constants.Status.INIT,
                    cn.caijiajia.accountingoperation.common.constants.Constants.Status.PRE_LOCK,
                    cn.caijiajia.accountingoperation.common.constants.Constants.Status.PROCESSING);
            ManualDeductionFlowExample example = new ManualDeductionFlowExample();
            example.createCriteria()
                    .andOrderNoIn(tcjrOrders.stream().map(OrdersInfo::getOrderNo).collect(Collectors.toList()))
                    .andStatusIn(statusList);
            List<ManualDeductionFlow> manualDeductionFlows =manualDeductionFlowMapper.selectByExample(example);
            if (CollectionUtils.isNotEmpty(manualDeductionFlows)) {
                String collect = manualDeductionFlows.stream().map(ManualDeductionFlow::getOrderNo).distinct().collect(Collectors.joining(","));
                throw new CjjClientException(9999, String.format("订单号【%s】正在处理中，请勿重复提交", collect));
            }

            // 6.校验甜橙订单-所选甜橙订单要包含全部逾期和当天到期的分期
            tcjrOrders.forEach(ordersInfo -> {
                // 甜橙逾期和当天到期的分期
                List<OrdersInfo.PlanInfo> overDuePlanList = ordersInfo.getPlanInfoList().stream()
                        .filter(it -> (StageOrderStatusEnum.EXCEED.name().equals(it.getLendStatus())
                                || StageOrderStatusEnum.LENDING.name().equals(it.getLendStatus()))
                                && cn.caijiajia.accountingoperation.util.DateUtil.compareDate(it.getRepaymentDate(), new Date()) <=0
                        ).collect(Collectors.toList());
                if(CollectionUtils.isNotEmpty(overDuePlanList)){
                    // 页面提交的分期
                    List<String> collect = trailOrderInfoList.stream().map(TrailOrderInfo::getStagePlanNo).collect(Collectors.toList());
                    // 订单的预期和当天到期的分期
                    List<String> collect1 = overDuePlanList.stream()
                            .map(OrdersInfo.PlanInfo::getStagePlanNo)
                            .collect(Collectors.toList());
                    if(collect1.size() > collect.size()){
                        throw new CjjClientException(9999, "甜橙渠道订单-需要勾选全部逾期和当天到期的分期");
                    }
                }
            });
        }

        // 7.大地的资方订单不能和非大地的订单打包试算
        List<String> bankCollect = ordersInfoList.stream().map(OrdersInfo::getBank).distinct().collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(bankCollect) && bankCollect.size() > 1){
            if(bankCollect.contains(BankEnum.CCICBANK.name())){
                throw new CjjClientException(9999, "大地的资方订单不能和非大地的订单打包试算");
            }
        }

        //8. 调repayfront 进行规则校验
        if (!manualDeductContext.getTrailReq().isSkipCheckRepayfront()) {
            log.debug("试算调repayfront 进行规则校验");
            trailCallRepayFront(manualDeductContext, manualDeductContext.getTrailReq().getTrailOrderInfoList());
        }
        return createSuccessProcessFlag(processContext, "trailPreCheck", "Y");
    }


    /**
     * 试算阶段调用repayfront进行规则校验
     * <p>
     * 将订单和分期信息转换为RepayOrderVo格式，
     * 调用repayfront服务进行还款规则校验
     * </p>
     *
     * @param manualDeductContext 人工扣款上下文
     * @param checkOrderInfoList 待校验的订单分期列表
     */
    private void trailCallRepayFront(ManualDeductContext manualDeductContext, List<TrailOrderInfo> checkOrderInfoList) {
        Map<String, OrdersInfo> ordersInfoMap = manualDeductContext.getOrdersInfoMap();
        Map<String, OrdersInfo.PlanInfo> planInfoMap = manualDeductContext.getPlanInfoMap();
        Map<String, List<TrailOrderInfo>> listMap = checkOrderInfoList.stream().collect(Collectors.groupingBy(TrailOrderInfo::getOrderNo));

        List<RepayOrderVo> repayOrderVoList = new ArrayList<>();
        listMap.forEach((k, v) -> {
            RepayOrderVo vo = new RepayOrderVo();
            vo.setUid(ordersInfoMap.get(k).getUid());
            vo.setOrderNo(k);
            vo.setAssetId(ordersInfoMap.get(k).getAssetId());
            vo.setBank(ordersInfoMap.get(k).getBank());
            List<StagePlanVo> stagePlanVos = v.stream().map(it -> {
                StagePlanVo planVo = new StagePlanVo();
                planVo.setPlanNo(it.getStagePlanNo());
                planVo.setStageNo(planInfoMap.get(it.getStagePlanNo()).getStageNo());
                return planVo;
            }).collect(Collectors.toList());
            vo.setStagePlanVos(stagePlanVos);
            repayOrderVoList.add(vo);
        });
        log.debug("manualDeductTrailPreCheckProcess, 试算提交调用repayCheckV2, 请求参数 = {}", JSON.toJSONString(repayOrderVoList));
        checkCommonService.callRepayFront(RepayWay.MANUAL_DEDUCT, repayOrderVoList);
    }

    /**
     * 获取当前业务流程节点
     *
     * @return 当前业务流程节点枚举
     */
    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductTrailPreCheckProcess;
    }
}
