package cn.caijiajia.channelcoreapi.api.handler.repay;

import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayMultipleOrderSubmitReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayMultipleOrderSubmitReq.RepayMultipleOrder;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepaySubmitResp;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepaySubmitBusinessType;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO.RepayMultipleOrderBO;
import cn.caijiajia.channelcoreapi.processor.repay.multiple.RepayMultipleSubmitContext;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.repay.RepaySubmitService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.hutool.core.util.StrUtil;

/**
 * 多期订单还款
 * 
 * 注意：同一个用户下多比订单还款
 * 
 * @author shaowei.duan
 * @date 2025-06-23
 */
@Service
public class RepayMultipleOrderSubmitApiHandlerImpl implements IApiHandler<RepayMultipleOrderSubmitReq, RepaySubmitResp> {
    
    @Autowired
    private LockService lockService;
    @Autowired
    private RepaySubmitService repaySubmitService;
    @Autowired
    private LendRecordService lendRecordService;
    
    @Override
    public String method() {
        return Method.REPAY_MULTIPLE_ORDER_SUBMIT.getMethod();
    }

    @Override
    public RepaySubmitResp handle(RepayMultipleOrderSubmitReq repaySubmitReq) {
        List<RepayMultipleOrder> repayMultipleOrder = repaySubmitReq.getRepayMultipleOrder();
        for (int i = 0; i < repayMultipleOrder.size(); i++) {
            RepayMultipleOrder order = repayMultipleOrder.get(i);
            ValidateUtil.validate(order);
            LendRecord lendRecord = lendRecordService.queryByChannelLoanIdAndChannel(order.getChannelLoanId()
                    ,repaySubmitReq.getChannel());
            if (i == 0) repaySubmitReq.setCuid(lendRecord.getCuid());
            String channelLoanId = Optional.ofNullable(lendRecord).map(LendRecord::getOrderNo).orElse(null);
            ValidateUtil.checkArgument(StringUtils.isNotEmpty(channelLoanId), ResponseEnum.PARAM_ERROR, "还款订单号参数不存在");
            ValidateUtil.checkArgument(StrUtil.isNotBlank(repaySubmitReq.getCuid()) && repaySubmitReq.getCuid().equals(lendRecord.getCuid())
                    , ResponseEnum.PARAM_ERROR, "多笔订单还款只能是同一个用户");
        }
        return lockService.lock(String.format(LockKey.REPAY_SUBMIT_LOCK_KEY, repaySubmitReq.getChannel(), repaySubmitReq.getChannelRepaySerial()), () -> {
             // 校验必填参数
            checkRequiredParam(repaySubmitReq);
            RepayMultipleSubmitContext repaySubmitContext = RepayMapping.INSTANCE.convertRepayMultipleOrderSubmitContext(repaySubmitReq);
            final RepayMultipleSubmitBO repayMultipleSubmitBO = repaySubmitContext.getRepayMultipleSubmitBO();
            repayMultipleSubmitBO.setRepaySerial(repaySubmitContext.getRepaySerial());
            List<RepayMultipleOrderBO> multipleOrder = repayMultipleSubmitBO.getRepayMultipleOrder();
            multipleOrder.forEach(repayOrder ->{
                LendRecord lendRecordBO = lendRecordService.queryByChannelLoanIdAndChannel(repayOrder.getChannelLoanId(), repayMultipleSubmitBO.getChannel());
                if (lendRecordBO != null) {
                    repayOrder.setOrderNo(lendRecordBO.getOrderNo())
                    .setAssetBank(lendRecordBO.getBank())
                    .setAssetId(lendRecordBO.getAssetId());
                    repayMultipleSubmitBO.setUid(lendRecordBO.getUid());
                    repayMultipleSubmitBO.setCuid(lendRecordBO.getCuid());
                }
            });
            
            return repaySubmitService.repayMultipleSubmit(repayMultipleSubmitBO, repaySubmitContext);
        });
    }

    /**
     * 校验必填参数
     *
     * @param repaySubmitReq 还款提交请求
     */
    private void checkRequiredParam(RepayMultipleOrderSubmitReq repaySubmitReq) {
        ValidateUtil.checkArgument(repaySubmitReq.getRepayWay() != null, ResponseEnum.PARAM_ERROR, "还款来源不能为空");
        // 渠道方还款通知我方入账还款期数+银行卡号不做校验
        if (RepaySubmitBusinessType.REPAT_PLAN_PULLED == repaySubmitReq.getRepaySubmitBusinessType()) {
            ValidateUtil.checkArgument(StringUtils.equalsAny(repaySubmitReq.getChannelRepayResult(), RepayStatusEnum.SUCCESS.name()
                    ,RepayStatusEnum.FAILED.name()
                    ,RepayStatusEnum.PART_SUCCESS.name()), ResponseEnum.PARAM_ERROR, "渠道还款状态只能是SUCCESS|FAILED|PART_SUCCESS");
            return ;
        }
    }
    
    @Override
    public Class<RepayMultipleOrderSubmitReq> requestClass() {
        return RepayMultipleOrderSubmitReq.class;
    }

}
