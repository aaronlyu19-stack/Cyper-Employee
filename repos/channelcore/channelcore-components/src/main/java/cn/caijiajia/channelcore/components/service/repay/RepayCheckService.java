package cn.caijiajia.channelcore.components.service.repay;


import cn.caijiajia.channelcore.components.domain.common.DeductBillInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayOrderInfoBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayResultBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayTrialBo;
import cn.caijiajia.channelcore.constants.enums.DeductWayEnum;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.entity.RepayOrder;
import cn.caijiajia.channelcore.repository.settlerule.LendOrderRepo;
import cn.caijiajia.channelcore.utils.Checker;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


/**
 * 还款动作-校验相关服务
 */
@Slf4j
@Service
public class RepayCheckService {

    @Autowired
    private LendOrderRepo lendOrderRepo;

    @Autowired
    private RepayDbService repayDbService;

    /**
     * 还款提交校验
     * <p>
     * 规则
     * 1.借款订单存在且为放款成功
     *
     * @param repayApplyBo
     */
    public void repaySubmit(RepayApplyBo repayApplyBo) {
        List<RepayOrderInfoBo> repayOrderInfoBoList = repayApplyBo.getRepayOrderInfoBoList();
        String channel = repayApplyBo.getChannel();

        // 借款订单是否存在
        repayOrderInfoCheck(channel, repayOrderInfoBoList);
    }

    /**
     * 幂等
     * <p>
     * 规则：
     * 1.还款申请单不存在
     * 2.还款申请单如果存在 且 状态为提交失败（同一个还款申请号，提交失败可以重新提交）
     *
     * @param repayApplyBo
     */
    public void repaySubmitIdempotent(RepayApplyBo repayApplyBo) {

        String bizSerial = repayApplyBo.getBizSerial();
        String channel = repayApplyBo.getChannel();
        List<RepayOrder> repayOrderList = repayDbService.listByChannelSerial(channel, bizSerial);

        Checker.checkFalseThrowSeverException(CollectionUtils.isNotEmpty(repayOrderList), ChannelBusinessErrorEnum.REPEAT_REPAY);
    }


    /**
     * 还款同步幂等校验
     * <p>
     * 规则：
     * 1. 如果还款申请单已存在，则返回已存在的还款结果
     * 2. 如果还款申请单不存在，则返回null，允许继续提交
     *
     * @param repayApplyBo 还款申请对象
     * @return 已存在的还款结果；如果不存在则返回null
     */
    public RepayResultBo repaySyncIdempotent(RepayApplyBo repayApplyBo) {
        if (repayApplyBo == null) {
            return null;
        }

        String bizSerial = repayApplyBo.getBizSerial();
        String channel = repayApplyBo.getChannel();
        List<RepayOrder> repayOrderList = repayDbService.listByChannelSerial(channel, bizSerial);

        if (CollectionUtils.isNotEmpty(repayOrderList)) {
            RepayOrder firstOrder = repayOrderList.get(0);
            String status = firstOrder.getStatus();

            RepayResultBo repayResultBo = new RepayResultBo();
            repayResultBo.setBizSerial(bizSerial);

            // 安全处理状态枚举转换
            if (status != null) {
                try {
                    repayResultBo.setRepayOrderStatusEnum(RepayOrderStatusEnum.valueOf(status));
                } catch (IllegalArgumentException e) {
                    log.warn("RepayOrderStatusEnum covert error - status: {}", status);
                    repayResultBo.setRepayOrderStatusEnum(RepayOrderStatusEnum.PROCESSING);
                }
            }

            return repayResultBo;
        }

        return null;
    }

    /**
     * 还款试算结果校验
     * 规则
     * 线上（资金方扣款）{@link DeductWayEnum.THIRD_PAY_DEDUCT}：还款提交金额 >= 还款试算结果
     * 线下（合作伙伴扣款）{@link DeductWayEnum.PARTNER_DEDUCT}：还款提交金额 = 还款试算结果
     *
     * @param repayApplyBo
     * @param repayTrialBo
     */
    public void repayTrialResult(RepayApplyBo repayApplyBo, RepayTrialBo repayTrialBo) {

        // 还款总金额
        Integer repayTotalAmount = repayApplyBo.getRepayTotalAmount();
        // 还款试算结果-还款总金额
        Integer repayTrialTotalAmount = repayTrialBo.getRepayTotalAmount();

        DeductBillInfoBo deductBillInfoBo = repayApplyBo.getDeductBillInfoBo();
        // 扣款方式
        DeductWayEnum deductWayEnum = deductBillInfoBo.getDeductWayEnum();
        if (deductWayEnum.getOnline()) {
            // 线上，还款提交金额 >= 还款试算结果
            Checker.checkTrueThrowSeverException(repayTotalAmount.compareTo(repayTrialTotalAmount) >= 0, ChannelBusinessErrorEnum.REPAY_TRIAL_ERROR_AMOUNT_REPAY_LESS_TRIAL);
        } else {
            // 线下，还款提交金额 = 还款试算结果
            Checker.checkTrueThrowSeverException(repayTotalAmount.compareTo(repayTrialTotalAmount) == 0, ChannelBusinessErrorEnum.REPAY_TRIAL_ERROR_AMOUNT_REPAY_NOT_EQUALS_TRIAL);
        }

    }


    /**
     * 还款提交时订单状态检查
     * 规则：只有方款成功的订单才能提交还款
     *
     * @param apiChannel
     * @param repayOrderInfoBoList
     */
    private void repayOrderInfoCheck(String apiChannel, List<RepayOrderInfoBo> repayOrderInfoBoList) {
        List<String> orderNoList = repayOrderInfoBoList.stream().map(RepayOrderInfoBo::getOrderNo).collect(Collectors.toList());
        List<LendOrder> lendOrderList = lendOrderRepo.listChannelOrderNoList(apiChannel, orderNoList);

        // 无订单信息
        Checker.checkFalseThrowSeverException(CollectionUtils.isEmpty(lendOrderList), ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN);
        // 借款成功订单
        List<LendOrder> lendSuccessOrderList = lendOrderList.stream().filter(lendOrder -> LendSubmitStatusEnum.LEND_SUCCESS.name().equals(lendOrder.getLoanStatus())).collect(Collectors.toList());
        Checker.checkFalseThrowSeverException(CollectionUtils.isEmpty(lendSuccessOrderList), ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN);
    }

}
