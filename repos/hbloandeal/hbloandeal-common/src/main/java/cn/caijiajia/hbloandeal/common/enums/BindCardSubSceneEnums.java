package cn.caijiajia.hbloandeal.common.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;

/**
 * @author huanghao
 */

public enum BindCardSubSceneEnums {

    WALLET_HB_DEFAULT_CARD("我的银行卡页-更换还呗默认还款卡"),
    WALLET_EP_DEFAULT_CARD("我的银行卡页-更换还享花默认还款卡"),
    WALLET_ASSET_L_DEFAULT_CARD("我的银行卡页-轻资产更换默认还款卡"),
    TRIAL_SCHEME_NEW_BIND_CARD("借款第二步绑新卡"),
    PRE_LEND_BIND_CARD("借款第三步骤提交借款发动码"),
    REPAY_NEW_BIND_CARD("还款提交页新增绑卡"),
    REPAY_SUBMIT_SIGN("还款提交页动码签约"),
    DCP_OPEN_NEW_BIND("还享花开户新绑卡"),
    LEND_RESULT_PAGE_RESIGN("借款结果页重新签约"),
    BILL_PAGE_RESIGN("待还页重新签约"),
    MY_CARD_PAGE_RESIGN("我的银行卡页重新签约"),
    UPDATE_RESERVATION("更新预留信息"),
    MY_CARD_NEW_BIND_CARD("我的银行卡页-新增绑卡");


    @Getter
    private String desc;

    BindCardSubSceneEnums(String desc) {
        this.desc = desc;
    }

    public static Boolean isDefaultCardSetScene(String subScene) {
        List<String> setDefaultCardSubScenes = Arrays.asList(WALLET_HB_DEFAULT_CARD.name(), WALLET_EP_DEFAULT_CARD.name(), WALLET_ASSET_L_DEFAULT_CARD.name());
        return setDefaultCardSubScenes.contains(subScene);
    }
}
