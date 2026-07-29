package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.bqd;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 青岛银行个人信息查询协议
 * bqdbank.grxxcx
 */

@Slf4j
@Service
public class BqdgrxxcxService implements IESignMsgSendService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ESignConfigs eSignConfigs;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        List<String> stageOrders = eSignConfigs.getEsignStageOrder().getOrDefault(lendForm.getBank(), null);
        String repair = "false";
        if (CollectionUtils.isNotEmpty(stageOrders) && stageOrders.contains(stageOrderNo)) {
            repair = "true";
        }
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(order.getUid());
        EsignMsg eSignMsg = EsignMsg.builder().bizSerial(stageOrderNo)
                .borrowerUid(order.getUid()).templateCode(bankESignInfo.getTemplateCode()).repair(repair).build();
        Map<String, Object> params = Maps.newHashMap();
        Date bizDate = order.getBizDate() != null ? order.getBizDate() : new Date();
        params.put("userName", userInfo.getName());
        params.put("mobile", userInfo.getMobile());
        params.put("userMobile",userInfo.getMobile());
        params.put("userIdNo", userInfo.getIdentificationNo());
        params.put("authYear", LocalDate.fromDateFields(bizDate).getYear());
        params.put("authMonth", LocalDate.fromDateFields(bizDate).getMonthOfYear());
        params.put("authDay", LocalDate.fromDateFields(bizDate).getDayOfMonth());
        params.put("signDay", DateUtils.dateToString(bizDate, DateStyle.YYYY_MM_DD_CN));
        eSignMsg.setParam(params);
        return eSignMsg;
    }
}
