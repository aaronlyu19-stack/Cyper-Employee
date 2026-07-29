package cn.caijiajia.hbloandeal.service.enjoypay.support;

import cn.caijiajia.debitaccount.common.constant.DebitAccountChannel;
import cn.caijiajia.debitaccount.common.constant.OpenAccountStatus;
import cn.caijiajia.debitaccount.common.constant.OpenAccountStep;
import cn.caijiajia.debitaccount.common.resp.OpenAccountStepResp;
import cn.caijiajia.debitaccount.feignclient.DebitAccountFeignClient;
import cn.caijiajia.debitaccountengine.common.resp.AccountQueryResp;
import cn.caijiajia.debitaccountengine.feignclient.DebitAccountEngineFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.EnjoyPayAccountConfig;
import cn.caijiajia.hbloandeal.bo.constant.EnjoyPayConstant;
import cn.caijiajia.hbloandeal.common.enums.EnjoyPayPageTypeEnum;
import cn.caijiajia.hbloandeal.common.enums.EnjoyPayPayTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.enjoypay.EnjoyPayAccountPageVo;
import cn.caijiajia.hbloandeal.util.EncryptionUtils;
import cn.caijiajia.tradecommon.tradebase.bo.ButtonInfo;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

import static cn.caijiajia.hbloandeal.common.enums.EnjoyPayPageTypeEnum.OPENACCOUNT;

@Service
@Slf4j
public class EnjoyPaySupportService {

    public static String WE_ACCOUNT_STATUS_SUCCESS ="微众已开通，";

    public static String BX_ACCOUNT_STATUS_SUCCESS ="百信已开通";

    public static String WE_ACCOUNT_STATUS_NOT_SUCCESS ="微众未开通，";

    public static String BX_ACCOUNT_STATUS_NOT_SUCCESS ="百信未开通";

    @Autowired
    private DebitAccountFeignClient debitAccountFeignClient;

    @Autowired
    private DebitAccountEngineFeignClient debitAccountEngineFeignClient;

    @Autowired
    private Configs configs;

    public EnjoyPayAccountPageVo.AccountCardInfo buildSuccessAccountPage(EnjoyPayPayTypeEnum payType,EnjoyPayAccountConfig accountConfig, OpenAccountStepResp openAccountStepResp,String openStatus){

        EnjoyPayAccountPageVo.CardInfo cardInfo = EnjoyPayAccountPageVo.CardInfo.builder()
                .iconUrl(choiceIconUrl(payType,accountConfig))
                .cardName(EncryptionUtils.nameEncryption(openAccountStepResp.getName())).cardNo(openAccountStepResp.getDebitCardNo())
                .cardPictureUrl(choiceCardPictureUrl(payType,accountConfig))
                .buttonDesc(choiceButtonDesc(payType,openStatus))
                .buttonStartColor(choiceStartButtonColor(payType,accountConfig))
                .buttonEndColor(choiceEndButtonColor(payType,accountConfig))
                .buttonIconUrl(choiceButtonIconUrl(payType,accountConfig,openStatus))
                .buttonUrl(choiceButtonUrl(payType,openStatus,accountConfig,openAccountStepResp.getDebitCardNo()))
                .disabled(false).build();
        return EnjoyPayAccountPageVo.AccountCardInfo.builder()
                .pageType(EnjoyPayPageTypeEnum.BIND.name())
                .payType(payType.name())
                .accountType(choiceAccountType(payType))
                .title(EnjoyPayConstant.TITLE_OF_BIND_PAY)
                .subTitle(choiceSubTitle(payType))
                .topPictureUrl(choiceTopPictureUrl(payType,accountConfig))
                .cardInfo(cardInfo)
                .pictureUrl(choicePictureUrl(payType,accountConfig,EnjoyPayPageTypeEnum.BIND.name()))
                .openAccountStatus(null)
                .alertInfo(null)
                .topBackStartColor(choiceTopBackStartColor(payType))
                .topBackEndColor(choiceTopBackEndColor(payType))
                .build();
    }

    public EnjoyPayAccountPageVo.AccountCardInfo buildFailedAccountPage(EnjoyPayPayTypeEnum payType,EnjoyPayAccountConfig accountConfig, OpenAccountStepResp openAccountStepResp,String openStatus){
        Map<String,String> logoTextMap = configs.getEnjoyPayLogoText();
        EnjoyPayAccountPageVo.CardInfo cardInfo = EnjoyPayAccountPageVo.CardInfo.builder()
                .iconUrl(choiceIconUrl(payType,accountConfig))
                .cardDesc(choiceCardDesc(payType,openStatus,logoTextMap))
                .cardPictureUrl(choiceCardPictureUrl(payType,accountConfig))
                .buttonDesc(choiceButtonDesc(payType,openStatus))
                .buttonStartColor(choiceStartButtonColor(payType,accountConfig))
                .buttonEndColor(choiceEndButtonColor(payType,accountConfig))
                .buttonIconUrl(choiceButtonIconUrl(payType,accountConfig,openStatus))
                .buttonUrl(choiceButtonUrl(payType,openStatus,accountConfig,null))
                .disabled(false)
                .build();

        EnjoyPayAccountPageVo.AlertInfo alertInfo = EnjoyPayAccountPageVo.AlertInfo.builder()
                .title(EnjoyPayConstant.ALERT_ACCOUNT_OPEN_FAIL_TIPS)
                .content(EnjoyPayConstant.ALERT_ACCOUNT_OPEN_FAIL_CONTENT)
                .positiveButton(ButtonInfo.builder().buttonDesc(EnjoyPayConstant.BUTTON_ACCOUNT_OPEN_AGAIN).disabled(false)
                        .url(choiceButtonUrl(payType,openStatus,accountConfig,null)).build()).build();

        return  EnjoyPayAccountPageVo.AccountCardInfo.builder()
                .pageType(OPENACCOUNT.name())
                .payType(payType.name())
                .accountType(choiceAccountType(payType))
                .title(EnjoyPayConstant.TITLE_OF_OPEN_ACCOUNT)
                .subTitle(choiceSubTitle(payType))
                .openAccountStatus(OpenAccountStep.FAILED.name())
                .topPictureUrl(choiceTopPictureUrl(payType,accountConfig))
                .cardInfo(cardInfo)
                .pictureUrl(choicePictureUrl(payType,accountConfig,EnjoyPayPageTypeEnum.OPENACCOUNT.name()))
                .alertInfo(alertInfo)
                .topBackStartColor(choiceTopBackStartColor(payType))
                .topBackEndColor(choiceTopBackEndColor(payType))
                .build();
    }

    public EnjoyPayAccountPageVo.AccountCardInfo buildProcessAccountPage(EnjoyPayPayTypeEnum payType,EnjoyPayAccountConfig accountConfig, OpenAccountStepResp openAccountStepResp,String openStatus){
        Map<String,String> logoTextMap = configs.getEnjoyPayLogoText();
        EnjoyPayAccountPageVo.CardInfo cardInfo = EnjoyPayAccountPageVo.CardInfo.builder()
                .iconUrl(choiceIconUrl(payType,accountConfig))
                .cardDesc(choiceCardDesc(payType,openStatus,logoTextMap))
                .cardPictureUrl(choiceCardPictureUrl(payType,accountConfig))
                .buttonDesc(choiceButtonDesc(payType,openStatus))
                .buttonStartColor(choiceStartButtonColor(payType,accountConfig))
                .buttonEndColor(choiceEndButtonColor(payType,accountConfig))
                .buttonUrl(null)
                .disabled(true)
                .build();

        return  EnjoyPayAccountPageVo.AccountCardInfo.builder()
                .pageType(OPENACCOUNT.name())
                .payType(payType.name())
                .accountType(choiceAccountType(payType))
                .title(EnjoyPayConstant.TITLE_OF_OPEN_ACCOUNT)
                .subTitle(choiceSubTitle(payType))
                .openAccountStatus(OpenAccountStep.PROCESSING.name())
                .topPictureUrl(choiceTopPictureUrl(payType,accountConfig))
                .cardInfo(cardInfo)
                .pictureUrl(choicePictureUrl(payType,accountConfig,EnjoyPayPageTypeEnum.OPENACCOUNT.name()))
                .topBackStartColor(choiceTopBackStartColor(payType))
                .topBackEndColor(choiceTopBackEndColor(payType))
                .build();

    }

    public EnjoyPayAccountPageVo.AccountCardInfo buildDefaultAccountPage(EnjoyPayPayTypeEnum payType, EnjoyPayAccountConfig accountConfig, OpenAccountStepResp openAccountStepResp,String openStatus){
        Map<String,String> logoTextMap = configs.getEnjoyPayLogoText();
        EnjoyPayAccountPageVo.CardInfo cardInfo = EnjoyPayAccountPageVo.CardInfo.builder()
                .iconUrl(choiceIconUrl(payType,accountConfig))
                .cardDesc(choiceCardDesc(payType,openStatus,logoTextMap))
                .cardPictureUrl(choiceCardPictureUrl(payType,accountConfig))
                .buttonDesc(choiceButtonDesc(payType,openStatus))
                .buttonStartColor(choiceStartButtonColor(payType,accountConfig))
                .buttonEndColor(choiceEndButtonColor(payType,accountConfig))
                .buttonIconUrl(choiceButtonIconUrl(payType,accountConfig,openStatus))
                .buttonUrl(choiceButtonUrl(payType,openStatus,accountConfig,null))
                .disabled(false)
                .build();

        return   EnjoyPayAccountPageVo.AccountCardInfo.builder()
                .pageType(OPENACCOUNT.name())
                .payType(payType.name())
                .accountType(choiceAccountType(payType))
                .title(EnjoyPayConstant.TITLE_OF_OPEN_ACCOUNT)
                .subTitle(choiceSubTitle(payType))
                .openAccountStatus(OpenAccountStep.NONE.name())
                .topPictureUrl(choiceTopPictureUrl(payType,accountConfig))
                .cardInfo(cardInfo)
                .pictureUrl(choicePictureUrl(payType,accountConfig,EnjoyPayPageTypeEnum.OPENACCOUNT.name()))
                .topBackStartColor(choiceTopBackStartColor(payType))
                .topBackEndColor(choiceTopBackEndColor(payType))
                .build();

    }

    public String choiceCardPictureUrl(EnjoyPayPayTypeEnum payType,EnjoyPayAccountConfig accountConfig){
        String cardPictureUrl = "";
        switch (payType){
            case WE_PAY:
                cardPictureUrl = accountConfig.getWeCardPictureUrl();
                break;
            case ALI_PAY:
                cardPictureUrl = accountConfig.getBxCardPictureUrl();
                break;
            case BX_MOBILE_PAY:
                cardPictureUrl = accountConfig.getBxCardPictureUrl();
                break;
            default:
                //do nothing
                break;
        }
        return cardPictureUrl;
    }

    public String choiceAccountType(EnjoyPayPayTypeEnum payType){
        String accountType = "";
        switch (payType){
            case WE_PAY:
                accountType = DebitAccountChannel.WEBANK.name();
                break;
            case ALI_PAY:
                accountType = DebitAccountChannel.BXBANK.name();
                break;
            case BX_MOBILE_PAY:
                accountType = DebitAccountChannel.BXBANK.name();
                break;
            default:
                //do nothing
                break;
        }
        return accountType;
    }

    public String choiceButtonIconUrl(EnjoyPayPayTypeEnum payType,EnjoyPayAccountConfig accountConfig,String openStatus){
        String buttonIconUrl = "";
        switch (payType){
            case WE_PAY:
                if (!"PROCESSING".equals(openStatus)){
                    buttonIconUrl = accountConfig.getWeButtonIconUrl();
                }
                break;
            case ALI_PAY:
                if (!"PROCESSING".equals(openStatus)){
                    buttonIconUrl = accountConfig.getCfButtonIconUrl();
                }
                break;
            case BX_MOBILE_PAY:
                if (!"PROCESSING".equals(openStatus)){
                    buttonIconUrl = accountConfig.getMpButtonIconUrl();
                }
                break;
            default:
                //do nothing
                break;
        }
        return buttonIconUrl;
    }

    public String choiceStartButtonColor(EnjoyPayPayTypeEnum payType,EnjoyPayAccountConfig accountConfig){
        String startButtonColor = "";
        switch (payType){
            case WE_PAY:
                startButtonColor = accountConfig.getWeButtonColorByCommon().getStartColor();
                break;
            case ALI_PAY:
                startButtonColor = accountConfig.getCfButtonColorByCommon().getStartColor();
                break;
            case BX_MOBILE_PAY:
                startButtonColor = accountConfig.getMpButtonColorByCommon().getStartColor();
                break;
            default:
                //do nothing
                break;
        }
        return startButtonColor;
    }

    public String choiceEndButtonColor(EnjoyPayPayTypeEnum payType,EnjoyPayAccountConfig accountConfig){
        String startButtonColor = "";
        switch (payType){
            case WE_PAY:
                startButtonColor = accountConfig.getWeButtonColorByCommon().getEndColor();
                break;
            case ALI_PAY:
                startButtonColor = accountConfig.getCfButtonColorByCommon().getEndColor();
                break;
            case BX_MOBILE_PAY:
                startButtonColor = accountConfig.getMpButtonColorByCommon().getEndColor();
                break;
            default:
                //do nothing
                break;
        }
        return startButtonColor;
    }

    public String choiceButtonUrl(EnjoyPayPayTypeEnum payType,String openStatus,EnjoyPayAccountConfig accountConfig,String debitCardNo){
        String buttonUrl = "";
        String os = ParameterThreadLocal.getOs();
        switch (payType){
            case WE_PAY:
                if("DONE".equals(openStatus)){
                    buttonUrl = accountConfig.getWeBankBindUrl().replace("{$}",debitCardNo);
                }else if("FAILED".equals(openStatus)){
                    buttonUrl = accountConfig.getWeBankOpenAccountUrl();
                }else if("PROCESSING".equals(openStatus)){
                    buttonUrl = null;
                }else {
                    buttonUrl = accountConfig.getWeBankOpenAccountUrl();
                }
                break;
            case ALI_PAY:
                if("SUCCESS".equals(openStatus)){
                    buttonUrl = accountConfig.getCloudFlashPayBindUrl().replace("{$}",debitCardNo);
                }else if("FAILURE".equals(openStatus)){
                    buttonUrl = accountConfig.getBxBankOpenAccountUrl();
                }else if("PROCESSING".equals(openStatus)){
                    buttonUrl = null;
                }else if("NONE".equals(openStatus)){
                    buttonUrl = accountConfig.getBxBankOpenAccountUrl();
                }
                break;
            case BX_MOBILE_PAY:
                if("SUCCESS".equals(openStatus)){
                    if (os.equals("i")){
                        buttonUrl = accountConfig.getMobilePayIosBindUrl().replace("{$}",debitCardNo);
                    }else if(os.equals("a")){
                        buttonUrl = accountConfig.getMobilePayAndroidBindUrl().replace("{$}",debitCardNo);
                    }
                }else if("FAILURE".equals(openStatus)){
                    buttonUrl = accountConfig.getBxBankOpenAccountUrl();
                }else if("PROCESSING".equals(openStatus)){
                    buttonUrl = null;
                }else if("NONE".equals(openStatus)){
                    buttonUrl = accountConfig.getBxBankOpenAccountUrl();
                }
                break;
            default:
                //do nothing
                break;
        }
        return buttonUrl;
    }

    public String choiceTopPictureUrl(EnjoyPayPayTypeEnum payType,EnjoyPayAccountConfig accountConfig){
        String topPictureUrl = "";
        switch (payType){
            case WE_PAY:
                topPictureUrl = accountConfig.getTopPictureUrlByWX();
                break;
            case ALI_PAY:
                topPictureUrl = accountConfig.getTopPictureUrlByCF();
                break;
            case BX_MOBILE_PAY:
                topPictureUrl = accountConfig.getTopPictureUrlByMP();
                break;
            default:
                //do nothing
                break;
        }
        return topPictureUrl;
    }

    public String choiceTopBackStartColor(EnjoyPayPayTypeEnum payType){
        String topBackStartColor = "";
        switch (payType){
            case WE_PAY:
                topBackStartColor = "#27B375";
                break;
            case ALI_PAY:
                topBackStartColor = "#0F89E1";
                break;
            case BX_MOBILE_PAY:
                topBackStartColor = "#192546";
                break;
            default:
                //do nothing
                break;
        }
        return topBackStartColor;
    }

    public String choiceTopBackEndColor(EnjoyPayPayTypeEnum payType){
        String topBackEndColor = "";
        switch (payType){
            case WE_PAY:
                topBackEndColor = "#6FD3A0";
                break;
            case ALI_PAY:
                topBackEndColor = "#2097ED";
                break;
            case BX_MOBILE_PAY:
                topBackEndColor = "#4F5B7A";
                break;
            default:
                //do nothing
                break;
        }
        return topBackEndColor;
    }

    public String choiceIconUrl(EnjoyPayPayTypeEnum payType,EnjoyPayAccountConfig accountConfig){
        String iconUrl = "";
        switch (payType){
            case WE_PAY:
                iconUrl = accountConfig.getIconUrlByWX();
                break;
            case ALI_PAY:
                iconUrl = accountConfig.getIconUrlByBX();
                break;
            case BX_MOBILE_PAY:
                iconUrl = accountConfig.getIconUrlByBX();
                break;
            default:
                //do nothing
                break;
        }
        return iconUrl;
    }

    public String choiceSubTitle(EnjoyPayPayTypeEnum payType){
        String subTitle = "";
        switch (payType){
            case WE_PAY:
                subTitle = EnjoyPayConstant.SUB_TITLE_WX_PAY;
                break;
            case ALI_PAY:
                subTitle = EnjoyPayConstant.SUB_TITLE_ALI_PAY;
                break;
            case BX_MOBILE_PAY:
                subTitle = EnjoyPayConstant.SUB_TITLE_MOBILE_PAY;
                break;
            default:
                //do nothing
                break;
        }
        return subTitle;
    }

    public String choicePictureUrl(EnjoyPayPayTypeEnum payType,EnjoyPayAccountConfig accountConfig,String pageType){
        String pictureUrl = "";
        String os = ParameterThreadLocal.getOs();
        switch (payType){
            case WE_PAY:
                if(pageType.equals(EnjoyPayPageTypeEnum.BIND.name())){
                    pictureUrl = accountConfig.getPictureUrlByWX();
                }else if(pageType.equals(EnjoyPayPageTypeEnum.OPENACCOUNT.name())){
                    pictureUrl = accountConfig.getPictureUrlDescribeByWX();
                }
                break;
            case ALI_PAY:
                if(pageType.equals(EnjoyPayPageTypeEnum.BIND.name())){
                    pictureUrl = accountConfig.getPictureUrlByCF();
                }else if(pageType.equals(EnjoyPayPageTypeEnum.OPENACCOUNT.name())){
                    pictureUrl = accountConfig.getPictureUrlDescribeByCF();
                }
                break;
            case BX_MOBILE_PAY:
                if(pageType.equals(EnjoyPayPageTypeEnum.BIND.name())){
                    if (os.equals("i")){
                        pictureUrl = accountConfig.getPictureUrlByIosMP();
                    }else if(os.equals("a")){
                        pictureUrl = accountConfig.getPictureUrlByAndroidMP();
                    }
                }else if(pageType.equals(EnjoyPayPageTypeEnum.OPENACCOUNT.name())){
                    pictureUrl = accountConfig.getPictureUrlDescribeByMP();
                }
                break;
            default:
                //do nothing
                break;
        }
        return pictureUrl;
    }

    public String choiceCardDesc(EnjoyPayPayTypeEnum payType,String openStatus, Map<String,String> cardDescMap) {
        String cardDesc = "";
        switch (payType) {
            case WE_PAY:
                if ("FAILED".equals(openStatus)) {
                    cardDesc = cardDescMap.get("FAILURE");
                } else if ("PROCESSING".equals(openStatus)) {
                    cardDesc = cardDescMap.get("PROCESSING");
                } else {
                    cardDesc = cardDescMap.get("NONE");
                }
                break;
            case ALI_PAY:
                 cardDesc = cardDescMap.get(openStatus);
                 break;
            case BX_MOBILE_PAY:
                 cardDesc = cardDescMap.get(openStatus);
                 break;
                 default:
                 //do nothing
                  break;
        }
        return cardDesc;
    }



        public String choiceButtonDesc(EnjoyPayPayTypeEnum payType,String openStatus){
        String buttonDesc = "";
        String os = ParameterThreadLocal.getOs();
        switch (payType){
            case WE_PAY:
                if("DONE".equals(openStatus)){
                    buttonDesc = EnjoyPayConstant.BUTTON_WX_OF_BIND;
                }else if("FAILED".equals(openStatus)){
                    buttonDesc = EnjoyPayConstant.BUTTON_ACCOUNT_OPEN_AGAIN;
                }else if("PROCESSING".equals(openStatus)){
                    buttonDesc = EnjoyPayConstant.BUTTON_ACCOUNT_OPEN_ING;
                }else {
                    buttonDesc = EnjoyPayConstant.BUTTON_ACCOUNT_OPEN;
                }
                break;
            case ALI_PAY:
                if("SUCCESS".equals(openStatus)){
                    buttonDesc = EnjoyPayConstant.BUTTON_BX_ALI_PAY_OF_BIND;
                }else if("FAILURE".equals(openStatus)){
                    buttonDesc = EnjoyPayConstant.BUTTON_ACCOUNT_OPEN_AGAIN;
                }else if("PROCESSING".equals(openStatus)){
                    buttonDesc = EnjoyPayConstant.BUTTON_ACCOUNT_OPEN_ING;
                }else if("NONE".equals(openStatus)){
                    buttonDesc = EnjoyPayConstant.BUTTON_ACCOUNT_OPEN;
                }
                break;
            case BX_MOBILE_PAY:
                if("SUCCESS".equals(openStatus)){
                    if (os.equals("i")){
                        buttonDesc = EnjoyPayConstant.BUTTON_BX_MOBILE_OF_BIND_APPLE;
                    }else if(os.equals("a")){
                        buttonDesc = EnjoyPayConstant.BUTTON_BX_MOBILE_OF_BIND_ANDROID;
                    }
                }else if("FAILURE".equals(openStatus)){
                    buttonDesc = EnjoyPayConstant.BUTTON_ACCOUNT_OPEN_AGAIN;
                }else if("PROCESSING".equals(openStatus)){
                    buttonDesc = EnjoyPayConstant.BUTTON_ACCOUNT_OPEN_ING;
                }else if("NONE".equals(openStatus)){
                    buttonDesc = EnjoyPayConstant.BUTTON_ACCOUNT_OPEN;
                }
                break;
            default:
                //do nothing
                break;
        }
        return buttonDesc;
    }

    //需不需要双开
    public boolean canDoubleOpenAccount(){
        return false;//应 REQ-8335微众银行（DCP账户方）下线应对需求，去掉老版本双开户流程
    }

    //选择动码场景
    public Map<String,String> choiceVCodeScene(String accountType){
        Map<String,String> vCodeSceneMap = Maps.newHashMap();
        vCodeSceneMap.put("vCodeScene",accountType);
        return vCodeSceneMap;

    }

    //客户端埋点
    public String buildTrackName(String uid,AccountQueryResp accountResp){
        StringBuilder sb = new StringBuilder();
        if (OpenAccountStatus.SUCCESS.equals(accountResp.getOpenStatus())){
            sb.append(BX_ACCOUNT_STATUS_SUCCESS);
        }else {
            sb.append(BX_ACCOUNT_STATUS_NOT_SUCCESS);
        }
        return sb.toString();
    }
}
