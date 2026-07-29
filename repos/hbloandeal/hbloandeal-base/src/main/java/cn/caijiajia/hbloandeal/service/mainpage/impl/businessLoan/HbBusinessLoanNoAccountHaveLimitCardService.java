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
 * 未开通JYD账户 可以提额
 */
@Slf4j
@Service("hbBusinessLoanNoAccountHaveLimit")
public class HbBusinessLoanNoAccountHaveLimitCardService implements IMainPageCardService {

    @Autowired
    private Configs configs;

    @Autowired
    private CreditApplyInfoMemoizationService creditApplyInfoService;

    @Autowired
    private BusinessLoanSwitchService businessLoanSwitchService;

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        String uid = ParameterThreadLocal.getUid();
        boolean isShowBusinessLoan = AppVersionConfig.supported(AppVersionEnum.BUSINESS_LOAN, configs);
        Boolean businessSwitch = businessLoanSwitchService.businessLoanShowBySwitch(uid, bizTypeLimit);
        boolean showCard = configs.getBusinessLoanSwitchConfig() == 0 && isShowBusinessLoan && businessSwitch && bizTypeLimit == null;
        if(!showCard){
            return false;
        }
        CreditApplyInfoBo creditApplyInfo = creditApplyInfoService.get(uid);
        if (creditApplyInfo != null && CreditStatus.DENIED.equals(creditApplyInfo.getStatus())) {
            Integer cantRaiseLimitDays = configs.getCantRaiseLimitDays();
            Integer diffDays = DateUtil.getDiffDays(creditApplyInfo.getAuditFinishedAt(),new Date());
            int showDays = cantRaiseLimitDays - diffDays;
            return showDays <= 0;
        }
        return true;
    }

    @Override
    public AppMainPageInfo.Card fillCard(AppCardTemplate appCardTemplate, BizTypeLimit bizTypeLimit) {

        String content = appCardTemplate.getTag().getContent();

        return AppMainPageInfo.Card.builder()
                .primaryInfo(appCardTemplate.getPrimaryInfo())
                .secondaryInfo(appCardTemplate.getSecondaryInfo())
                .url(appCardTemplate.getUrl())
                .tag(AppMainPageInfo.Tag.builder()
                        .content(content)
                        .fontColor(appCardTemplate.getTag().getFontColor())
                        .backgroundColor(appCardTemplate.getTag().getBackgroundColor())
                        .build())
                .imageUrl(appCardTemplate.getImageUrl())
                .build();

    }
}
