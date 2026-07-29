package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.common.EquityNotifyCallBackBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.equityorder.EquityOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@SupportBizEnum(supportBiz = {BizSupportEnum.EQUITY_NOTIFY})
public class EquityNotifyCallBackHandler extends DefaultFundgwCallbackHandler<EquityNotifyCallBackBo> {
    @Autowired
    protected EquityOrderService equityOrderService;

    @Override
    protected String getBizSerial(FundGwCallbackEvent event, EquityNotifyCallBackBo result) {
        log.info("EquityNotifyCallBackHandler event={},result={}",event,result);
        equityOrderService.handNotify(result);
        return null;
    }

    @Override
    public JSONObject buildBody(EquityNotifyCallBackBo result) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("applyNo", result.getEquityNo());
        jsonObject.put("status", "S");
        log.info("LimitAdjustCallBackHandler buildBody= {}",JSONObject.toJSONString(result));
        return jsonObject;
    }
}
