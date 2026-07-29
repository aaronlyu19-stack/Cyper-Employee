package cn.caijiajia.channelcoreapi.processor.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 还款提交预处理
 * 订单查询、保存数据库
 *
 * @author: wuqingwu
 * @create: 2025/02/13 19:16
 */
@Service
public class RepayPrepareProcess extends BaseRepaySubmitProcess {


    @Autowired
    private LendRecordService lendRecordService;

    @Override
    public ProcessResult process(ProcessContext<RepaySubmitContext> processContext, RepaySubmitContext bizData) {
        RepaySubmitBO repaySubmitBO = bizData.getRepaySubmitBO();
        //查询数据库，获取数禾订单号及uid信息。
        LendRecord lendRecordBO = lendRecordService.queryByChannelLoanIdAndChannel(repaySubmitBO.getChannelLoanId(), repaySubmitBO.getChannel());
        if (lendRecordBO == null) {
            throw new ApiBizException(ResponseEnum.REPAY_PLAN_NOT_EXIST);
        }

        repaySubmitBO.setOrderNo(lendRecordBO.getOrderNo());
        repaySubmitBO.setUid(lendRecordBO.getUid());
        repaySubmitBO.setCuid(lendRecordBO.getCuid());
        repaySubmitService.enhanceExtendInfo(repaySubmitBO);
        //查询核心获取订单明细
        StageOrderBO stageOrderBO = repayPlanQueryService.stageOrderQuery(repaySubmitBO.getUid(), repaySubmitBO.getOrderNo(), null);
        if (stageOrderBO == null) {
            throw new ApiBizException(ResponseEnum.REPAY_PLAN_NOT_EXIST);
        }
        repaySubmitBO.setAssetBank(stageOrderBO.getAssetBank());
        repaySubmitBO.setAssetId(stageOrderBO.getAssetId());
        bizData.setStageOrderBO(stageOrderBO);

        //初始化数据
        repaySubmitService.initRepayRecord(repaySubmitBO);
        processContext.getFacts().put(BizFactConstant.CHANNEL.getCode(), repaySubmitBO.getChannel());
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "还款提交预处理";
    }

}
