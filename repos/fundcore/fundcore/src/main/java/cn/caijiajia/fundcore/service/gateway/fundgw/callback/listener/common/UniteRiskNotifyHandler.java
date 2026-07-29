package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import com.alibaba.fastjson.JSONObject;
import org.assertj.core.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 人行回调
 * Created by huangshimin on 2020-04-16.
 */
@Service
@SupportBizEnum(supportBiz = {BizSupportEnum.UNITE_RISK_CONTROL})
public class UniteRiskNotifyHandler extends DefaultFundgwCallbackHandler<UserRegisterResult> {

    @Autowired
    private CreditPortraitService creditPortraitService;

    @Override
    protected String getBizSerial(FundGwCallbackEvent event, UserRegisterResult result) {
        String applyNo = result.getRequestNo();
        if (!Strings.isNullOrEmpty(applyNo)) {
            CreditPortraitWithBLOBs portrait = creditPortraitService.queryCreditPortraitByApplyNo(applyNo);
            if (portrait != null) {
                return portrait.getRsv1();
            } else {
                throw CommonExceptionFactory.creditPortraitNotFoundException;
            }
        }
        return null;
    }

    @Override
    public JSONObject buildBody(UserRegisterResult result) {
        return null;
    }
}
