package cn.caijiajia.hbloandeal.common.constants;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class CardOperateConstants {

    public static final int NOT_CONFIGURED_SERVICE_ERROR = 5000;
    public static final String NOT_CONFIGURED_SERVICE_MSG = "未配置场景对应的服务类";

    public static final String NOT_SELF_MSG = "请绑定本人名下的银行卡";
    public static final String NOT_SAME_PEOPLE_MSG = "请绑定首张银行卡同人名下的银行卡";
    public static final String NOT_DEBIT_CARD_MSG = "银行卡类型有误！您提交的是信用卡，请填写储蓄卡信息";
    public static final String NOT_CREDIT_CARD_MSG = "银行卡类型有误！您提交的是储蓄卡，请填写信用卡信息";

    public static final Integer CARD_NOT_SUPPORT_ERROR_CODE = 5003;

    public static final Integer CARD_BIND_ERROR_CODE = 5004;

    public static final Integer CARD_VALID_ERROR_CODE = 1000003;
    public static final String CARD_VALID_ERROR_MSG = "卡片验证失败";


    public static final Integer UNBIND_ERROR_CODE = 5006;
    public static final String UNBIND_ERROR_MSG = "删除卡移除，请稍后重新再试！";

    public static final Integer CARD_NOT_FIND_ERROR_CODE = 5006;
    public static final String CARD_NOT_FIND_ERROR_MSG = "卡片不存在";

    public static final Integer CARD_NOT_PERMIT_SET_CODE = 5007;
    public static final String CARD_NOT_PERMIT_SET_MSG = "设置默认卡只针对授信用户开放";

    public static final String CARD_VALID_OUTER = "OUTER";

    public static Map<String, List<String>> cardBindServiceMap = null;

    public static final String PRE_BIND_CARD_PREFIX = "PRE";

    /**
     * 绑卡场景
     ***/
    public static final String BIND_CREDIT_SUCCESS = "BIND_CREDIT_SUCCESS";         //授信成功用户绑卡
    public static final String BIND_CREDIT_FAIL = "BIND_CREDIT_FAIL";         //授信失败用户绑卡
    public static final String BIND_UNCREDIT_FIRST_CARD = "BIND_UNCREDIT_FIRST_CARD";         //非授信用户第一张卡
    public static final String BIND_UNCREDIT_UNFIRST_CARD = "BIND_UNCREDIT_UNFIRST_CARD";         //非授信用户非第一张卡
    public static final String BIND_AUDITING = "BIND_AUDITING";         //审核中用户绑卡

    /**
     * 绑卡节点
     ***/
    public static final String cardBindValidationNode = "cardBindValidationNode";
    public static final String cardBindSelfNode = "cardBindSelfNode";
    public static final String cardBindCheckNode = "cardBindCheckNode";
    public static final String cardBindInsertNode = "cardBindInsertNode";
    public static final String cardBindSamePeopleNode = "cardBindSamePeopleNode";
    public static final String cardBindToCardNode = "cardBindToCardNode";
    public static final String cardBindVerifyVCodeNode = "cardBindVerifyVCodeNode";
    public static final String cardBindToCardPreNode = "cardBindToCardPreNode";
    public static final String cardAssetLiteBindNode = "cardAssetLiteBindNode";

    /**
     * 解绑卡
     */
    public static Map<String, List<String>> cardUnBindServiceMap = null;
    public static final String ACCEPTED_USER_UNBIND_CARD = "ACCEPTED_USER_UNBIND_CARD";
    public static final String NO_ACCEPTED_USER_UNBIND_CARD = "NO_ACCEPTED_USER_UNBIND_CARD";
    public static final String unbindCardFromCardNode = "unbindCardFromCardNode";
    public static final String unbindCardToCardPreNode = "unbindCardToCardPreNode";

    /**
     * 设置信用卡还款日期场景
     ***/
    public static Map<String, List<String>> cardRepaymentDayServiceMap = null;
    public static final String SETREPAYMENTDAY_USER_CREDIT = "SETREPAYMENTDAY_USER_CREDIT";
    public static final String SETREPAYMENTDAY_USER_UNCREDIT = "SETREPAYMENTDAY_USER_UNCREDIT";
    public static final String SETREPAYMENTDAY_USER_CREDIT_AUDITING = "SETREPAYMENTDAY_USER_CREDIT_AUDITING";

    /**
     * 设置信用卡还款日期节点
     ***/
    public static final String cardRepaymentDayCardInfoNode = "cardRepaymentDayCardInfoNode";
    public static final String cardRepaymentDaySysNode = "cardRepaymentDaySysNode";

    /**
     * 查询卡
     */
    public static Map<String, List<String>> cardQueryMap = null;
    public static final String MY_CARD_LIST = "MY_CARD_LIST";
    public static final String cardQueryFromCarBinNode = "cardQueryFromCarBinNode";
    public static final String cardQueryCheckNode = "cardQueryCheckNode";

    public static final String MY_CARD_LIST_V2 = "MY_CARD_LIST_V2";
    public static final String cardV2QueryFromCardBinNode = "cardV2QueryFromCardBinNode";
    public static final String cardV2QueryDefaultRepayCardNode = "cardV2QueryDefaultRepayCardNode";
    public static final String cardV2QueryFromDebitSignCard = "cardV2QueryFromDebitSignCard";
    public static final String cardV2QueryUserCheckNode = "cardV2QueryUserCheckNode";

    public static final String DEBIT_CARD_LIST = "DEBIT_CARD_LIST";
    public static final String cardV2QueryBankSupportNode = "cardV2QueryBankSupportNode";

    public static final String CREDIT_CARD_LIST = "CREDIT_CARD_LIST";

    public static final String BASE_CARD_LIST = "BASE_CARD_LIST";

    public static final String PRE_LOAN_DEBIT_CARD_LIST = "PRE_LOAN_DEBIT_CARD_LIST";

    private static final String cardV2QueryDesensitizationNode = "cardV2QueryDesensitizationNode";

    /**
     * 设置卡
     */
    public static Map<String, List<String>> cardSetMap = null;
    public static final String SET_DEFAULT_REPAY_CARD = "SET_DEFAULT_REPAY_CARD";
    public static final String SET_CARD_REMIND = "SET_CARD_REMIND";
    public static final String setDefaultRepayCardNode = "setDefaultRepayCardNode";
    public static final String setRepaymentRemindNode = "setRepaymentRemindNode";

    /**
     * 绑卡V2版本
     */
    public static Map<String, List<String>> cardV2BindServiceMap = null;
    public static Map<String, List<String>> cardV2UnBindServiceMap = null;
    public static final String CARD_V2_UN_CREDIT_BIND_FIRST_CARD = "CARD_V2_UN_CREDIT_FIRST_CARD"; //非授信用户绑定第一张卡
    public static final String CARD_V2_UN_CREDIT_BIND_NO_FIRST_CARD = "CARD_V2_UN_CREDIT_NO_FIRST_CARD"; //非授信用户绑定非第一张卡
    public static final String CARD_V2_CREDIT_SUCCESS_BIND_CARD = "CARD_V2_CREDIT_SUCCESS_BIND_CARD"; //授信成功用户绑卡
    public static final String CARD_V2_AUDITING_BIND_CARD = "CARD_V2_AUDITING_BIND_CARD"; //审核中用户绑卡
    public static final String CARD_V2_CREDIT_FAIL_BIND_CARD = "CARD_V2_CREDIT_FAIL_BIND_CARD"; //授信失败用户绑卡
    public static final String CARD_V2_UN_BIND_CARD = "CARD_V2_UN_BIND_CARD"; //用户解绑
    public static final String CARD_V2_CREDIT_SUCCESS_VALID_BY_INNER = "CARD_V2_CREDIT_SUCCESS_VALID_BY_INNER"; //授信成功用户绑卡-内部验卡
    public static final String CARD_V2_CREDIT_SUCCESS_VALID_BY_OUTER = "CARD_V2_CREDIT_SUCCESS_VALID_BY_OUTER"; //授信成功用户绑卡-外部验卡

    public static final String CARD_V2_SIGN_CARD_UN_CREDIT_BIND_FIRST_CARD = "CARD_V2_SIGN_CARD_UN_CREDIT_BIND_FIRST_CARD";
    public static final String CARD_V2_SIGN_CARD_UN_CREDIT_BIND_NO_FIRST_CARD = "CARD_V2_SIGN_CARD_UN_CREDIT_BIND_NO_FIRST_CARD";
    public static final String CARD_V2_SIGN_CARD_CREDIT_SUCCESS_BIND_CARD = "CARD_V2_SIGN_CARD_CREDIT_SUCCESS_BIND_CARD";
    public static final String CARD_V2_SIGN_CARD_AUDITING_BIND_CARD = "CARD_V2_SIGN_CARD_AUDITING_BIND_CARD";
    public static final String CARD_V2_SIGN_CARD_CREDIT_FAIL_BIND_CARD = "CARD_V2_SIGN_CARD_CREDIT_FAIL_BIND_CARD";

    public static final String cardV2SignCardNode = "cardV2SignCardNode";
    public static final String cardV2AssetLiteBindNode = "cardV2AssetLiteBindNode";
    public static final String cardV2BindCheckNode = "cardV2BindCheckNode";
    public static final String cardV2BindSamePeopleNode = "cardV2BindSamePeopleNode";
    public static final String cardV2BindSelfNode = "cardV2BindSelfNode";
    public static final String cardV2BindToCardNode = "cardV2BindToCardNode";
    public static final String cardV2BindToPreNode = "cardV2BindToPreNode";
    public static final String cardV2BindVerifyVCodeNode = "cardV2BindVerifyVCodeNode";
    public static final String cardV2ValidNode = "cardV2ValidNode";
    public static final String unbindCardV2FromCardNode = "unbindCardV2FromCardNode";
    public static final String unbindCardV2ToCardPreNode = "unbindCardV2ToCardPreNode";
    public static final String unbindCardV2ToCustomerNode = "unbindCardV2ToCustomerNode";

    /**
     * 设置卡V2
     */
    public static Map<String, List<String>> cardV2SetServiceMap = null;
    public static final String CARD_V2_SET_DEFAULT_CARD = "CARD_V2_SET_DEFAULT_CARD";
    public static final String cardV2SetDefaultCardNode = "cardV2SetDefaultCardNode";
    public static final String CARD_V2_SET_REPAY_REMIND = "CARD_V2_SET_REPAY_REMIND";
    public static final String cardV2SetRepayRemindNode = "cardV2SetRepayRemindNode";
    public static final String cardV2SetThirdPartyVCodeNode = "cardV2SetThirdPartyVCodeNode";


    static {
        cardBindServiceMap = Maps.newHashMap();
        cardBindServiceMap.put(BIND_CREDIT_SUCCESS, Lists.newArrayList(
                cardBindVerifyVCodeNode,
                cardBindCheckNode,
                cardBindSelfNode,
                cardBindValidationNode,
                cardBindToCardNode,
                cardBindInsertNode,
                cardAssetLiteBindNode));
        cardBindServiceMap.put(BIND_CREDIT_FAIL, Lists.newArrayList(
                cardBindVerifyVCodeNode,
                cardBindCheckNode,
                cardBindSelfNode,
                cardBindValidationNode,
                cardBindInsertNode));
        cardBindServiceMap.put(BIND_UNCREDIT_FIRST_CARD, Lists.newArrayList(
                cardBindVerifyVCodeNode,
                cardBindCheckNode,
                cardBindValidationNode,
                cardBindToCardPreNode,
                cardBindInsertNode));
        cardBindServiceMap.put(BIND_UNCREDIT_UNFIRST_CARD, Lists.newArrayList(
                cardBindVerifyVCodeNode,
                cardBindCheckNode,
                cardBindSamePeopleNode,
                cardBindValidationNode,
                cardBindToCardPreNode,
                cardBindInsertNode));
        cardBindServiceMap.put(BIND_AUDITING, Lists.newArrayList(
                cardBindVerifyVCodeNode,
                cardBindCheckNode,
                cardBindSamePeopleNode,
                cardBindValidationNode,
                cardBindInsertNode));

        cardUnBindServiceMap = Maps.newHashMap();
        cardUnBindServiceMap.put(ACCEPTED_USER_UNBIND_CARD, Lists.newArrayList(
                unbindCardFromCardNode));
        cardUnBindServiceMap.put(NO_ACCEPTED_USER_UNBIND_CARD, Lists.newArrayList(
                unbindCardToCardPreNode));

        cardRepaymentDayServiceMap = Maps.newHashMap();
        cardRepaymentDayServiceMap.put(SETREPAYMENTDAY_USER_CREDIT, Lists.newArrayList(cardRepaymentDaySysNode, cardRepaymentDayCardInfoNode));
        cardRepaymentDayServiceMap.put(SETREPAYMENTDAY_USER_UNCREDIT, Lists.newArrayList(cardRepaymentDayCardInfoNode));
        cardRepaymentDayServiceMap.put(SETREPAYMENTDAY_USER_CREDIT_AUDITING, Lists.newArrayList(cardRepaymentDayCardInfoNode));

        cardQueryMap = Maps.newHashMap();
        cardQueryMap.put(MY_CARD_LIST, Lists.newArrayList(
                cardQueryFromCarBinNode,
                cardQueryCheckNode
        ));
        cardQueryMap.put(MY_CARD_LIST_V2, Lists.newArrayList(
                cardV2QueryUserCheckNode,
                cardV2QueryFromCardBinNode,
                cardV2QueryFromDebitSignCard,
                cardV2QueryDefaultRepayCardNode,
                cardV2QueryDesensitizationNode));
        cardQueryMap.put(DEBIT_CARD_LIST, Lists.newArrayList(
                cardV2QueryFromCardBinNode,
                cardV2QueryBankSupportNode,
                cardV2QueryDesensitizationNode
        ));
        cardQueryMap.put(CREDIT_CARD_LIST, Lists.newArrayList(
                cardV2QueryFromCardBinNode,
                cardV2QueryBankSupportNode,
                cardV2QueryDesensitizationNode
        ));
        cardQueryMap.put(BASE_CARD_LIST, Lists.newArrayList(
                cardV2QueryFromCardBinNode
        ));
        cardQueryMap.put(PRE_LOAN_DEBIT_CARD_LIST, Lists.<String>newArrayList(
                cardV2QueryFromCardBinNode,
                cardV2QueryDesensitizationNode
        ));

        cardSetMap = Maps.newHashMap();
        cardSetMap.put(SET_DEFAULT_REPAY_CARD, Lists.newArrayList(
                setDefaultRepayCardNode
        ));
        cardSetMap.put(SET_CARD_REMIND, Lists.newArrayList(
                setRepaymentRemindNode
        ));

        cardV2BindServiceMap = Maps.newHashMap();

        cardV2BindServiceMap.put(CARD_V2_SIGN_CARD_UN_CREDIT_BIND_FIRST_CARD, Lists.newArrayList(
                cardV2BindCheckNode,
                cardV2SignCardNode
        ));

        cardV2BindServiceMap.put(CARD_V2_UN_CREDIT_BIND_FIRST_CARD, Lists.newArrayList(
                cardV2BindVerifyVCodeNode,
                cardV2BindCheckNode,
                cardV2ValidNode,
                cardV2BindToPreNode
        ));

        cardV2BindServiceMap.put(CARD_V2_SIGN_CARD_UN_CREDIT_BIND_NO_FIRST_CARD, Lists.newArrayList(
                cardV2BindCheckNode,
                cardV2BindSamePeopleNode,
                cardV2SignCardNode
        ));

        cardV2BindServiceMap.put(CARD_V2_UN_CREDIT_BIND_NO_FIRST_CARD, Lists.newArrayList(
                cardV2BindVerifyVCodeNode,
                cardV2BindCheckNode,
                cardV2BindSamePeopleNode,
                cardV2ValidNode,
                cardV2BindToPreNode
        ));

        cardV2BindServiceMap.put(CARD_V2_SIGN_CARD_CREDIT_SUCCESS_BIND_CARD, Lists.newArrayList(
                cardV2BindCheckNode,
                cardV2BindSelfNode,
                cardV2SignCardNode
        ));

        cardV2BindServiceMap.put(CARD_V2_CREDIT_SUCCESS_BIND_CARD, Lists.newArrayList(
                cardV2BindVerifyVCodeNode,
                cardV2BindCheckNode,
                cardV2BindSelfNode,
                cardV2ValidNode,
                cardV2BindToCardNode,
                cardV2AssetLiteBindNode
        ));
        cardV2BindServiceMap.put(CARD_V2_CREDIT_SUCCESS_VALID_BY_INNER, Lists.newArrayList(
                cardV2BindVerifyVCodeNode,
                cardV2BindCheckNode,
                cardV2BindSelfNode,
                cardV2ValidNode,
                cardV2BindToCardNode
        ));
        cardV2BindServiceMap.put(CARD_V2_CREDIT_SUCCESS_VALID_BY_OUTER, Lists.newArrayList(
                cardV2BindVerifyVCodeNode,
                cardV2BindCheckNode,
                cardV2BindSelfNode,
                cardV2AssetLiteBindNode,
                cardV2BindToCardNode
        ));

        cardV2BindServiceMap.put(CARD_V2_SIGN_CARD_AUDITING_BIND_CARD, Lists.newArrayList(
                cardV2BindCheckNode,
                cardV2BindSamePeopleNode,
                cardV2SignCardNode
        ));

        cardV2BindServiceMap.put(CARD_V2_AUDITING_BIND_CARD, Lists.newArrayList(
                cardV2BindVerifyVCodeNode,
                cardV2BindCheckNode,
                cardV2BindSamePeopleNode,
                cardV2ValidNode,
                cardV2BindToPreNode
        ));

        cardV2BindServiceMap.put(CARD_V2_SIGN_CARD_CREDIT_FAIL_BIND_CARD, Lists.newArrayList(
                cardV2BindCheckNode,
                cardV2BindSelfNode,
                cardV2SignCardNode
        ));

        cardV2BindServiceMap.put(CARD_V2_CREDIT_FAIL_BIND_CARD, Lists.newArrayList(
                cardV2BindVerifyVCodeNode,
                cardV2BindCheckNode,
                cardV2BindSelfNode,
                cardV2ValidNode,
                cardV2BindToPreNode
        ));
        cardV2UnBindServiceMap = Maps.newHashMap();
        cardV2UnBindServiceMap.put(CARD_V2_UN_BIND_CARD, Lists.newArrayList(
                unbindCardV2ToCustomerNode,
                unbindCardV2ToCardPreNode,
                unbindCardV2FromCardNode
        ));

        cardV2SetServiceMap = Maps.newHashMap();
        cardV2SetServiceMap.put(CARD_V2_SET_DEFAULT_CARD, Lists.newArrayList(
                cardV2SetThirdPartyVCodeNode,
                cardV2SetDefaultCardNode
        ));
        cardV2SetServiceMap.put(CARD_V2_SET_REPAY_REMIND, Lists.newArrayList(
                cardV2SetRepayRemindNode
        ));
    }

    public static List<String> queryCardBindService(String key) {
        return cardBindServiceMap.get(key);
    }

    public static List<String> queryCardUnBindService(String key) {
        return cardUnBindServiceMap.get(key);
    }

    public static List<String> queryCardRepaymentDayService(String key) {
        return cardRepaymentDayServiceMap.get(key);
    }

    public static List<String> queryCardQueryService(String key) {
        return cardQueryMap.get(key);
    }

    public static List<String> queryCardSetService(String key) {
        return cardSetMap.get(key);
    }

    /**
     * 卡相关V2版本
     */
    public static List<String> queryCardV2BindService(String key) {
        return cardV2BindServiceMap.get(key);
    }

    public static List<String> queryCardV2SetService(String key) {
        return cardV2SetServiceMap.get(key);
    }

    public static List<String> queryCardV2UnBindService(String key) {
        return cardV2UnBindServiceMap.get(key);
    }
}
