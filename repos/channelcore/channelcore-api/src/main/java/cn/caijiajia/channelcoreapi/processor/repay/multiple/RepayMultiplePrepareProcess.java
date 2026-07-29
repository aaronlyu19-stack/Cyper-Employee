package cn.caijiajia.channelcoreapi.processor.repay.multiple;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO.RepayMultipleOrderBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;

/**
 * 还款提交预处理
 * 订单查询、保存数据库
 *
 * @author: wuqingwu
 * @create: 2025/02/13 19:16
 */
@Service
public class RepayMultiplePrepareProcess extends BaseRepayMultipleSubmitProcess {
    @Autowired
    private LendRecordService lendRecordService;

    @Override
    public ProcessResult process(ProcessContext<RepayMultipleSubmitContext> processContext, RepayMultipleSubmitContext bizData) {
        RepayMultipleSubmitBO repayMultipleSubmitBO = bizData.getRepayMultipleSubmitBO();
        List<RepayMultipleOrderBO> repayMultipleOrder = repayMultipleSubmitBO.getRepayMultipleOrder();
        for (int i = 0; i < repayMultipleOrder.size(); i++) {
            RepayMultipleOrderBO order = repayMultipleOrder.get(i);
            LendRecord lendRecordBO = lendRecordService.queryByChannelLoanIdAndChannel(order.getChannelLoanId(), repayMultipleSubmitBO.getChannel());
            if (lendRecordBO == null) {
                throw new ApiBizException(ResponseEnum.REPAY_PLAN_NOT_EXIST);
            }
            //多笔还款只会是同一个用户
            if (i == 0) {
                repayMultipleSubmitBO.setUid(lendRecordBO.getUid());
                repayMultipleSubmitBO.setCuid(lendRecordBO.getCuid());
            }
            order.setOrderNo(lendRecordBO.getOrderNo());
            //查询核心获取订单明细
            if (Indicator.isTrue(repayMultipleSubmitBO.getQueryStageOrder())) {
                StageOrderBO stageOrderBO = repayPlanQueryService.stageOrderQuery(repayMultipleSubmitBO.getUid(), order.getOrderNo(), null);
                if (stageOrderBO == null) {
                    throw new ApiBizException(ResponseEnum.REPAY_PLAN_NOT_EXIST);
                }
                order.setAssetBank(stageOrderBO.getAssetBank());
                order.setAssetId(stageOrderBO.getAssetId());
            }
            repaySubmitService.enhanceExtendInfo(repayMultipleSubmitBO);
        }
        //初始化数据
        repaySubmitService.insertMultipleOrderRepayRecord(repayMultipleSubmitBO,ResponseEnum.SUCCESS,RepayStatusEnum.INIT);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "还款提交预处理";
    }

}
