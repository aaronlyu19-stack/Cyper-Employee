package cn.caijiajia.channelcoreapi.api.handler.repay;

import java.util.Optional;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepaySubmitReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepaySubmitResp;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.processor.repay.RepaySubmitContext;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.repay.RepaySubmitService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;

/**
 * 还款提交
 *
 * @author: wuqingwu
 * @create: 2025/02/13 09:30
 */
@Service
public class RepaySubmitApiHandlerImpl implements IApiHandler<RepaySubmitReq, RepaySubmitResp> {

    @Autowired
    private LockService lockService;
    @Autowired
    private RepaySubmitService repaySubmitService;
    @Autowired
    private LendRecordService lendRecordService;

    @Override
    public String method() {
        return Method.REPAY_SUBMIT.getMethod();
    }

    @Override
    public RepaySubmitResp handle(RepaySubmitReq repaySubmitReq) {
        String channelLoanId = repaySubmitReq.getChannelLoanId();
        String lendSerial = repaySubmitReq.getLendSerial();
        if(StringUtils.isEmpty(channelLoanId) && StringUtils.isNotEmpty(lendSerial)){
            LendRecord lendRecord = lendRecordService.getLendRecord(repaySubmitReq.getChannel(),lendSerial);
            channelLoanId = Optional.ofNullable(lendRecord).map(LendRecord::getChannelLoanId).orElse(null);
        }
        ValidateUtil.checkArgument(StringUtils.isNotEmpty(channelLoanId), ResponseEnum.PARAM_ERROR, "订单号不能为空");
        repaySubmitReq.setChannelLoanId(channelLoanId);
        return lockService.lock(String.format(LockKey.REPAY_SUBMIT_LOCK_KEY, repaySubmitReq.getChannel(), channelLoanId), () -> {
            //无验证码提交流程
            if (StringUtils.isBlank(repaySubmitReq.getVerifyCode())) {
                // 校验必填参数
                checkRequiredParam(repaySubmitReq);
                RepaySubmitContext repaySubmitContext = RepayMapping.INSTANCE.convertRepaySubmitContext(repaySubmitReq);
                final RepaySubmitBO repaySubmitBO = repaySubmitContext.getRepaySubmitBO();
                repaySubmitBO.setRepaySerial(repaySubmitContext.getRepaySerial());
                LendRecord lendRecordBO = lendRecordService.queryByChannelLoanIdAndChannel(repaySubmitBO.getChannelLoanId(), repaySubmitBO.getChannel());
                if (lendRecordBO != null) {
                    repaySubmitBO.setOrderNo(lendRecordBO.getOrderNo());
                    repaySubmitBO.setUid(lendRecordBO.getUid());
                    repaySubmitBO.setCuid(lendRecordBO.getCuid());
                }
                return repaySubmitService.repaySubmit(repaySubmitBO, repaySubmitContext);
            } else {
                //有验码提交流程，进行验码
                String channel = repaySubmitReq.getChannel();
                String channelRepaySerial = repaySubmitReq.getChannelRepaySerial();
                RepayRecordBO repayRecordBO = repaySubmitService.queryByChannelRepaySerial(channel, channelRepaySerial);
                return repaySubmitService.repayVerifyCodeRetry(repayRecordBO, repaySubmitReq);
            }
        });
    }

    /**
     * 校验必填参数
     *
     * @param repaySubmitReq 还款提交请求
     */
    private void checkRequiredParam(RepaySubmitReq repaySubmitReq) {
        ValidateUtil.checkArgument(repaySubmitReq.getRepayWay() != null, ResponseEnum.PARAM_ERROR, "还款来源不能为空");
        ValidateUtil.checkArgument(CollectionUtils.isNotEmpty(repaySubmitReq.getStages()), ResponseEnum.PARAM_ERROR, "还款期数不能为空");
        ValidateUtil.checkArgument(StringUtils.isNotBlank(repaySubmitReq.getBankCardNo()), ResponseEnum.PARAM_ERROR, "银行卡号不能为空");
    }

    @Override
    public Class<RepaySubmitReq> requestClass() {
        return RepaySubmitReq.class;
    }
}
