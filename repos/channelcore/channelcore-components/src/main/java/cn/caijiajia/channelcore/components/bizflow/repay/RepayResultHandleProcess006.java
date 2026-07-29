package cn.caijiajia.channelcore.components.bizflow.repay;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyContext;
import cn.caijiajia.channelcore.components.domain.repay.RepayResultBo;
import cn.caijiajia.channelcore.components.service.repay.RepayDbService;
import cn.caijiajia.channelcore.components.service.repay.RepayService;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.repository.entity.RepayOrder;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 功能描述：还款-还款结果查询
 */
@Service
@Slf4j
public class RepayResultHandleProcess006 extends BaseProcess<RepayApplyContext> {

    @Autowired
    private RepayService repayService;

    @Autowired
    private RepayDbService repayDbService;

    @Override
    public String getName() {
        return "还款-还款结果查询";
    }

    @Override
    public ProcessResult process(ProcessContext<RepayApplyContext> processContext, RepayApplyContext repayApplyContext) {

        RepayResultBo repayResultBo = repayApplyContext.getRepayResultBo();
        RepayApplyBo repayApplyBo = repayApplyContext.getRepayApplyBo();

        List<RepayOrder> repayOrderList = repayDbService.listByChannelSerial(repayResultBo.getChannel(), repayResultBo.getBizSerial());
        RepayOrderStatusEnum repayOrderStatus = getRepayOrderStatus(repayOrderList);
        if (RepayOrderStatusEnum.isFinalStatus(repayOrderStatus)) {
            repayResultBo.refreshRepayResult(repayOrderStatus, null, null, repayOrderList.get(0).getMessage());
            repayApplyBo.refreshRepayResult(repayResultBo);
            return createSuccessProcessResult();
        }

        // 查询还款结果
        repayService.repayResultSync(repayResultBo);

        // 结果持久化
        repayDbService.repayResult(repayResultBo);

        // 还款提交结果
        repayApplyBo.refreshRepayResult(repayResultBo);
        // 流程处理
        RepayOrderStatusEnum repayOrderStatusEnum = repayResultBo.getRepayOrderStatusEnum();
        if (RepayOrderStatusEnum.isFinalStatus(repayOrderStatusEnum)) {
            return createSuccessProcessResult();
        }
        return createPausedProcessResult(repayResultBo.getRepayErrorMessage());
    }

    /**
     * 异常重试
     *
     * @param processContext
     * @param bizData
     * @param exception
     * @return
     */
    @Override
    protected boolean retryOnException(ProcessContext<RepayApplyContext> processContext, RepayApplyContext bizData, CjjServerException exception) {
        return true;
    }

    /**
     * 获取还款结果
     * 理论上所有订单还款状态相同，如果存在多种还款状态则应该当作处理中
     *
     * @param repayOrderList
     * @return
     */
    private RepayOrderStatusEnum getRepayOrderStatus(List<RepayOrder> repayOrderList) {
        // 订单还款状态，理论上所有订单还款状态相同
        Set<RepayOrderStatusEnum> repayOrderStatusEnumSet = repayOrderList.stream().map(repayOrder -> EnumUtils.getEnum(RepayOrderStatusEnum.class, repayOrder.getStatus())).filter(Objects::nonNull).collect(Collectors.toSet());
        return !CollectionUtils.isEmpty(repayOrderStatusEnumSet) && repayOrderStatusEnumSet.size() == 1 ? repayOrderStatusEnumSet.stream().findAny().get() : RepayOrderStatusEnum.PROCESSING;
    }

}
