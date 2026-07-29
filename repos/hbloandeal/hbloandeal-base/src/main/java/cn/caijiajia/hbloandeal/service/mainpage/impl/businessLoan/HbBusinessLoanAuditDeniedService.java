package cn.caijiajia.hbloandeal.service.mainpage.impl.businessLoan;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.constant.CreditStatus;
import cn.caijiajia.hbloandeal.bo.mainpage.AppCardTemplate;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.mainpage.BusinessLoanSwitchService;
import cn.caijiajia.hbloandeal.service.mainpage.IMainPageCardService;
import cn.caijiajia.hbloandeal.service.mainpage.memoization.CreditApplyInfoMemoizationService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.raisecredit.common.bo.creditapply.CreditApplyInfoBo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author shehong
 * @date 2019/8/21
 */
@Slf4j
@Service("hbBusinessLoanAuditDeniedService")
public class HbBusinessLoanAuditDeniedService implements IMainPageCardService {

    @Autowired
    private CreditApplyInfoMemoizationService creditApplyInfoService;

    @Autowired
    private Configs configs;

    @Autowired
    private BusinessLoanSwitchService businessLoanSwitchService;

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        String uid = ParameterThreadLocal.getUid();
        Boolean businessSwitch = businessLoanSwitchService.businessLoanShowBySwitch(uid, bizTypeLimit);
        boolean isShowBusinessLoan = AppVersionConfig.supported(AppVersionEnum.BUSINESS_LOAN, configs);
        boolean showBussinessLoanCard = configs.getBusinessLoanSwitchConfig() == 0 && isShowBusinessLoan && businessSwitch;
        if(!showBussinessLoanCard){
            return false;
        }
        CreditApplyInfoBo creditApplyInfo = creditApplyInfoService.get(uid);
        if (creditApplyInfo == null) {
            return false;
        }
        Integer cantRaiseLimitDays = configs.getCantRaiseLimitDays();
        Integer diffDays = DateUtil.getDiffDays(creditApplyInfo.getAuditFinishedAt(),new Date());
        int showDays = cantRaiseLimitDays - diffDays;
        return CreditStatus.DENIED.equals(creditApplyInfo.getStatus()) && showDays > 0;
    }

    @Override
    public AppMainPageInfo.Card fillCard(AppCardTemplate appCardTemplate, BizTypeLimit bizTypeLimit) {
        String uid = ParameterThreadLocal.getUid();
        CreditApplyInfoBo creditApplyInfo = creditApplyInfoService.get(uid);
        if (creditApplyInfo == null) {
            return null;
        }
        Integer cantRaiseLimitDays = configs.getCantRaiseLimitDays();
        Integer diffDays = DateUtil.getDiffDays(creditApplyInfo.getAuditFinishedAt(),new Date());
        int showDays = cantRaiseLimitDays - diffDays;
        String secondaryInfo = String.format(appCardTemplate.getSecondaryInfo(), showDays);
        return AppMainPageInfo.Card.builder()
                .primaryInfo(appCardTemplate.getPrimaryInfo())
                .secondaryInfo(secondaryInfo)
                .url(appCardTemplate.getUrl())
                .tag(AppMainPageInfo.Tag.builder()
                        .content(appCardTemplate.getTag().getContent())
                        .fontColor(appCardTemplate.getTag().getFontColor())
                        .backgroundColor(appCardTemplate.getTag().getBackgroundColor())
                        .build())
                .imageUrl(appCardTemplate.getImageUrl())
                .build();
    }
}
