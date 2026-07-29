package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.common.LprApplyResult;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.CommonConstant.TERMINAL_STATUS;

@Service
@SupportBizEnum(supportBiz = BizSupportEnum.CREDIT_PORTRAIT_NOTIFY)
public class CreditPortraitNotifyHandler extends DefaultFundgwCallbackHandler<LprApplyResult> {

    @Autowired
    private CreditPortraitService creditPortraitService;

    @Override
    protected String getBizSerial(FundGwCallbackEvent event, LprApplyResult result) {
        String applyNo = result.getBussSeqNo();
        if (StringUtils.isNotBlank(applyNo)) {
            CreditPortraitWithBLOBs creditPortrait = creditPortraitService.queryCreditPortraitByApplyNo(applyNo);
            if (creditPortrait == null) {
                throw CommonExceptionFactory.creditPortraitNotFoundException;
            }
            return TERMINAL_STATUS.contains(creditPortrait.getStatus()) ? null : creditPortrait.getRsv1();
        }
        return null;
    }

    @Override
    public JSONObject buildBody(LprApplyResult result) {
        return null;
    }
}
