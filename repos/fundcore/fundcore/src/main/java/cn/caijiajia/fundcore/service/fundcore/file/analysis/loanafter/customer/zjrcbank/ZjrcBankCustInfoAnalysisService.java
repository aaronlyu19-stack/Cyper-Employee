package cn.caijiajia.fundcore.service.fundcore.file.analysis.loanafter.customer.zjrcbank;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditPortrait;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.loanafter.customer.AbstractCustInfoAnalysisService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 紫金第二天推送前一日授信成功客户信息·
 *
 * Created by huangshimin on 2019-11-07.
 */
@Slf4j
@Service
@SupportBank(BankEnum.ZJRCBANK)
public class ZjrcBankCustInfoAnalysisService extends AbstractCustInfoAnalysisService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private CommonService commonService;
    @Autowired
    private CreditPortraitService creditPortraitService;

    @Override
    public String analysis(String bank, String uid) {
        UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(uid);
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(uid, bank);
        CreditPortrait creditPortrait = new CreditPortrait();
        if (null == creditInfo) {
            creditPortrait = creditPortraitService.queryCreditPortraitByUid(uid);
        }
        String idNoStartDay = commonService.getIdCardValidTime(userInfo.getCardValidDate(), 0);
        String idNoEndDay = commonService.getIdCardValidTime(userInfo.getCardValidDate(), 1);
        JSONObject userJson = new JSONObject();
        userJson.put("creditApplyNo", creditInfo == null ? creditPortrait.getApplyNo() : creditInfo.getRsv1());
        userJson.put("applyDate",  creditInfo == null ? DateUtils.dateToString(creditPortrait.getUpdatedAt(), DateStyle.YYYY_MM_DD) : DateUtils.dateToString(creditInfo.getCreditAt(), DateStyle.YYYY_MM_DD));
        userJson.put("userName", userInfo.getName());
        userJson.put("userMobile", userInfo.getMobile());
        userJson.put("idNo", userInfo.getIdentificationNo());
        userJson.put("idExprStartDate", idNoStartDay);
        userJson.put("idExprEndDate", idNoEndDay);
        userJson.put("liveAddress", userInfo.getAddress());
        userJson.put("idAddress", userInfo.getIdentAddress());
        userJson.put("creditLimit", creditInfo == null ? BigDecimal.ZERO : creditInfo.getCreditLimit());
        return JSONObject.toJSONString(userJson);
    }
}
