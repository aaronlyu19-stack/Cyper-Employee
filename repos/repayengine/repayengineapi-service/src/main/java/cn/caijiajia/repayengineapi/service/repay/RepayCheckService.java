package cn.caijiajia.repayengineapi.service.repay;

import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengine.common.api.req.SynRepaySubmitReq;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengineapi.bo.*;
import cn.caijiajia.repayengineapi.utils.REExceptionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 还款校验相关
 * @description: 还款校验相关
 * @author: wuqingwu
 * @create: 2024/09/19 09:58
 */
@Slf4j
@Component
public class RepayCheckService {


    /**
     * 提交金额校验
     * @param repayApply 还款对象
     */
    public void repayAmountCheck(RepayApply repayApply){
        //检查所还分期,并获取所有分期的应还款金额总额
        int totalStageAmt = checkAndCalcStagePlanItemAmount(repayApply);
        //检查用户支付方式,并获取所有支付工具的实支付金额总额
        int totalPayToolAmt = checkAndCalcPayToolItemAmount(repayApply);
        //检查用户还款金额
        if (RepayWay.isAoOffline(repayApply.getRepayWay()) && totalStageAmt != repayApply.getRepayAmount()) {
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_APPLY_SUBMIT_AMOUNT_ERROR, repayApply.getRepayAmount(), totalStageAmt);
        }
        if (totalPayToolAmt != repayApply.getRepayAmount()) {
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_APPLY_SUBMIT_AMOUNT_ERROR, repayApply.getRepayAmount(), totalPayToolAmt);
        }
    }

    /**
     * 必传参数校验
     * @param deductInfoBo 扣款信息
     */
    public void repayDeductInfoCheck(DeductInfoBo deductInfoBo){
        if(deductInfoBo != null){
            if(DeductWay.THIRD_PAY_DEDUCT.equals(deductInfoBo.getDeductWayEnum())){
                if(StringUtils.isBlank(deductInfoBo.getDeductBizSerialNo()) || StringUtils.isBlank(deductInfoBo.getDeductChannel())){
                    throw REExceptionUtil.newServerException(ErrorCode.REQUEST_ERROR);
                }
            }
            if(DeductWay.XD_DEDUCT.equals(deductInfoBo.getDeductWayEnum())){
                if(StringUtils.isBlank(deductInfoBo.getBizCode()) || CollectionUtils.isEmpty(deductInfoBo.getPayContractInfos())){
                    throw REExceptionUtil.newServerException(ErrorCode.REQUEST_ERROR);
                }
                if(deductInfoBo.getPayContractInfos().stream().anyMatch(item -> StringUtils.isBlank(item.getContractNo()) || StringUtils.isBlank(item.getPayChannel()))){
                    throw REExceptionUtil.newServerException(ErrorCode.REQUEST_ERROR);
                }
            }
            if(DeductWay.OFFLINE_PAY.equals(deductInfoBo.getDeductWayEnum())){
                // 线下还款跟三方支付扣款一样，需要校验扣款业务流水号和扣款渠道
                if(StringUtils.isBlank(deductInfoBo.getDeductBizSerialNo()) || StringUtils.isBlank(deductInfoBo.getDeductChannel())){
                    throw REExceptionUtil.newServerException(ErrorCode.REQUEST_ERROR);
                }
            }
        }

    }

    /**
     * 检查所还分期,并获取所有分期的应还款金额总额
     * @param repayApply 还款对象
     * @return 分期总金额
     */
    private int checkAndCalcStagePlanItemAmount(RepayApply repayApply) {
        List<RepayApplyStagePlanItem> stagePlanItemList = repayApply.getStagePlanItemList();
        if (CollectionUtils.isEmpty(stagePlanItemList)) {
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_STAGE_PLAN_COUNT_ERROR);
        }

        for (RepayApplyStagePlanItem stageRepayApply : stagePlanItemList) {
            if (StringUtils.isBlank(stageRepayApply.getStageOrderNo())) {
                throw REExceptionUtil.newServerException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
            }
            if (stageRepayApply.getAmount() == null || stageRepayApply.getAmount() < 0) {
                throw REExceptionUtil.newServerException(ErrorCode.REPAY_AMOUNT_CAN_NOT_BE_LESS_THAN_ZERO);
            }
        }
        return stagePlanItemList.stream().mapToInt(RepayApplyStagePlanItem::getAmount).sum();
    }


    /**
     * 检查用户支付方式,并获取所有支付工具的实支付金额总额
     * @param repayApply 还款对象
     * @return 支付工具总金额
     */
    private int checkAndCalcPayToolItemAmount(RepayApply repayApply) {
        if (CollectionUtils.isEmpty(repayApply.getPayItemList())) {
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_PAY_TOOL_ERROR);
        }
        for (RepayApplyPayItem payItem : repayApply.getPayItemList()) {
            if (payItem.getPayType() == null || StringUtils.isBlank(payItem.getPayInstrumentNo())) {
                throw REExceptionUtil.newServerException(ErrorCode.REPAY_PAY_TOOL_ERROR);
            }
            if (payItem.getPayAmount() == null || payItem.getPayAmount() <= 0) {
                throw REExceptionUtil.newServerException(ErrorCode.REPAY_AMOUNT_CAN_NOT_BE_LESS_THAN_ZERO);
            }
        }
        return repayApply.getPayItemList().stream().mapToInt(RepayApplyPayItem::getPayAmount).sum();
    }

    /**
     * 还款金额校验
     * @param req 请求对象
     */
    public void synRepayAmountCheck(SynRepaySubmitReq req) {
        int totalStageAmt = req.getStagePlanItemList().stream().mapToInt(SynRepaySubmitReq.StagePlanItem::getAmount).sum();
        if(totalStageAmt != req.getRepayAmount()){
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_APPLY_SUBMIT_AMOUNT_ERROR, req.getRepayAmount(), totalStageAmt);
        }
        if(BooleanUtils.isTrue(req.getRecoverLimit()) && req.getStagePlanItemList().stream().anyMatch(item -> StringUtils.isBlank(item.getProductCd()))){
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_SUBMIT_ERROR_ABORT, "订单所属产品不能为空");
        }
    }
}
