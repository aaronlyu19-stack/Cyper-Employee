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
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.raisecredit.common.bo.creditapply.CreditApplyInfoBo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service("hbBusinessLoanApplyingService")
public class HbBusinessLoanApplyingService implements IMainPageCardService {

    @Autowired
    private CreditApplyInfoMemoizationService creditApplyInfoService;

    @Autowired
    private Configs configs;

    @Autowired
    private BusinessLoanSwitchService businessLoanSwitchService;

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        boolean isShowBusinessLoan = AppVersionConfig.supported(AppVersionEnum.BUSINESS_LOAN, configs);
        String uid = ParameterThreadLocal.getUid();
        Boolean businessSwitch = businessLoanSwitchService.businessLoanShowBySwitch(uid, bizTypeLimit);
        CreditApplyInfoBo creditApplyInfo = creditApplyInfoService.get(uid);
        if(configs.getBusinessLoanSwitchConfig()== 0 && isShowBusinessLoan && businessSwitch &&creditApplyInfo!=null &&
                (CreditStatus.AUDITING.equals(creditApplyInfo.getStatus()) ||CreditStatus.CREATED.equals(creditApplyInfo.getStatus()))){
            return true;
        }
        return false;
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
