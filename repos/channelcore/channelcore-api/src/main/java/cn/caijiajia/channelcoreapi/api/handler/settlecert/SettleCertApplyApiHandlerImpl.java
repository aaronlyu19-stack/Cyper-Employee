package cn.caijiajia.channelcoreapi.api.handler.settlecert;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertApplyReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.settlecert.SettleCertApplyResp;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.convertor.SettleCertMapping;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertApplyBO;
import cn.caijiajia.channelcoreapi.domain.settlecert.SettleCertResultBO;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.settlecert.SettleCertService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 结清证明申请
 *
 * @author liuchenglong
 * @date 2025-09-01 11:24
 */
@Service
public class SettleCertApplyApiHandlerImpl implements IApiHandler<SettleCertApplyReq, SettleCertApplyResp> {

    @Autowired
    private LockService lockService;
    @Autowired
    private SettleCertService settleCertService;
    @Autowired
    private LendRecordService lendRecordService;

    @Override
    public String method() {
        return Method.SETTLE_CERT_APPLY.getMethod();
    }

    @Override
    public SettleCertApplyResp handle(SettleCertApplyReq settleCertApplyReq) {
        String channel = settleCertApplyReq.getChannel();
        String channelLoanId = settleCertApplyReq.getChannelLoanId();
        String channelLendSerial = settleCertApplyReq.getChannelLendSerial();
        // 渠道订单号为空，渠道借款流水号不为空时，查询借款记录获取渠道订单号
        if (StringUtils.isBlank(channelLoanId) && StringUtils.isNotBlank(channelLendSerial)) {
            LendRecord lendRecord = lendRecordService.queryByChannelParam(channel, channelLendSerial, null);
            if (lendRecord != null && StringUtils.isNotBlank(lendRecord.getChannelLoanId())) {
                channelLoanId = lendRecord.getChannelLoanId();
                settleCertApplyReq.setChannelLoanId(channelLoanId);
            }
        }

        // 订单信息不能缺失
        ValidateUtil.checkArgument(StringUtils.isNotBlank(channelLoanId), ResponseEnum.PARAM_ERROR, "渠道订单信息缺失");

        String lockKey = String.format(LockKey.SETTLE_CERT_APPLY_LOCK_KEY, channel, channelLoanId);
        return lockService.lock(lockKey, () -> {
            SettleCertApplyBO settleCertApplyBO = SettleCertMapping.INSTANCE.convertToSettleCertApplyBO(settleCertApplyReq);
            SettleCertResultBO settleCertResultBO = settleCertService.settleCertApply(settleCertApplyBO);
            return SettleCertMapping.INSTANCE.convertToSettleCertApplyResp(settleCertResultBO);
        });
    }

    @Override
    public Class<SettleCertApplyReq> requestClass() {
        return SettleCertApplyReq.class;
    }
}
