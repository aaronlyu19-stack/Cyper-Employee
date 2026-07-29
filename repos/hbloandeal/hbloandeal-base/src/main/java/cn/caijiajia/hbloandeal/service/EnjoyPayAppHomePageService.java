package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.debitaccount.common.constant.DebitAccountChannel;
import cn.caijiajia.debitaccount.common.constant.OpenAccountStatus;
import cn.caijiajia.debitaccountengine.common.req.AccountQueryReq;
import cn.caijiajia.debitaccountengine.common.resp.AccountQueryResp;
import cn.caijiajia.debitaccountengine.feignclient.DebitAccountEngineFeignClient;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.UserStatusBo;
import cn.caijiajia.hbloandeal.common.bo.EnjoyPayAppHomePageInfo;
import cn.caijiajia.hbloandeal.common.bo.QuickAction;
import cn.caijiajia.hbloandeal.common.enums.UserStatusEnum;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.mainpage.UserStatusHandler;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountService;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
public class EnjoyPayAppHomePageService {

    @Autowired
    private Configs configs;

    @Autowired
    private AccountService accountService;

    @Autowired
    private EnjoyPayAppHomePageUnacceptHandler unAcceptHandler;

    @Autowired
    private EnjoyPayAppHomePageAcceptHandler acceptHandler;

    @Autowired
    private DebitAccountEngineFeignClient debitAccountEngineFeignClient;

    @Autowired
    private UserStatusHandler userStatusHandler;

    public static String NO_ENJOY_PAY_ACCOUNT_LIMIT ="无还享花额度";

    public static String HAVE_ENJOY_PAY_ACCOUNT_LIMIT ="有还享花_";

    public static String WE_ACCOUNT_STATUS_SUCCESS ="微众已开通，";

    public static String BX_ACCOUNT_STATUS_SUCCESS ="百信已开通";

    public static String WE_ACCOUNT_STATUS_NOT_SUCCESS ="微众未开通，";

    public static String BX_ACCOUNT_STATUS_NOT_SUCCESS ="百信未开通";

    public EnjoyPayAppHomePageInfo enjoyPayAppMainPage(String uid) {
        EnjoyPayAppHomePageInfo enjoyPayHomePageInfo = EnjoyPayAppHomePageInfo.builder().build();
        Map<String,String> homePageConfigs = configs.getEnjoyPayAppHomePageConfig();
        enjoyPayHomePageInfo.setBottomCopy(homePageConfigs.get("bottomCopy"));
        enjoyPayHomePageInfo.setBottomSubCopy(homePageConfigs.get("bottomSubCopy"));

        UserStatusBo userStatusBo = userStatusHandler.getUserStatusResp(uid);
        UserStatusEnum userStatus = userStatusBo.getUserStatus();
        if (!UserStatusEnum.AUDIT_ACCEPTED.equals(userStatus)) {
            EnjoyPayAppHomePageInfo.CardInfo cardInfo = unAcceptHandler.auditCardFillHandler(userStatusBo);
            enjoyPayHomePageInfo.setApplyInfo(cardInfo);
            enjoyPayHomePageInfo.setSecondaryCardsInfo(acceptHandler.buildNoApplySecondaryCardsInfo(uid,homePageConfigs,null));

        }else {
            //判断有无还享花额度
            AccountResp account = accountService.getAccountLimit(uid, cn.caijiajia.loanutil.enums.BusinessTypeEnum.ENJOY_PAY.name());
            if (null != account){
                enjoyPayHomePageInfo.setMainCardInfo(acceptHandler.buildHaveEnjoyPayLimitCard(uid,homePageConfigs,account));
            }else {
                enjoyPayHomePageInfo.setUnOpenCardInfo(acceptHandler.buildUnOpenCardInfo(homePageConfigs));
            }
            enjoyPayHomePageInfo.setQuickAction(getQuickAction(uid));
            enjoyPayHomePageInfo.setSecondaryCardsInfo(acceptHandler.buildSecondaryCardsInfo(uid,homePageConfigs,account));
        }
        return enjoyPayHomePageInfo;
    }

    public QuickAction getQuickAction(String uid) {
        Map<String,String> homePageConfigs = configs.getEnjoyPayAppHomePageConfig();
        QuickAction quickAction = QuickAction.builder().build();
        UserStatusBo userStatusBo = userStatusHandler.getUserStatus(uid,true);
        UserStatusEnum userStatus = userStatusBo.getUserStatus();
        if(UserStatusEnum.AUDIT_DENIED.equals(userStatus)){
            quickAction.setJumpUrl(homePageConfigs.get("raiseCreditJumpUrl"));
        }else if(switchUserStatus(userStatus)){
            quickAction.setJumpUrl(homePageConfigs.get("noAcceptJumpUrl"));
        }else {
            //判断有无还享花额度
            AccountResp account = accountService.getAccountLimit(uid, cn.caijiajia.loanutil.enums.BusinessTypeEnum.ENJOY_PAY.name());
            if(null != account){
                //二维码是否要引导开户
                AccountQueryReq queryReq = new AccountQueryReq();
                queryReq.setUid(uid);
                queryReq.setDebitAccountBank(DebitAccountChannel.BXBANK);
//                AccountQueryResp accountResp = debitAccountEngineRpc.query(queryReq);
                AccountQueryResp accountResp = debitAccountEngineFeignClient.query(queryReq);
                quickAction.setStatus(accountResp.getOpenStatus().name());

                if(AppVersionConfig.supported(AppVersionEnum.BXBANK_POPDIALOG, configs)){
                    Map<String, QuickAction.PopDialog> bxBankPopupWindowConfig = configs.getBxOpenAccountPopDialogConfig();
                    if (OpenAccountStatus.NONE.name().equals(quickAction.getStatus())){
                        quickAction.setPopDialog(bxBankPopupWindowConfig.get(OpenAccountStatus.NONE.name()));
                    }
                    if (OpenAccountStatus.FAILURE.name().equals(quickAction.getStatus())){
                        quickAction.setPopDialog(bxBankPopupWindowConfig.get(OpenAccountStatus.FAILURE.name()));
                    }
                    if(OpenAccountStatus.PROCESSING.name().equals(quickAction.getStatus())){
                        quickAction.setPopDialog(bxBankPopupWindowConfig.get(OpenAccountStatus.PROCESSING.name()));
                    }
                    if(OpenAccountStatus.SUCCESS.name().equals(quickAction.getStatus())){
                        QuickAction.PopDialog popDialog = bxBankPopupWindowConfig.get(OpenAccountStatus.SUCCESS.name());
                        quickAction.setJumpUrl(popDialog.getPositiveInfo().getUrl());
                    }
                    quickAction.setTrackName(buildTrackName(uid,accountResp,true));
                    return quickAction;
                }

                quickAction.setJumpUrl(homePageConfigs.get("haveAccountJumpUrl")+accountResp.getOpenStatus().name());
                quickAction.setTrackName(buildTrackName(uid,accountResp,true));
            }else {
                quickAction.setJumpUrl(homePageConfigs.get("noAccountJumpUrl"));
                quickAction.setTrackName(buildTrackName(uid,null,false));
            }
        }
        return quickAction;
    }

    /**
     * 未审完、审核中、邀请重审 -> 申请流程
     */
    public boolean switchUserStatus(UserStatusEnum userStatus){
        switch (userStatus){
            case GUEST:
                return true;
            case NOT_APPLY:
                return true;
            case CONTRACT:
                return true;
            case PHOTO:
                return true;
            case IDENTIFICATION_NO:
                return true;
            case CREDIT_CARD:
                return true;
            case COMMON_INFO:
                return true;
            case VERIFY_MOBILE:
                return true;
            case IN_REAPPLY_TIME:
                return true;
            case AUTO_AUDITING:
                return true;
            case DS_PRE_AUDIT_FAIL:
                return true;
            case DS_APPLY_COMMITED:
                return true;
            case DS_SUCCEED:
                return true;
            default:
                //do nothing
        }
        return false;
    }

    //客户端埋点
    public String buildTrackName(String uid,AccountQueryResp accountResp,boolean haveEnjoyPayLimit){
        StringBuilder sb = new StringBuilder();
        if(!haveEnjoyPayLimit){
            sb.append(NO_ENJOY_PAY_ACCOUNT_LIMIT);
            return sb.toString();
        }
        sb.append(HAVE_ENJOY_PAY_ACCOUNT_LIMIT);
        if (OpenAccountStatus.SUCCESS.equals(accountResp.getOpenStatus())){
            sb.append(BX_ACCOUNT_STATUS_SUCCESS);
        }else {
            sb.append(BX_ACCOUNT_STATUS_NOT_SUCCESS);
        }
        return sb.toString();
    }

}
