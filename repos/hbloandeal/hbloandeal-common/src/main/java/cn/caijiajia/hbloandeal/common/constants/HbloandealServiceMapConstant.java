package cn.caijiajia.hbloandeal.common.constants;


/**
 * 借款节点枚举
 */
public class HbloandealServiceMapConstant {


    public static final String BIZ_FLOW_BIZ_SERIAL = "bizflowBizSerial";

    /**
     * 进入借款
     */
    public static final String HBLOANDEAL_TRYLEND = "00002";

    /**
     * 点击借款
     */
    public static final String HBLOANDEAL_TRYLEND_CLICKLEND = "00004";

    /**
     * 执行前置补件
     */
    public static final String HBLOANDEAL_TRYLEND_SUPPLEMENT = "00006";


    /**
     * 进入借款-结束
     */
    public static final String HBLOANDEAL_TRY_LEND_END = "00007";

    /**
     * 中断(额度不足-重)
     */
    public static final String HBLOANDEAL_HEAVY_ACCOUNT_QUIT = "00008";

    /**
     * 中断(额度不足-轻)
     */
    public static final String HBLOANDEAL_LIGHT_ACCOUNT_QUIT = "00009";

    /**
     * 中断(阻断-重)
     */
    public static final String HBLOANDEAL_HEAVY_RISK_QUIT = "00010";

    /**
     * 中断(阻断-重)
     */
    public static final String HBLOANDEAL_LIGHT_RISK_QUIT = "00011";

    /**
     * 中断(借款方案拦截-重)
     */
    public static final String HBLOANDEAL_HEAVY_LEND_PLAN_QUIT = "00012";

    /**
     * 中断(轻资产预借款路由失败-轻)
     */
    public static final String HBLOANDEAL_LIGHT_LEND_ROUTE_FAILED_QUIT = "00013";

    /**
     * 进入试算页
     */
    public static final String HBLOANDEAL_TRIALSCHEME = "00014";

    /**
     * 补充借款页信息
     */
    public static final String HBLOANDEAL_TRIALSCHEME_PAGE_INFO = "00016";

    /**
     * 执行借款营销策略
     */
    public static final String HBLOANDEAL_TRIALSCHEME_CUSTOMERSTRATEGY = "00017";


    /**
     *试算-结束
     */
    public static final String HBLOANDEAL_TRIAL_SCHEMA_END = "00018";

    /**
     * 提交借款
     */
    public static final String HBLOANDEAL_PRELEND = "00019";

    /**
     * 点击提交
     */
    public static final String HBLOANDEAL_PRELEND_CLICK = "00021";




    /**
     * 校验对客额度
     */
    public static final String HBLOANDEAL_VALIDATE_ACCOUNT = "00035";

    /**
     * 中断（对客额度拦截）
     */
    public static final String HBLOANDEAL_VALIDATE_ACCOUNT_QUIT = "00036";

    /**
     * 强制阅读
     */
    public static final String HBLOANDEAL_PRELEND_PBCAGREEMENT = "00022";

    /**
     * 资方二类户
     */
    public static final String HBLOANDEAL_PRELEND_OPENACCOUNT = "00023";

    /**
     * 执行后置补件
     */
    public static final String HBLOANDEAL_PRELEND_SUPPLEMENT = "00024";


    /**
     * 发送动码
     */
    public static final String HBLOANDEAL_SECURITYLEND_SENDVCODE = "00025";

    /**
     * 执行协议签约前置策略
     */
    public static final String HBLOANDEAL_SECURITYLEND_BEFORE_SIGNAGREEMENT = "00027";

    /**
     * 发送兜底动码
     */
    public static final String HBLOANDEAL_SECURITYLEND_VCODE_SEND = "00028";

    /**
     * 验证兜底动码
     */
    public static final String HBLOANDEAL_SECURITYLEND_VCODE_VERIFY = "00029";

    /**
     * 验证兜底动码
     */
    public static final String HBLOANDEAL_SECURITYLEND_VCODE_QUIT = "00030";


    /**
     * 执行账户安全策略
     */
    public static final String HBLOANDEAL_LEND_STRATEGY = "00031";

    /**
     * 账户安全策略返回-人脸
     */
    public static final String HBLOANDEAL_LEND_STRATEGY_RESP_FACE = "00041";

    /**
     * 账户安全策略返回-人脸 + 交易密码
     */
    public static final String HBLOANDEAL_LEND_STRATEGY_RESP_FACE_AND_PASSWORD = "00042";

    /**
     * 账户安全策略返回-交易密码
     */
    public static final String HBLOANDEAL_LEND_STRATEGY_RESP_PASSWORD = "00043";

    /**
     * 账户安全策略返回-快捷支付
     */
    public static final String HBLOANDEAL_LEND_STRATEGY_RESP_FAST = "00044";

    /**
     * 账户安全策略返回-通过
     */
    public static final String HBLOANDEAL_LEND_STRATEGY_RESP_PASS = "00045";


    /**
     * 申请放款
     */
    public static final String HBLOANDEAL_SURELEND = "00033";

    /**
     * 绑定银行卡
     */
    public static final String HBLOANDEAL_BIND_CARD = "00037";

    /**
     * 轻资产获取路由
     */
    public static final String HBLOANDEAL_LIGHT_LEND_ROUTE = "00038";


    /**
     * 获取试算卡列表
     */
    public static final String HBLOANDEAL_TRAIL_CARD_LIST = "00040";


    /********************************还款部分**************************************
    /**
     * 展示待还--点击进入
     */
    public static final String HBLOANDEAL_REPAY_PENDING_PAGE_ENTER = "11101";


    /**
     * 提交还款
     */
    public static final String HBLOANDEAL_REPAY_CHECK_SUBMIT = "11002";


    /**
     * 展示待还--进入七日待还
     */
    public static final String HBLOANDEAL_REPAY_PENDING_PAGE_SEVEN_DAY = "11103";

    /**
     * 展示待还--点击借还详情页
     */
    public static final String HBLOANDEAL_REPAY_DETAIL_PAGE = "11105";

    /**
     * 展示待还--展示借还详情页
     */
    public static final String HBLOANDEAL_REPAY_DETAIL_PAGE_DISPLAY = "11107";

    /**
     * 展示待还--进入全部待还
     */
    public static final String HBLOANDEAL_REPAY_PENDING_PAGE_TOTAL = "11104";


    /**
     * 展示待还--展示待还列表
     */
    public static final String HBLOANDEAL_REPAY_PENDING_PAGE_DISPLAY = "11108";

    /**
     * 提交已选分期或借据
     */
    public static final String HBLOANDEAL_REPAY_PENDING_PAGE_SELECT = "11203";



    /**
     * 展示试算结果页
     */
    public static final String HBLOANDEAL_REPAY_TRIAL_PAGE_ENTER = "11209";



    /**
     * (用户)提交还款申请
     */
    public static final String HBLOANDEAL_REPAY_SEND_VCODE = "11403";

    /**
     * (用户)提交还款申请
     */
    public static final String HBLOANDEAL_REPAY_REPAY_SUBMIT = "11404";

    /**
     * (系统)提交还款申请
     */
    public static final String HBLOANDEAL_REPAY_REPAY_SUBMIT_TO_RE = "11409";

    /**
     * 执行三方支付APP付款
     */
    public static final String HBLOANDEAL_REPAY_REPAY_SUBMIT_THIRD_PAY = "11410";

    /**
     * 验证动码还款
     */
    public static final String HBLOANDEAL_REPAY_VERIFY_CODE = "11405";

    /**
     * 展示还款提交结果页
     */
    public static final String HBLOANDEAL_REPAY_REPAY_SUBMIT_RESULT_PAGE = "11411";

    /**
     * 触发还款通知
     */
    public static final String HBLOANDEAL_REPAY_RESULT_MSG = "12304";

    /**
     * 触发还款通知
     */
    public static final String HBLOANDEAL_REPAY_DCP_CHECK = "00071";

    /**
     * 补充职业信息
     */
    public static final String HBLOANDEAL_SUPPLEMENT_OCCUPATION_INFO = "00069";

    /**
     * 执行借款所在地策略
     */
    public static final String HBLOANDEAL_DO_LEND_LOCATION_STRATEGY = "00070";

    /**
     * 补充婚姻信息
     */
    public static final String HBLOANDEAL_SUPPLEMENT_MARRIAGE_INFO = "00073";

    /**
     * 补充公司信息
     */
    public static final String HBLOANDEAL_SUPPLEMENT_COMPANY_INFO = "00074";

    /**
     * 补充收入信息
     */
    public static final String HBLOANDEAL_SUPPLEMENT_INCOME_INFO = "00075";

    /**
     * 补充借款用途
     */
    public static final String HBLOANDEAL_SUPPLEMENT_LEND_USE = "00072";
    /**
     * 预借款-进入借款
     */
    public static final String HBLOANDEAL_TRYLEND_PRE = "00294";

    /**
     * 预借款-进入试算页
     */
    public static final String HBLOANDEAL_TRIALSCHEME_PRE = "00052";

    /**
     * 预借款-提交借款
     */
    public static final String HBLOANDEAL_PRELEND_PRE = "00158";

    /**
     * 预借款-申请放款
     */
    public static final String HBLOANDEAL_SURELEND_PRE = "00197";

    /**
     * 预借款-获取试算卡列表
     */
    public static final String HBLOANDEAL_TRAIL_CARD_LIST_PRE = "00087";

    /**
     * 预借款-补充借款页信息
     */
    public static final String HBLOANDEAL_TRIALSCHEME_PAGE_INFO_PRE = "00130";

    /**
     * 预借款-执行补件
     */
    public static final String HBLOANDEAL_PRELEND_SUPPLEMENT_PRE = "00296";

    /**
     * 预借款-获取授信状态
     */
    public static final String HBLOANDEAL_SURELEND_APPLY_STATUS_PRE = "00090";

    /**
     * 预借款-调额调价
     */
    public static final String HBLOANDEAL_SURELEND_ADJUST_PRE = "00257";

    /**
     * 统一埋点策略
     */
    public static final String HBLOANDEAL_DO_TRACK_STRATEGY = "00435";

}
