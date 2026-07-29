package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.settlecert.SettleCertResult;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.RepayNotifyTransLogHandleServiceFactory;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.openservices.shade.org.apache.commons.lang3.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@SupportBizEnum(supportBiz = BizSupportEnum.SETTEL_APPLY_NOTIFY)
public class SettelApproveNotifyHandler extends DefaultFundgwCallbackHandler<SettleCertResult> {

    @Autowired
    protected TransLogService transLogService;
    @Override
    protected String getBizSerial(FundGwCallbackEvent event, SettleCertResult result) {

        log.info("SettelApproveNotifyHandler,{}",JSONObject.toJSONString(result));

        String bizSerial = result.getTransSerial();
        if (StringUtils.isNotBlank(bizSerial)) {
            TransLog transLog = transLogService.selectRepayTransLogByBizSerial(bizSerial,TransCodeEnum.SETTLE_CERT_NOTIFY_FUND.toString());
            if (transLog != null) {
                TransLog uploadLog = new TransLog();
                uploadLog.setResult(result.getStatus().name());
                uploadLog.setMessage(result.getRetMsg());
                uploadLog.setRespInfo(JSONObject.toJSONString(result));
                transLogService.updateTransLogByBizSerialAndTransType(uploadLog,transLog.getBizSerial(),TransCodeEnum.SETTLE_CERT_NOTIFY_FUND.toString());
            }else{
                log.warn("SettelApproveNotifyHandler,{}",JSONObject.toJSONString(result));
            }
        }
        return null;
    }

    @Override
    public JSONObject buildBody(SettleCertResult result) {
        return null;
    }
}
