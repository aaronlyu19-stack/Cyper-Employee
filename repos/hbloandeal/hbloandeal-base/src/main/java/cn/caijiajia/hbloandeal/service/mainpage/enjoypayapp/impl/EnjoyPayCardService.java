package cn.caijiajia.hbloandeal.service.mainpage.enjoypayapp.impl;

import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.EnjoyPayAppNoAuditConfig;
import cn.caijiajia.hbloandeal.bo.EnjoyPayAppPastAuditConfig;
import cn.caijiajia.hbloandeal.common.bo.ButtonInfo;
import cn.caijiajia.hbloandeal.common.bo.NoTrialInfo;
import cn.caijiajia.hbloandeal.common.bo.PastTrialInfo;
import cn.caijiajia.hbloandeal.common.constant.AnimationTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.mainpage.enjoypayapp.IEnjoyPayAppCardService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountService;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Slf4j
@Service("enjoyPayCard")
public class EnjoyPayCardService implements IEnjoyPayAppCardService{

    private static String NO_LIMIT = "NO_LIMIT";

    private static String HAS_LIMIT = "HAS_LIMIT";

    @Autowired
    private AccountService accountService;

    @Autowired
    private Configs configs;

    @Override
    public PastTrialInfo pastTrialCard(String uid) {
        Map<String,Map<String,EnjoyPayAppPastAuditConfig>> enjoyPayAppPastAuditMap = configs.getEnjoyPayAppPastAuditCard();
        Map<String,EnjoyPayAppPastAuditConfig> enjoyPayAppPastAuditConfig = enjoyPayAppPastAuditMap.get("ENJOY_PAY");

        AccountResp account = accountService.getAccountLimit(uid, BizTypeCode.HB_MICROCREDITBILL_LV1.name());
        if (null != account){
            //过审有还享花额度
            EnjoyPayAppPastAuditConfig  pastAuditConfig = enjoyPayAppPastAuditConfig.get(HAS_LIMIT);
            return buildPastTrialCard(pastAuditConfig,account.getAvailableLimit());
        }else {
            //过审无还享花额度
            EnjoyPayAppPastAuditConfig  pastAuditConfig = enjoyPayAppPastAuditConfig.get(NO_LIMIT);
            return buildPastTrialCard(pastAuditConfig,0);
        }
    }

    @Override
    public NoTrialInfo noTrialCard(String userStatus) {
        Map<String,Map<String,EnjoyPayAppNoAuditConfig>> noAuditConfig = configs.getEnjoyPayAppNoPastAuditCard();
        Map<String,EnjoyPayAppNoAuditConfig> enjoyNoAuditConfig =  noAuditConfig.get("ENJOY_PAY");
        EnjoyPayAppNoAuditConfig enjoyPayAppNoAuditConfig = enjoyNoAuditConfig.get(userStatus);

        return NoTrialInfo.builder()
                .secondaryText(enjoyPayAppNoAuditConfig.getSecondaryInfo())
                .primaryText(enjoyPayAppNoAuditConfig.getPrimaryInfo())
                .buttonText(enjoyPayAppNoAuditConfig.getButtonDesc())
                .jumpUrl(enjoyPayAppNoAuditConfig.getJumpUrl())
                .backgroundColor(enjoyPayAppNoAuditConfig.getBackgroundColor())
                .animationType(enjoyPayAppNoAuditConfig.getAnimationType())
                .build();
    }


    public PastTrialInfo buildPastTrialCard(EnjoyPayAppPastAuditConfig pastAuditConfig,Integer availableLimit){
        String  availableLimitStr = MoneyUtil.decimalFormatForYuan(availableLimit > 0 ? availableLimit : 0 );
        String secondaryText = "";
        if (availableLimitStr.contains(".")){
            List<String> availableLimitList = Arrays.asList(availableLimitStr.split("\\."));
            secondaryText =  pastAuditConfig.getSecondaryInfo().replace("{$}",availableLimitList.get(0))
                    + "." + pastAuditConfig.getThirdInfo().replace("{$}",availableLimitList.get(1));
        }else {
            secondaryText = pastAuditConfig.getSecondaryInfo().replace("{$}",availableLimitStr);
        }
        //获取按钮信息
        List<ButtonInfo> buttonList = Lists.newArrayList();
        ButtonInfo buttonInfo = ButtonInfo.builder()
                .buttonTitle(pastAuditConfig.getButtonDesc())
                .animationType(AnimationTypeEnum.valueOf(pastAuditConfig.getAnimationType()))
                .backgroundColor(pastAuditConfig.getBackgroundColor())
                .jumpUrl(pastAuditConfig.getJumpUrl())
                .build();
        buttonList.add(buttonInfo);

        return PastTrialInfo.builder()
                .primaryText(pastAuditConfig.getPrimaryInfo())
                .secondaryText(secondaryText)
                .buttonList(buttonList)
                .build();
    }

}
