package cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.common;

import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liuchenglong
 * @date 2023/02/09/10:10
 */
@Slf4j
@Service
@SupportBizEnum(supportBiz = {BizSupportEnum.USER_APPLY_INFO_NOTIFY})
public class UserApplyInfoNotifyHandler extends DefaultFundgwCallbackHandler<QuotaHandleResult> {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    protected String getBizSerial(FundGwCallbackEvent event, QuotaHandleResult result) {
        return null;
    }

    @Override
    public JSONObject buildBody(QuotaHandleResult result) {
        String applyNo = result.getApplyNo();
        if (StringUtils.isBlank(applyNo)) {
            log.info("UserApplyInfoNotifyHandler buildBody, applyNO is null, QuotaHandleResult:{}", JSON.toJSONString(result));
            return new JSONObject();
        }
        StageOrder order = stageOrderService.getStageOrderByTransSerial(applyNo);
        CreditInfo info = creditInfoService.getCreditInfoByRsv1(applyNo);
        if (order == null && info == null) {
            throw CommonExceptionFactory.orderNotFoundException;
        }
        String uid = order != null ? order.getUid() : info.getUid();
        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(uid);
        return JSON.parseObject(JSON.toJSONString(userApplyInfoResp));
    }
}
