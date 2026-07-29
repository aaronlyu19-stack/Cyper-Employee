package cn.caijiajia.hbloandeal.service.mainpage.enjoypayapp.impl;

import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.EnjoyPayAppCardConfig;
import cn.caijiajia.hbloandeal.bo.EnjoyPayAppNoAuditConfig;
import cn.caijiajia.hbloandeal.bo.EnjoyPayAppPastAuditConfig;
import cn.caijiajia.hbloandeal.common.bo.ButtonInfo;
import cn.caijiajia.hbloandeal.common.bo.NoTrialInfo;
import cn.caijiajia.hbloandeal.common.bo.PastTrialInfo;
import cn.caijiajia.hbloandeal.common.constant.AnimationTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.mainpage.UserLimitHandler;
import cn.caijiajia.hbloandeal.service.mainpage.enjoypayapp.IEnjoyPayAppCardService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountService;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.lendengine.common.resp.LimitDetailResp;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Slf4j
@Service("lendCard")
public class LendCardService implements IEnjoyPayAppCardService {

    private static String HAS_ONLY_BT_LIMIT = "HAS_ONLY_BT_LIMIT";

    private static String HAS_ONLY_CASH_LIMIT = "HAS_ONLY_CASH_LIMIT";

    private static String HAS_LIMIT_BT = "HAS_LIMIT_BT";

    private static String HAS_LIMIT_CASH = "HAS_LIMIT_CASH";

    private static String HAS_ONLY_ENJOYPAY_LIMIT = "HAS_ONLY_ENJOYPAY_LIMIT";

    private static String ACCEPT_NO_LIMIT_AS_AUDIT_DENIED = "ACCEPT_NO_LIMIT_AS_AUDIT_DENIED";

    @Autowired
    private Configs configs;

    @Autowired
    private UserLimitHandler userLimitHandler;

    @Autowired
    private AccountService accountService;

    @Override
    public PastTrialInfo pastTrialCard(String uid) {
        Map<String,Map<String,EnjoyPayAppPastAuditConfig>> enjoyPayAppPastAuditMap = configs.getEnjoyPayAppPastAuditCard();
        Map<String,EnjoyPayAppPastAuditConfig> enjoyPayAppPastAuditConfig = enjoyPayAppPastAuditMap.get("LEND");
        //过审后 获取 bt 和 cash 的额度
        LimitDetailResp limitDetailResp = userLimitHandler.getUserLimit(uid);
        AccountResp account = accountService.getAccountLimit(uid, BizTypeCode.ENJOY_PAY.name());
        if(MapUtils.isEmpty(limitDetailResp.getBizTypeLimitMap())&& account != null){
            //仅有还享花额度
            return buildPastTrialCard(enjoyPayAppPastAuditConfig.get(HAS_ONLY_ENJOYPAY_LIMIT),0);
        }

        BizTypeLimit btLimit = limitDetailResp.getBizTypeLimitMap().get(BizTypeCode.BALANCE_TRANSFER.name());
        BizTypeLimit cashLimit = limitDetailResp.getBizTypeLimitMap().get(BizTypeCode.CASH.name());
        Integer bt = 0;
        Integer tt = 0;
        Integer cash = 0;
        Integer ttCash = 0;

        Integer btAvailableLimit = 0;
        Integer ttAvailableLimit = 0;
        Integer cashAvailableLimit = 0;
        Integer ttCashAvailableLimit = 0;

        if (btLimit != null) {
            bt = btLimit.getHeavyLimit() == null ? 0 : Math.max(btLimit.getHeavyLimit().getLimit(), 0);
            btAvailableLimit = btLimit.getHeavyLimit() == null ? 0 : Math.max(btLimit.getHeavyLimit().getAvailableLimit(), 0);
            tt = btLimit.getLightLimit() == null ? 0 : Math.max(btLimit.getLightLimit().getLimit(), 0);
            ttAvailableLimit = btLimit.getLightLimit() == null ? 0 : Math.max(btLimit.getLightLimit().getAvailableLimit(), 0);

        }
        if (cashLimit != null) {
            cash = cashLimit.getHeavyLimit() == null ? 0 : Math.max(cashLimit.getHeavyLimit().getLimit(), 0);
            cashAvailableLimit = cashLimit.getHeavyLimit() == null ? 0 : Math.max(cashLimit.getHeavyLimit().getAvailableLimit(), 0);
            ttCash = cashLimit.getLightLimit() == null ? 0 : Math.max(cashLimit.getLightLimit().getLimit(), 0);
            ttCashAvailableLimit = cashLimit.getLightLimit() == null ? 0 : Math.max(cashLimit.getLightLimit().getAvailableLimit(), 0);
        }
        
        Integer availableLimit = Math.max(btAvailableLimit, cashAvailableLimit)  + ttAvailableLimit + ttCashAvailableLimit;

        //仅有代还信用卡额度：有BT或TT没有CASH或TTCASH
        if ((bt!=0 || tt!=0) && (cash==0 && ttCash==0)){
            return buildPastTrialCard(enjoyPayAppPastAuditConfig.get(HAS_ONLY_BT_LIMIT),availableLimit);
        }
        //仅有借现金额度：有CASH或TTCASH没有BT或TT
        if ((cash!=0 || ttCash!=0) && (bt==0 && tt==0)){
            return buildPastTrialCard(enjoyPayAppPastAuditConfig.get(HAS_ONLY_CASH_LIMIT),availableLimit);
        }
        //同时有信用卡和借现金
        if ((cash!=0 || ttCash!=0) && (bt!=0 || tt!=0)){
            PastTrialInfo btPastTrialInfo = buildPastTrialCard(enjoyPayAppPastAuditConfig.get(HAS_LIMIT_BT),availableLimit);
            PastTrialInfo cashPastTrialInfo = buildPastTrialCard(enjoyPayAppPastAuditConfig.get(HAS_LIMIT_CASH),availableLimit);

            List<ButtonInfo> btButtonList = btPastTrialInfo.getButtonList();
            List<ButtonInfo> cashButtonList = cashPastTrialInfo.getButtonList();

            //最终按钮
            List<ButtonInfo> resultButtonList = Lists.newArrayList();
            //获取按钮展示的优先级
            EnjoyPayAppCardConfig enjoyPayAppCardConfig = configs.getEnjoyPayAppCardConfig();
            Map<String,String> buttonShowLevel = enjoyPayAppCardConfig.getButtonShowLevel();
            if (buttonShowLevel.get("SHOW_LEVEL").equals("BT_CASH")){
                resultButtonList.add(btButtonList.get(0));
                resultButtonList.add(cashButtonList.get(0));
            }else  if (buttonShowLevel.get("SHOW_LEVEL").equals("CASH_BT")){
                resultButtonList.add(cashButtonList.get(0));
                resultButtonList.add(btButtonList.get(0));
            }
            return PastTrialInfo.builder()
                    .secondaryText(btPastTrialInfo.getSecondaryText())
                    .primaryText(btPastTrialInfo.getPrimaryText())
                    .buttonList(resultButtonList).build();
        }
        //仅有还享花额度
        if ((cash==0 && ttCash==0 && bt==0 && tt==0) && account != null){
            return buildPastTrialCard(enjoyPayAppPastAuditConfig.get(HAS_ONLY_ENJOYPAY_LIMIT),0);
        }

        //针对过审用户，但是没有还享花账户，且bt、tt、cash、ttCash额度都为0 => 当作被拒来显示
        if((cash==0 && ttCash==0 && bt==0 && tt==0)&& account == null){
            return buildPastTrialCard(enjoyPayAppPastAuditConfig.get(ACCEPT_NO_LIMIT_AS_AUDIT_DENIED),0);
        }

        return null;
    }

    @Override
    public NoTrialInfo noTrialCard(String userStatus) {
        Map<String,Map<String,EnjoyPayAppNoAuditConfig>> noAuditConfig = configs.getEnjoyPayAppNoPastAuditCard();
        Map<String,EnjoyPayAppNoAuditConfig> lendNoAuditConfig =  noAuditConfig.get("LEND");
        EnjoyPayAppNoAuditConfig enjoyPayAppNoAuditConfig = lendNoAuditConfig.get(userStatus);

        return NoTrialInfo.builder()
                .secondaryText(enjoyPayAppNoAuditConfig.getSecondaryInfo())
                .primaryText(enjoyPayAppNoAuditConfig.getPrimaryInfo())
                .buttonText(enjoyPayAppNoAuditConfig.getButtonDesc())
                .jumpUrl(enjoyPayAppNoAuditConfig.getJumpUrl())
                .animationType(enjoyPayAppNoAuditConfig.getAnimationType())
                .backgroundColor(enjoyPayAppNoAuditConfig.getBackgroundColor())
                .build();
    }

    public PastTrialInfo buildPastTrialCard(EnjoyPayAppPastAuditConfig pastAuditConfig,Integer availableLimit){
        //获取主标题和副标题
        String  availableLimitStr = MoneyUtil.decimalFormatForYuan((availableLimit > 0 ? availableLimit : 0 ));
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
