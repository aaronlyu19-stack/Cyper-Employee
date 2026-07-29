package cn.caijiajia.channelcoreapi.api.handler.repay;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayTrialReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayTrialResp;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialApplyBO;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.repay.RepayTrialApplyService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 还款试算
 *
 * @author: wuqingwu
 * @create: 2025/02/10 16:37
 */
@Service
public class RepayTrialApiHandlerImpl implements IApiHandler<RepayTrialReq, RepayTrialResp> {

    @Autowired
    private RepayTrialApplyService repayTrialApplyService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private LockService lockService;

    @Override
    public String method() {
        return Method.REPAY_TRIAL.getMethod();
    }

    @Override
    public RepayTrialResp handle(RepayTrialReq repayTrialReq) {
        String channelLoanId = repayTrialReq.getChannelLoanId();
        String lendSerial = repayTrialReq.getLendSerial();
        if(StringUtils.isEmpty(channelLoanId) && StringUtils.isNotEmpty(lendSerial)){
            LendRecord lendRecord = lendRecordService.getLendRecord(repayTrialReq.getChannel(),lendSerial);
            channelLoanId = Optional.ofNullable(lendRecord).map(LendRecord::getChannelLoanId).orElse(null);
        }
        ValidateUtil.checkArgument(StringUtils.isNotEmpty(channelLoanId), ResponseEnum.PARAM_ERROR, "订单号不能为空");
        repayTrialReq.setChannelLoanId(channelLoanId);
        String repayTrialSerial = repayTrialReq.getChannelRepayTrialSerial();
        return lockService.lock(repayTrialSerial,() -> {
            RepayTrialApplyBO repayTrialApplyBO = RepayMapping.INSTANCE.convertRepayTrialApplyBO(repayTrialReq);
            return repayTrialApplyService.repayTrial(repayTrialApplyBO);
        });
    }

    @Override
    public Class<RepayTrialReq> requestClass() {
        return RepayTrialReq.class;
    }
}
