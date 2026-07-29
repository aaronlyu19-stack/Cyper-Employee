package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.coupon.common.constants.CouponStatus;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.client.feign.AccountClient;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.resp.RepayTrialRespV3;
import cn.caijiajia.repayengine.common.vo.OrderRepayTrial;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBoV3;
import cn.caijiajia.repayengine.domain.bo.wrapper.AccountWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV3Tool;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.trial.IRepayTrialPerformer;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * @description: 还款试算
 * @author: wuqingwu
 * @create: 2024/04/01 14:04
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE120001)
public class RepayApplyBizFlowPE120001ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);
    @Autowired
    private RepayTrialV3Tool repayTrialV3Tool;

    @Autowired
    private CouponClient couponClient;

    @Autowired
    private AccountClient accountClient;

    @Autowired
    private IRepayTrialPerformer repayTrialPerformer;


    @Autowired
    private IRepayCommonTrialService repayCommonTrialService;


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE120001;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            repayContext.setMessage(e.getMessage());
            RE_LOG.warn(e, "还款试算并保存还款试算单「PE120001」异常");
            return createErrorProcessResult(repayContext.getMessage());
        }

        return createSuccessProcessResult();
    }

    private void dealProcess(RepayApplyContext repayContext) {
        //构建账期制还款试算对象
        RepayTrialBoV3 repayTrialBo = initRepayTrialBoV3(repayContext);
        //更新账期号，保存在repay_apply扩展域。
        refreshBillCycle(repayContext,repayTrialBo.getBillNoList());
        //调用底层算费系统进行还款试算，试算结果 BY 优惠券分组，此处返回的 Map 实际已过滤，只剩下用户选定的那一种支付组合
        Map<String, RepaymentTrialRespV3> repaymentTrialRespV3Map = repayTrialPerformer.repayTrial4Bill(repayTrialBo);

        //校验试算结果参数
        checkTrialResult(repayTrialBo.getOrderRepayTrialList());

        //根据试算结果再次更新订单信息，
        repayTrialV3Tool.refreshRepayTrialBoOrderInfo(repayTrialBo);

        //解析还款试算的结果
        RepayTrialRespV3 repayTrialRespV3 = repayTrialV3Tool.convert2RepayTrialRespV3(repayTrialBo, repaymentTrialRespV3Map, null);
        repayContext.setRepayTrialRespV3(repayTrialRespV3);

        //选择用户制定的支付方式组合进行解析
        RepaymentTrialRespV3 repaymentTrialRespV3 = repaymentTrialRespV3Map.get(repayTrialBo.getRepayCouponKey());

        //获取各订单的非优惠券、非折扣券支付方式和支付详情
        repayTrialV3Tool.refreshOrderPayTrialResultList(repayTrialBo, repaymentTrialRespV3);

        //BY 订单合并用户选择的组合支付方式
        repayContext.setStageOrderTrialResultList(repayTrialBo.getStageOrderTrialResultList());

        //保存还款试算结果
        repayCommonTrialService.saveTrialResultV3(repayTrialBo);
    }

    private void checkTrialResult(List<OrderRepayTrial> orderRepayTrialList) {
        List<OrderRepayTrial.StageRepayTrial> repayStageTrialList = orderRepayTrialList.stream().map(OrderRepayTrial::getPlanRepayTrialList)
                .flatMap(Collection::stream)
                .filter(item -> StringUtils.isBlank(item.getRepayScene()))
                .collect(Collectors.toList());
        //如果存在还款场景字段为空的则抛异常
        if(CollectionUtils.isNotEmpty(repayStageTrialList)){
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_ERROR, repayStageTrialList.get(0).getStagePlanNo());
        }
    }


    /**
     * 初始化还款试算的处理对象
     */
    private RepayTrialBoV3 initRepayTrialBoV3(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        RepayTrialBoV3 repayTrialBo = RepayTrialBoV3.builder()
                .uid(repayApplyBo.getUid())
                .bizSerial(repayApplyBo.getBizSerial())
                .repayApplyNo(repayApplyBo.getRepayApplyNo())
                .repayDate(repayApplyBo.getRepayApplyDate())
                .billNoList(getBillNoList(repayContext.getReq()))
                .businessTypeList(Lists.newArrayList(BusinessTypeEnum.ENJOY_PAY,BusinessTypeEnum.FUN_PAY))
                .stageOrderStatusList(Lists.newArrayList(StageOrderStatus.LENDING, StageOrderStatus.EXCEED))
                .repayWay(repayApplyBo.getRepayWay())
                .repayCategory(repayApplyBo.getRepayCategory())
                .repayReqAmount(repayApplyBo.getRepayAmount())
                .repayCouponKey(new StringBuffer(CouponTypeEnum.NONE.name()).append(CommonConst.CHAR_SEPARATOR_DELIMITER).toString())
                .build();
        //（如果请求端有上送分期信息)更新或验证还享花订单/分期信息
        if (CollectionUtils.isNotEmpty(repayContext.getReq().getStageRepayApplyList())) {
            repayTrialBo.setStageOrderNoList(repayContext.getReq().getStageRepayApplyList().stream().map(RepayApplyReq.StageRepayApply::getStageOrderNo).distinct().collect(Collectors.toList()));
            repayTrialBo.setStagePlanNoList(repayContext.getReq().getStageRepayApplyList().stream().map(RepayApplyReq.StageRepayApply::getStagePlanNo).distinct().collect(Collectors.toList()));
        }

        //以请求端上送的分期信息为准更新需要还款的分期信息
        repayTrialV3Tool.refreshRepayTrialBoOrderInfo(repayTrialBo);

        repayTrialBo.setStageOrderWrapperList(repayTrialBo.getStageOrderWrapperList().stream().filter(item -> CollectionUtils.isNotEmpty(item.getStagePlanList())).collect(Collectors.toList()));

        //更新分期对象
        List<String> planNoList = repayTrialBo.getStageOrderWrapperList().stream().map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .map(StageOrderWrapper.StagePlan::getStagePlanNo)
                .distinct().collect(Collectors.toList());
        repayTrialBo.getStageOrderWrapperList().forEach(stageOrderWrapper -> {
            stageOrderWrapper.setPlanInfoList(stageOrderWrapper.getPlanInfoList().stream().filter(item -> planNoList.contains(item.getStagePlanNo())).collect(Collectors.toList()));
        });
        //以请求端上送的支付方式为准更新需要还款的分期信息
        refreshRepayTrialBoV3ByReqPayTool(repayContext, repayTrialBo);
        Map<String,String> extMap = Maps.newHashMap();
        extMap.put(CommonConst.GRAY_FLAG, CommonConst.V4_FLOW);
        repayTrialBo.setExtraMap(extMap);
        return repayTrialBo;
    }



    private List<String> getBillNoList(RepayApplyReq req) {
        if(CollectionUtils.isNotEmpty(req.getBillNoList())){
            return req.getBillNoList();
        }
        if(ObjectUtils.isEmpty(req.getBillCycle())){
            return Lists.newArrayList();
        }
        return Lists.newArrayList(req.getBillCycle());
    }

    /**
     * 保存账期号
     * @param repayContext
     */
    private void refreshBillCycle(RepayApplyContext repayContext, List<String> billNoList) {
        if (MapUtils.isEmpty(repayContext.getBo().getExtInfoMap())) {
            Map<String,String> map = Maps.newHashMap();
            map.put(Constant.BILL_N0_LIST, JSON.toJSONString(billNoList));
            repayContext.getBo().setExtInfoMap(map);
            return;
        }
        repayContext.getBo().getExtInfoMap().put(Constant.BILL_N0_LIST,JSON.toJSONString(billNoList));
    }


    /**
     * 以请求端上送的支付方式为准更新需要还款的优惠券、溢缴款账户
     */
    private void refreshRepayTrialBoV3ByReqPayTool(RepayApplyContext repayContext, RepayTrialBoV3 repayTrialBo) {
        List<CouponWrapper> couponWrapperList = Lists.newArrayList();
        AtomicReference<AccountWrapper> accountWrapperReference = new AtomicReference<>();

        //获取优惠券信息(如有)，目前仅支持使用一个优惠券：
        repayContext.getReq().getPayToolList().forEach(payTool -> {
            if (PayType.isCouponPay(payTool.getPayType()) || PayType.isDeductPay(payTool.getPayType())) {
                //如果用户使用优惠券还款，优惠券不存在则报错，如果优惠券存在，则以优惠券实际可用金额为准进行还款，不以页面传入金额为准
                CouponWrapper couponWrapper = couponClient.getCouponByCouponId(payTool.getPayInstrumentNo());
                if (ObjectUtils.isEmpty(couponWrapper) || !CouponStatus.ACTIVATED.equals(couponWrapper.getStatus())) {
                    log.error(ErrorCode.COUPON_CAN_NOT_BE_USED.getMsg(), payTool.getPayInstrumentNo());
                    throw REExceptionUtils.newClientException(ErrorCode.COUPON_CAN_NOT_BE_USED, payTool.getPayInstrumentNo());
                }
                repayTrialBo.setRepayCouponKey(couponWrapper.getType().name() + CommonConst.CHAR_SEPARATOR_DELIMITER + couponWrapper.getCouponId());
                couponWrapperList.add(couponWrapper);
            }
            if (PayType.isOverPay(payTool.getPayType())) {
                //获取用户溢缴款信息,如果溢缴款账户存在，则以溢缴款全部可用金额为准进行还款，不以页面传入金额为准
                AccountWrapper accountWrapper = accountClient.getActiveDebitOverPayAccountByUid(repayContext.getUid());
                //如果溢缴款账户指定错误，则还款流程报错(不指定则已，如果指定，则需要使用正确的溢缴款账户号)
                if (ObjectUtils.isEmpty(accountWrapper) || !payTool.getPayInstrumentNo().equals(accountWrapper.getAccountNo())) {
                    log.error(ErrorCode.OVER_ACCOUNT_CAN_NOT_BE_USED_WITH_ARGUMENTS.getMsg(), repayContext.getUid(), payTool.getPayInstrumentNo());
                    throw REExceptionUtils.newClientException(ErrorCode.OVER_ACCOUNT_CAN_NOT_BE_USED_WITH_ARGUMENTS, repayContext.getUid(), payTool.getPayInstrumentNo());
                }
                if (!payTool.getPayAmount().equals(accountWrapper.getAvailableBalance())) {
                    log.warn(String.format("请求使用溢缴款金额与溢缴款账户余额不符合，本次还款以账户余额为准进行处理：repayAmount=%s,availableBalance=%s", payTool.getPayAmount(), accountWrapper.getAvailableBalance()));
                }
                accountWrapperReference.set(accountWrapper);
            }
        });
        repayTrialBo.setCouponWrapperList(couponWrapperList);
        repayTrialBo.setAccountWrapper(accountWrapperReference.get());
    }
}
