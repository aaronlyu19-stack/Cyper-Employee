package cn.caijiajia.fundcore.infrustracture.logmonitor;

import cn.caijiajia.bankgateway.common.req.StageOrderTrialReq;
import cn.caijiajia.tradecommon.logmonitor.base.LogContext;
import cn.caijiajia.tradecommon.logmonitor.service.ILogDataDecorator;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author zengxiaojie
 */
@Service("respCodeConvertLogDataDecoratorForFundCore")
public class RespCodeConvertLogDataDecorator implements ILogDataDecorator {

    @Override
    public String decorateRespMsg(String bizKey, String respCode) {
        return null;
    }

    @Override
    public void decorateLogMap(String bizKey, Map<String, Object> logMap, LogContext logContext) {
        if (MapUtils.isEmpty(logMap)) {
            return;
        }
        Object[] inputArgs = logContext.getInputArgs();
        if (inputArgs == null || inputArgs.length == 0) {
            return;
        }

        if (inputArgs[0] instanceof StageOrderTrialReq) {
            StageOrderTrialReq trialReq = (StageOrderTrialReq) inputArgs[0];
            logMap.put("bank", trialReq.getBank());
            logMap.put("assetId", trialReq.getAssetId());
        }
        return;
    }
}
