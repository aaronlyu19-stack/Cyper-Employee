package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductBillAmtTypeEnum;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.RepaySubComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.common.vo.DeductAmtTypeConfigVo;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.strategy.DeductStrategyOutputBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillBuilder;
import cn.caijiajia.repayengine.service.handler.PayToolsHandler;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.route.decisionroute.repaychannel.DeductChannelStrategyRespParser;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 拆扣款单
 * @author: wuqingwu
 * @create: 2024/04/07 14:59
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160030)
public class RepayApplyBizFlowPE160030ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private PayToolsHandler payToolsHandler;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160030;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "按照策略结果聚合拆扣款单「PE160030」异常");
            throw e;
        }
        return createSuccessProcessResult();

    }

    private void dealProcess(RepayApplyContext repayContext) {

        RepayApplyBo repayApplyBo = repayContext.getBo();
        BaseRepaymentBill repaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());
        RepaymentBillHandleForDcp repaymentBillHandleForDcp = RepaymentBillUtils.safetyRepaymentBillHandle(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillHandleForDcpList());

        //分期明细
        List<StagePlanRepayComponent> stagePlanRepayComponentList = repaymentBillHandleForDcp.fetchUnmergeRepayTrialPlanListComponentList().stream()
                .map(RepayTrialPlanListComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        //支付工具
        List<PayToolItem> payToolItemList = repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getPaymentTypeList();
        PayToolItem payToolItem = payToolItemList.stream().filter(item -> item.getPayType() == PayType.DEBIT_CARD || item.getPayType() == PayType.ALIPAY_SDK
                || item.getPayType() == PayType.ALIPAY_API || item.getPayType() == PayType.WECHAT_PAY
                || item.getPayType() == PayType.AO_OFFLINE_PAY || item.getPayType() == PayType.OVER_PAY)
                .findAny().orElse(payToolItemList.get(0));

        //策略结果对象
        List<DeductStrategyOutputBo> deductChannelStrategyBoList = repaymentBill.getDeductChannelStrategyBoList();
        Map<String,Object> deductAmtMapByType = Maps.newHashMap();
        deductAmtMapByType.put(DeductBillAmtTypeEnum.CUSTOMER_TOTAL.name(),repaymentBill.getRepayAmount());
        deductAmtMapByType.put(DeductBillAmtTypeEnum.PRINCIPAL_TOTAL.name(),calAmt(stagePlanRepayComponentList,ComponentsEnum.PRINCIPAL));
        deductAmtMapByType.put(DeductBillAmtTypeEnum.FEE_TOTAL.name(),calAmt(stagePlanRepayComponentList,ComponentsEnum.FEE));
        deductAmtMapByType.put(DeductBillAmtTypeEnum.EARLY_SETTLE_FEE.name(),calAmt(stagePlanRepayComponentList,ComponentsEnum.EARLY_SETTLE_FEE));
        deductAmtMapByType.put(DeductBillAmtTypeEnum.EARLY_SETTLE_FEE.name(),calAmt(stagePlanRepayComponentList, SubComponentsEnum.WARRANTY_FEE_IN));

        Map<String, DeductAmtTypeConfigVo> deductAmtTypeConfigMap = configs.getDeductAmtTypeConfig();
        //扣款单列表
        List<DeductBill> deductBillList = Lists.newArrayList();
        deductChannelStrategyBoList.sort(Comparator.comparingInt(DeductStrategyOutputBo::getDeductSeqNo));
        for (DeductStrategyOutputBo deductStrategyOutputBo : deductChannelStrategyBoList) {

            //当金额大于0时，无需计算金额。线下还款场景进入该逻辑
            if(deductStrategyOutputBo.getDeductAmount() != null && deductStrategyOutputBo.getDeductAmount() > 0){
                deductBillList.add(DeductBillBuilder.buildDeductBill(deductStrategyOutputBo, repaymentBill, payToolItem, stagePlanRepayComponentList));
                continue;
            }

            deductAmtMapByType.put(DeductBillAmtTypeEnum.PRE_DEDUCT_AMT.name(), deductBillList.stream().mapToInt(DeductBill::getDeductAmount).sum());
            Integer deductBillAmt = DeductChannelStrategyRespParser.calDeductBillAmt(deductAmtMapByType, deductAmtTypeConfigMap.get(deductStrategyOutputBo.getDeductAmtType()).getExpressionString());
            if(deductBillAmt == null){
                RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_SPLIT_AMOUNT_NOT_EQUAL.getMsg(),"计算" + deductStrategyOutputBo.getDeductAmtType()) + "类型金额为空");
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_SPLIT_AMOUNT_NOT_EQUAL);
            }
            deductStrategyOutputBo.setDeductAmount(deductBillAmt);
            deductBillList.add(DeductBillBuilder.buildDeductBill(deductStrategyOutputBo,repaymentBill,payToolItem,stagePlanRepayComponentList));
        }
        //因拆扣款单时按照策略返回的渠道拆，会出现策略输出的成分渠道无成分值，即该成分金额为0，会生成金额为0 的扣款单，此处过滤掉。
        deductBillList = deductBillList.stream().filter(deductBill -> deductBill.getDeductAmount() > 0).collect(Collectors.toList());

        //按照支付工具再次拆分
        List<DeductBill> finishDeductBillList = splitByPayTool(deductBillList,payToolItemList);
        //金额检查及随借随还则不进行限额拆单处理
        checkDeductBillAmount(repaymentBill, finishDeductBillList);
        repayApplyBo.setCurrentDeductBillList(finishDeductBillList);

    }

    /**
     * 按照支付工具拆分扣款单
     * @param deductBillList
     * @param payToolItemList
     * @return
     */
    private List<DeductBill> splitByPayTool(List<DeductBill> deductBillList, List<PayToolItem> payToolItemList) {
        if(payToolItemList.size() == 1){
            return deductBillList;
        }
        if(deductBillList.size() != 1){
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_DEDUCT_BILL_SPLIT_ERROR.getMsg(),"扣款单数量大于1,请排查"));
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DEDUCT_BILL_SPLIT_ERROR);
        }
        String deductBillStr = JSON.toJSONString(deductBillList.get(0));
        List<DeductBill> deductBillRespList = Lists.newArrayList();
        for (PayToolItem payToolItem : payToolItemList){
            DeductBill deductBill = JSON.parseObject(deductBillStr, DeductBill.class);
            deductBill.setDeductBillNo(IDUtils.genUUID());
            deductBill.setDeductAmount(payToolItem.getPayableAmount());
            deductBill.setDeductSeqNo(payToolsHandler.getPayToolPriority(payToolItem.getPayType()));
            deductBill.setPayType(payToolItem.getPayType());
            deductBill.setPayChannel(getPayChannelByPayType(payToolItem.getPayType(),deductBill.getPayChannel()));
            deductBill.setPayInstrumentNo(StringUtils.isNotBlank(payToolItem.getPayNo()) ? payToolItem.getPayNo() : payToolItem.getPayInstrumentNo());
            deductBill.setIncomeSerialNo(deductBill.getDeductBillNo());
            deductBillRespList.add(deductBill);
        }
        return deductBillRespList;
    }

    private PayChannel getPayChannelByPayType(PayType payType,PayChannel payChannel) {
        switch (payType) {
            case DEBIT_CARD:
            case ALIPAY_API:
                return payChannel;
            case WECHAT_PAY:
            case ALIPAY_SDK:
            case AO_OFFLINE_PAY:
                return PayChannel.PAYMENT;
            case OVER_PAY:
            case BALANCE_PAY:
                return PayChannel.ACCOUNT_BALANCE;
            case COUPON_PAY:
            case DEDUCT_PAY:
                return PayChannel.COUPON;
            default:
                return PayChannel.SYSTEM;
        }
    }

    /**
     * 扣款单各项金额校验
     * @param repaymentBill
     * @param deductBillList
     */
    private void checkDeductBillAmount(BaseRepaymentBill repaymentBill, List<DeductBill> deductBillList) {
        int deductBillAmountSum = deductBillList.stream().mapToInt(DeductBill::getDeductAmount).sum();
        int repaymentBillAmount = repaymentBill.getRepayAmount();
        if (deductBillAmountSum != repaymentBillAmount) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_BILL_AMOUNT_ERROR.getMsg(), "deductBillAmountSum:" + deductBillAmountSum + ", repaymentBillAmount:" + repaymentBillAmount));
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_BILL_AMOUNT_ERROR);
        }
    }

    /**
     * 计算成分总金额
     * @param stagePlanRepayComponentList
     * @param componentsEnum
     * @return
     */
    private Integer calAmt(List<StagePlanRepayComponent> stagePlanRepayComponentList, ComponentsEnum componentsEnum) {
        List<RepayComponentInfo> repayComponentInfoList = stagePlanRepayComponentList.stream().map(StagePlanRepayComponent::getRepayComponentInfoList).flatMap(Collection::stream)
                .collect(Collectors.toList());
        return repayComponentInfoList.stream().filter(item -> item.getComponentsEnum() == componentsEnum).mapToInt(RepayComponentInfo::getRepayAmount).sum();
    }

    /**
     * 计算子成分金额
     * @param stagePlanRepayComponentList
     * @param componentsEnum
     * @return
     */
    private Integer calAmt(List<StagePlanRepayComponent> stagePlanRepayComponentList, SubComponentsEnum componentsEnum) {
        List<RepaySubComponentInfo> repayComponentInfoList = stagePlanRepayComponentList.stream()
                .filter(item -> CollectionUtils.isNotEmpty(item.getRepaySubComponentInfoList()))
                .map(StagePlanRepayComponent::getRepaySubComponentInfoList)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        return repayComponentInfoList.stream().filter(item -> item.getComponentsEnum() == componentsEnum).mapToInt(RepaySubComponentInfo::getRepayAmount).sum();
    }
}
