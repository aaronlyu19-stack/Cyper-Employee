package cn.caijiajia.hbloandeal.contants;

/**
 * @author zhuoLing2298
 * @description SwitchConstant
 * @date 2021/10/25 6:36 下午
 */
public class SwitchConstant {


    /**
     * 关闭状态
     */
    public static final Integer OFF = 0;

    /**
     * 开启状态
     */

    public static final Integer ON = 1;

    /**
     * 预借款所在地开关
     */
    public static final String PRELOAN_LOCATION_SWITCH = "preloanLocationSwitch";

    /**
     * 结清证明处理uid开关
     */
    public static final String SETTLE_CERTIFICATE_UID = "settle_certificate_uid";

    /**
     * 老版本APP还款读取repayengine 数据开关
     */
    public static final String TRANS_LOG_READ_FROM_RE_SWITCH = "transLogReadFromReSwitch";

    /**
     * 借款记录处理开还--on:tradeorder, off:防腐层
     */
    public static final String ORDER_LIST_SWITCH = "order_list_switch";

    /**
     * 借还详情docking开关
     */
    public static final String REPAY_DETAIL_DOCKING_SWITCH = "repay_detail_docking_switch";

    /**
     * 借款倒计时首页是否提示借款弹窗开关
     */
    public static final String LEND_COUNTDOWN_HOME_PAGE = "lend_countdown_home_page_switch";

    /**
     * 借款倒计时第一步是否提示借款弹窗开关
     */
    public static final String LEND_COUNTDOWN_TRY_LEND_PAGE = "countdown_try_lend_page_switch";

    /**
     * 一键绑卡-灰度控制
     */
    public static final String QUICK_BIND_CARD_CONTROL = "quick_bind_card_control";

    /**
     * 一键绑卡还款展示-灰度控制
     */
    public static final String REPAY_QUICK_BIND_CARD_CONTROL = "repay_quick_bind_card_control";

    /**
     * 一键绑卡我的银行卡展示-灰度控制
     */
    public static final String WALLET_QUICK_BIND_CARD_CONTROL = "hbloandeal_wallet_quick_bind_card_control_switch";

    /**
     * 一键绑卡还享花展示-灰度控制
     */
    public static final String OPEN_QUICK_BIND_CARD_CONTROL = "open_quick_bind_card_control";

    /**
     * 一键绑卡预借款展示-灰度控制
     */
    public static final String PRE_LOAN_QUICK_BIND_CARD_CONTROL = "pre_loan_quick_bind_card_control";

    /**
     * 轻资产借款居住地灰度控制
     */
    public static final String LIGHT_LEND_LOCATION_SWITCH = "light_lend_location_switch";


    /**
     * 轻资产还款详情-灰度控制
     */
    public static final String LIGHT_LEND_REPAY_DETAIL_SWITCH = "light_lend_repay_detail_switch";

    /**
     * 待还订单试算异步化
     */
    public static final String PENDING_ORDER_TRIAL_ASYNC = "pending_order_trial_async";

    /**
     * 借款4.0 - 轻资产业务补件项流程配置-灰度控制
     */
    public static final String LIGHT_LEND_EXECUTION_ITEM_SWITCH = "light_lend_execution_item_switch";
}
