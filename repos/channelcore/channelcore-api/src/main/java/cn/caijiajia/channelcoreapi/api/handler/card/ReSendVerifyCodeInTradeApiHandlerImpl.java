package cn.caijiajia.channelcoreapi.api.handler.card;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.ReSendVerifyCodeReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.card.ReSendVerifyCodeResp;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.BindCardStatus;
import cn.caijiajia.channelcoreapi.convertor.BindCardMapping;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.card.ReSendVerifyCodeInTradeService;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.repay.RepaySubmitService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 交易中重新发码
 *
 * @author liuchenglong
 * @date 2025-04-15 11:45
 */
@Service
public class ReSendVerifyCodeInTradeApiHandlerImpl implements IApiHandler<ReSendVerifyCodeReq, ReSendVerifyCodeResp> {
    @Autowired
    private LockService lockService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private RepaySubmitService repaySubmitService;
    @Autowired
    private ReSendVerifyCodeInTradeService reSendVerifyCodeInTradeService;

    @Override
    public String method() {
        return Method.RE_SEND_CODE_IN_TRADE.getMethod();
    }

    @Override
    public ReSendVerifyCodeResp handle(ReSendVerifyCodeReq reSendVerifyCodeReq) {
        String lockKey = String.format(LockKey.RE_SEND_CODE_LOCK_KEY, reSendVerifyCodeReq.getChannel(), reSendVerifyCodeReq.getChannelBindCardSerial());
        return lockService.lock(lockKey, () -> {
            // 校验必填参数
            checkRequiredParam(reSendVerifyCodeReq);
            String channel = reSendVerifyCodeReq.getChannel();
            String bindSerial = reSendVerifyCodeReq.getChannelBindCardSerial();
            // 校验借款记录是否存在
            LendRecord lendRecord = lendRecordService.queryByChannelParam(channel, reSendVerifyCodeReq.getChannelLendSerial(), reSendVerifyCodeReq.getChannelLoanId());
            if (lendRecord == null) {
                return ReSendVerifyCodeResp.createResp(ResponseEnum.LEND_RECORD_NOT_EXIST, BindCardStatus.F);
            }
            BindCardBO bindCardBO;
            switch (reSendVerifyCodeReq.getReSendCardScene()) {
                case LEND:
                    // 借款中绑卡重发验证码
                    bindCardBO = reSendVerifyCodeInTradeService.reSendVerifyCodeInLend(bindSerial, lendRecord);
                    break;
                case REPAY:
                    // 还款中绑卡重发验证码
                    RepayRecordBO repayRecordBO = repaySubmitService.queryByChannelRepaySerial(channel, reSendVerifyCodeReq.getChannelRepaySerial());
                    if (repayRecordBO == null) {
                        return ReSendVerifyCodeResp.createResp(ResponseEnum.REPAY_RECORD_NOT_EXIST, BindCardStatus.F);
                    }
                    bindCardBO = reSendVerifyCodeInTradeService.reSendVerifyCodeInRepay(bindSerial, lendRecord, repayRecordBO);
                    break;
                default:
                    return (ReSendVerifyCodeResp) new ReSendVerifyCodeResp().
                            setCode(ResponseEnum.PARAM_ERROR.getCode())
                            .setMsg("场景暂不支持");
            }
            return BindCardMapping.INSTANCE.convertReSendVerifyCodeResp(bindCardBO);
        });
    }


    private void checkRequiredParam(ReSendVerifyCodeReq reSendVerifyCodeReq) {
        switch (reSendVerifyCodeReq.getReSendCardScene()) {
            case LEND:
                ValidateUtil.checkArgument(
                        StringUtils.isNotBlank(reSendVerifyCodeReq.getChannelLendSerial())
                                || StringUtils.isNotBlank(reSendVerifyCodeReq.getChannelLoanId()),
                        ResponseEnum.PARAM_ERROR,
                        "渠道借款流水号和渠道订单号不能同时为空"
                );
                return;
            case REPAY:
                ValidateUtil.checkArgument(
                        StringUtils.isNotBlank(reSendVerifyCodeReq.getChannelRepaySerial()),
                        ResponseEnum.PARAM_ERROR,
                        "渠道还款流水号不能为空"
                );
                return;
            default:
        }
    }

    @Override
    public Class<ReSendVerifyCodeReq> requestClass() {
        return ReSendVerifyCodeReq.class;
    }
}
