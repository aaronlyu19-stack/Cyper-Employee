package cn.caijiajia.lendengine.common.constant;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @description
 * @create 2018-11-22 下午2:30
 */
public class BlockedSenceConstants {

    public static final Integer LOAN_STEP_ONE_INTO = 100;
    public static final Integer LOAN_STEP_ONE_IDENTITY_NOT_PASS = 200;
    public static final Integer LOAN_STEP_ONE_AUDITING_NOT_PASS = 300;
    public static final Integer LOAN_STEP_ONE_PROCESSING = 400;
    public static final Integer LOAN_STEP_ONE_BLOCK_CODE = 500;
    public static final Integer LOAN_STEP_ONE_CREDIT_CHANNEL = 600;
    public static final Integer LOAN_STEP_ONE_SKIP_ONE_KEY_PASS = 610;
    public static final Integer LOAN_STEP_ONE_RISK_BLOCK_CODE = 700;
    public static final Integer LOAN_STEP_ONE_RISK_BLOCK_PASS = 710;
    public static final Integer LOAN_STEP_ONE_NO_LIGHT_NOT_HAVE_HEAVY = 800;
    public static final Integer LOAN_STEP_ONE_AVAILABLELIMIT_LESS_THAN_MINLIMIT = 900;
    public static final Integer LOAN_STEP_ONE_LIMIT_MIXED_CHECK = 1000;
    public static final Integer LOAN_STEP_ONE_HEAVY_HUGE_LOAN_LP = 1100;
    public static final Integer LOAN_STEP_ONE_ZHONGYUAN_NOT_SUPPORT = 1200;
    public static final Integer LOAN_STEP_ONE_HEAVY_HUGE_LOAN_NOT_SUPPORT_LIGHT_ASSET = 1300;
    public static final Integer LOAN_STEP_ONE_TRIAL_ERR = 1400;
    public static final Integer LOAN_STEP_ONE_DEFAULT = 1450;
    public static final Integer LOAN_STEP_ONE_PASS = 1500;
    public static final Integer LOAN_STEP_TWO_LEND_AMOUNT_CHECK = 1600;
    public static final Integer LOAN_STEP_TWO_LEND_MAX_AMOUNT = 1700;
    public static final Integer LOAN_STEP_TWO_BG_SERVER_ERR = 1800;
    public static final Integer LOAN_STEP_TWO_DEFAULT = 1850;
    public static final Integer LOAN_STEP_TWO_PASS = 1900;
    public static final Integer LOAN_STEP_THREE_LEND_DATA_ERR = 2000;
    public static final Integer LOAN_STEP_THREE_USER_AUDIT_NOT_PASS = 2100;
    public static final Integer LOAN_STEP_THREE_INSURE_CHECK_ERROR = 2200;
    public static final Integer LOAN_STEP_THREE_LEND_AMOUNT_MORE_THAN_AVAILABLELIMIT = 2300;
    public static final Integer LOAN_STEP_THREE_LEND_AMOUNT_CHECK = 2400;
    public static final Integer LOAN_STEP_THREE_NO_ASSET = 2500;
    public static final Integer LOAN_STEP_THREE_STAGE_AMOUNT_LIMIT = 2600;
    public static final Integer LOAN_STEP_THREE_LEND_MAX_AMOUNT_LIMIT = 2700;
    public static final Integer LOAN_STEP_THREE_DEFAULT = 2750;
    public static final Integer LOAN_STEP_THREE_PASS = 2800;
    public static final Integer LOAN_STEP_END_LEND_DATA_ERR = 2900;
    public static final Integer LOAN_STEP_END_INSURE_CHECK_FAIL = 3000;
    public static final Integer LOAN_STEP_END_LEND_AMOUNT_CHECK = 3100;
    public static final Integer LOAN_STEP_END_USER_AUDIT_NOT_PASS = 3200;
    public static final Integer LOAN_STEP_END_RISK_BLOCK = 3300;
    public static final Integer LOAN_STEP_END_LEND_AMOUNT_MORE_THAN_AVAILABLELIMIT = 3400;
    public static final Integer LOAN_STEP_END_STAGE_AMOUNT_LIMIT = 3500;
    public static final Integer LOAN_STEP_END_LEND_MAX_AMOUNT_LIMIT = 3600;
    public static final Integer LOAN_STEP_END_NOT_CONFIGURE_PRODUCTID= 3700;
    public static final Integer LOAN_STEP_END_NOT_SAME_CARD = 3800;
    public static final Integer LOAN_STEP_END_RESUBMIT_LEND = 3900;
    public static final Integer LOAN_STEP_END_RISK_REJECT = 4000;
    public static final Integer LOAN_STEP_END_RISK_AUDITING = 4010;
    public static final Integer LOAN_STEP_END_RISK_AUDITED = 4020;
    public static final Integer LOAN_STEP_END_DEFAULT = 4050;
    public static final Integer LOAN_STEP_END_PASS = 4100;

    //需要监控的阻断场景map
    public static final Map<Integer,String> blockedSenceMap = new HashMap();

    static {
        blockedSenceMap.put(LOAN_STEP_ONE_INTO,"into");
        blockedSenceMap.put(LOAN_STEP_ONE_IDENTITY_NOT_PASS,"身份信息检查未通过");
        blockedSenceMap.put(LOAN_STEP_ONE_AUDITING_NOT_PASS,"用户审核状态未通过");
        blockedSenceMap.put(LOAN_STEP_ONE_PROCESSING,"一键贷二期处理中拦截");
        blockedSenceMap.put(LOAN_STEP_ONE_BLOCK_CODE,"一键贷二期管制码拦截");
        blockedSenceMap.put(LOAN_STEP_ONE_CREDIT_CHANNEL,"一键贷二期无可授信渠道");
        blockedSenceMap.put(LOAN_STEP_ONE_SKIP_ONE_KEY_PASS,"通过一键贷二期进入正常借款");
        blockedSenceMap.put(LOAN_STEP_ONE_RISK_BLOCK_CODE,"借款风控管制码拦截");
        blockedSenceMap.put(LOAN_STEP_ONE_RISK_BLOCK_PASS,"通过借款风控管制码检查");
        blockedSenceMap.put(LOAN_STEP_ONE_NO_LIGHT_NOT_HAVE_HEAVY,"非轻资产借款但无重资产账户");
        blockedSenceMap.put(LOAN_STEP_ONE_AVAILABLELIMIT_LESS_THAN_MINLIMIT,"可用额度小于系统允许的最小借款金额");
        blockedSenceMap.put(LOAN_STEP_ONE_LIMIT_MIXED_CHECK,"额度混⽤检查拦截");
        blockedSenceMap.put(LOAN_STEP_ONE_HEAVY_HUGE_LOAN_LP,"重资产大额贷业务⾛LP拦截检查");
        blockedSenceMap.put(LOAN_STEP_ONE_ZHONGYUAN_NOT_SUPPORT,"中原大额贷资方不⽀持拦截");
        blockedSenceMap.put(LOAN_STEP_ONE_HEAVY_HUGE_LOAN_NOT_SUPPORT_LIGHT_ASSET,"重资产大额贷不⽀持轻资产方拦截");
        blockedSenceMap.put(LOAN_STEP_ONE_TRIAL_ERR,"试算异常拦截");
        blockedSenceMap.put(LOAN_STEP_ONE_DEFAULT, "第一步异常默认");
        blockedSenceMap.put(LOAN_STEP_ONE_PASS,"pass");
        blockedSenceMap.put(LOAN_STEP_TWO_LEND_AMOUNT_CHECK,"借款金额检查拦截");
        blockedSenceMap.put(LOAN_STEP_TWO_LEND_MAX_AMOUNT,"单笔最大借款金额拦截");
        blockedSenceMap.put(LOAN_STEP_TWO_BG_SERVER_ERR,"BG服务异常拦截");
        blockedSenceMap.put(LOAN_STEP_TWO_DEFAULT, "第二步异常默认");
        blockedSenceMap.put(LOAN_STEP_TWO_PASS,"pass");
        blockedSenceMap.put(LOAN_STEP_THREE_LEND_DATA_ERR,"借款数据异常拦截");
        blockedSenceMap.put(LOAN_STEP_THREE_USER_AUDIT_NOT_PASS,"⽤户审核状态未通过");
        blockedSenceMap.put(LOAN_STEP_THREE_INSURE_CHECK_ERROR,"保险校验失败拦截");
        blockedSenceMap.put(LOAN_STEP_THREE_LEND_AMOUNT_MORE_THAN_AVAILABLELIMIT,"借款金额超过可用额度拦截");
        blockedSenceMap.put(LOAN_STEP_THREE_LEND_AMOUNT_CHECK,"借款金额检查拦截");
        blockedSenceMap.put(LOAN_STEP_THREE_NO_ASSET,"后置路由无资方拦截");
        blockedSenceMap.put(LOAN_STEP_THREE_STAGE_AMOUNT_LIMIT,"分期金额限制拦截");
        blockedSenceMap.put(LOAN_STEP_THREE_LEND_MAX_AMOUNT_LIMIT,"单笔最大借款金额限制拦截");
        blockedSenceMap.put(LOAN_STEP_THREE_DEFAULT,"第三步异常默认");
        blockedSenceMap.put(LOAN_STEP_THREE_PASS,"pass");
        blockedSenceMap.put(LOAN_STEP_END_LEND_DATA_ERR,"借款数据异常拦截");
        blockedSenceMap.put(LOAN_STEP_END_INSURE_CHECK_FAIL,"保险校验失败拦截");
        blockedSenceMap.put(LOAN_STEP_END_LEND_AMOUNT_CHECK,"借款⾦额检查拦截");
        blockedSenceMap.put(LOAN_STEP_END_USER_AUDIT_NOT_PASS,"⽤户审核状态未通过");
        blockedSenceMap.put(LOAN_STEP_END_RISK_BLOCK,"风控管制拦截");
        blockedSenceMap.put(LOAN_STEP_END_LEND_AMOUNT_MORE_THAN_AVAILABLELIMIT,"借款金额超过可用额度拦截");
        blockedSenceMap.put(LOAN_STEP_END_STAGE_AMOUNT_LIMIT,"分期金额限制拦截");
        blockedSenceMap.put(LOAN_STEP_END_LEND_MAX_AMOUNT_LIMIT,"单笔最大借款⾦额限制拦截");
        blockedSenceMap.put(LOAN_STEP_END_NOT_CONFIGURE_PRODUCTID,"没有配置productId映射异常拦截");
        blockedSenceMap.put(LOAN_STEP_END_NOT_SAME_CARD,"非同卡进出拦截");
        blockedSenceMap.put(LOAN_STEP_END_RESUBMIT_LEND,"重复提交借款拦截");
        blockedSenceMap.put(LOAN_STEP_END_RISK_REJECT,"风控拒绝拦截");
        blockedSenceMap.put(LOAN_STEP_END_RISK_AUDITING,"风控审核中");
        blockedSenceMap.put(LOAN_STEP_END_RISK_AUDITED,"风控审核通过");
        blockedSenceMap.put(LOAN_STEP_END_DEFAULT,"第四步异常默认");
        blockedSenceMap.put(LOAN_STEP_END_PASS,"pass");
    }

    public static String getBlockedSence(Integer key) {
        return blockedSenceMap.get(key);
    }
}
