package cn.caijiajia.lendengine.common.constant;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by roderickWang on 5/19/17.
 */
public class MessageTrigger {
    //通知中心Trigger
    public static final String BT_LOAN_SUCCESS = "BT_LOAN_SUCCESS";
    public static final String BT_LOAN_AUDITING = "BT_LOAN_AUDITING";
    public static final String BT_LOAN_FAILED_BY_BANK = "BT_LOAN_FAILED_BY_BANK";
    public static final String BT_LOAN_FAILED_BY_BANK_STAGE = "BT_LOAN_FAILED_BY_BANK_STAGE";//18，24期
    public static final String BT_LOAN_FAILED = "BT_LOAN_FAILED";

    public static final String ENJOY_PAY_LOAN_SUCCESS = "ENJOY_PAY_LOAN_SUCCESS";
    public static final String ENJOY_PAY_LOAN_FAILED = "ENJOY_PAY_LOAN_FAILED";

    public static final String CT_PAY_LOAN_SUCCESS = "CT_PAY_LOAN_SUCCESS";
    public static final String CT_PAY_LOAN_FAILED = "CT_PAY_LOAN_FAILED";
    public static final String CT_LOAN_FAILED = "CT_LOAN_FAILED";
    public static final String CT_LOAN_AUDITING = "CT_LOAN_AUDITING";


    public static final String FLASH_PAY_LOAN_SUCCESS = "FLASH_PAY_LOAN_SUCCESS";
    public static final String FLASH_PAY_LOAN_FAILED = "FLASH_PAY_LOAN_FAILED";
    public static final String FLASH_PAY_EMPLOYEE_LOAN_SUCCESS = "FLASH_PAY_LOAN_SUCCESS";
    public static final String FLASH_PAY_EMPLOYEE_LOAN_FAILED = "FLASH_PAY_LOAN_FAILED";

    public static final String HUGE_LOAN_OFFLINE_LOAN_SUCCESS = "HUGE_LOAN_OFFLINE_LOAN_SUCCESS";
    public static final String HUGE_LOAN_OFFLINE_LOAN_FAILED = "HUGE_LOAN_OFFLINE_LOAN_FAILED";

    public static final String CASH_LOAN_SUCCESS = "CASH_LOAN_SUCCESS";
    public static final String CASH_LOAN_AUDITING = "CASH_LOAN_AUDITING";
    public static final String CASH_LOAN_FAILED_BY_BANK = "CASH_LOAN_FAILED_BY_BANK";
    public static final String CASH_LOAN_FAILED_BY_BANK_STAGE = "CASH_LOAN_FAILED_BY_BANK_STAGE";//18，24期

    public static final String CASH_LOAN_FAILED = "CASH_LOAN_FAILED";

    public static final String HUGE_LOAN_SUCCESS = "HUGE_LOAN_SUCCESS";
    public static final String HUGE_LOAN_AUDITING = "HUGE_LOAN_AUDITING";
    public static final String HUGE_LOAN_FAILED_BY_BANK = "HUGE_LOAN_FAILED_BY_BANK";
    public static final String HUGE_LOAN_FAILED_BY_BANK_STAGE = "HUGE_LOAN_FAILED_BY_BANK_STAGE";//18，24期
    public static final String HUGE_LOAN_FAILED = "HUGE_LOAN_FAILED";

    /**
     * 备用金放款失败短信模板trigger
     */
    public static final String HB_IMPREST_FAILED_BY_BANK = "HB_IMPREST_FAILED_BY_BANK";

    public static final String BL_LOAN_SUCCESS = "HUGE_LOAN_SUCCESS";
    public static final String BL_LOAN_AUDITING = "HUGE_LOAN_AUDITING";
    public static final String BL_LOAN_FAILED_BY_BANK = "HUGE_LOAN_FAILED_BY_BANK";
    public static final String BL_LOAN_FAILED = "HUGE_LOAN_FAILED";


    public static final String SEAMLESS_LOAN_SUCCESS_TRIGGER = "SEAMLESS_LOAN_SUCCESS";
    //一键贷导流
    public static final String ONE_KEY_DL_LEND_SUCCESS = "loanproduct.trigger.oneKeyDlLendSuccess";
    public static final String ONE_KEY_DL_LEND_FAIL = "loanproduct.trigger.oneKeyDlLendFail";
    public static final String ONE_KEY_DL_LEND_FAIL_BY_CARD = "loanproduct.trigger.oneKeyDlLendFailByCard";

    //以下两个为促动激活流程用
    public static final String BT_LOAN_H5_ACTIVE_BEGIN = "BT_LOAN_H5_ACTIVE_BEGIN";
    public static final String BT_LOAN_H5_ACTIVE_TIMEOUT = "BT_LOAN_H5_ACTIVE_TIMEOUT";

    public static final String BOC_LOAN_SUCCESS = "BOC_LOAN_SUCCESS";

    public static final String BOC_LOAN_FAILED_BY_LIMIT = "BOC_LOAN_FAILED_BY_LIMIT";
    public static final String BOC_LOAN_FAILED_BY_CARD = "BOC_LOAN_FAILED_BY_CARD";

    public static final String LOAN_FAILED_BY_BANK_18_24_STAGE = "LOAN_FAILED_BY_BANK_18_24_STAGE";//18，24期失败短信trigger

    public static final String API_ZHONHXIN_LEND_SUCCESS = "API_ZHONHXIN_LEND_SUCCESS";
    public static final String API_ZHONHXIN_LEND_FAILED = "API_ZHONHXIN_LEND_FAILED";
    public static final String API_ZHONHXIN_LEND_REJECTED = "API_ZHONHXIN_LEND_REJECTED";

    public static final Map<String,String> FAILED_BY_BANK_TRIGGER = new HashMap();
    public static final Map<String,String> FAILED_TRIGGER = new HashMap();
    public static final Map<String,String> SUCCESS_TRIGGER = new HashMap();
    public static final Map<String,String> AUDITING_TRIGGER = new HashMap();

    public static final String LE_LIGHT_LEND_SUCCESS = "LE_LIGHT_LEND_SUCCESS";
    public static final String LE_LIGHT_LEND_REJECT = "LE_LIGHT_LEND_REJECT";
    public static final String LE_LIGHT_LEND_FAILED = "LE_LIGHT_LEND_FAILED";

    static {
        FAILED_BY_BANK_TRIGGER.put("HUGE_LOAN", HUGE_LOAN_FAILED_BY_BANK);
        FAILED_BY_BANK_TRIGGER.put("ENJOY_PAY", ENJOY_PAY_LOAN_FAILED);
        FAILED_BY_BANK_TRIGGER.put("ECOM_PAY", ENJOY_PAY_LOAN_FAILED);
        FAILED_BY_BANK_TRIGGER.put("FLASH_PAY", FLASH_PAY_LOAN_FAILED);
        FAILED_BY_BANK_TRIGGER.put("HUGE_LOAN_OFFLINE", HUGE_LOAN_OFFLINE_LOAN_FAILED);
        FAILED_BY_BANK_TRIGGER.put("LARGE_LOAN", CASH_LOAN_FAILED_BY_BANK);
        FAILED_BY_BANK_TRIGGER.put("CASH", CASH_LOAN_FAILED_BY_BANK);
        FAILED_BY_BANK_TRIGGER.put("TRIAL_FUND", CASH_LOAN_FAILED_BY_BANK);
        FAILED_BY_BANK_TRIGGER.put("BUSINESS_LOAN", CASH_LOAN_FAILED_BY_BANK);
        FAILED_BY_BANK_TRIGGER.put("CREDIT_TRANSACTION", CT_PAY_LOAN_FAILED);
        FAILED_BY_BANK_TRIGGER.put("FLASH_PAY_EMPLOYEE", FLASH_PAY_EMPLOYEE_LOAN_FAILED);

        SUCCESS_TRIGGER.put("HUGE_LOAN", HUGE_LOAN_SUCCESS);
        SUCCESS_TRIGGER.put("ENJOY_PAY", ENJOY_PAY_LOAN_SUCCESS);
        SUCCESS_TRIGGER.put("ECOM_PAY", ENJOY_PAY_LOAN_SUCCESS);
        SUCCESS_TRIGGER.put("FLASH_PAY", FLASH_PAY_LOAN_SUCCESS);
        SUCCESS_TRIGGER.put("HUGE_LOAN_OFFLINE", HUGE_LOAN_OFFLINE_LOAN_SUCCESS);
        SUCCESS_TRIGGER.put("LARGE_LOAN", CASH_LOAN_SUCCESS);
        SUCCESS_TRIGGER.put("CASH", CASH_LOAN_SUCCESS);
        SUCCESS_TRIGGER.put("TRIAL_FUND", CASH_LOAN_SUCCESS);
        SUCCESS_TRIGGER.put("BUSINESS_LOAN", CASH_LOAN_SUCCESS);
        SUCCESS_TRIGGER.put("CREDIT_TRANSACTION", CT_PAY_LOAN_SUCCESS);
        SUCCESS_TRIGGER.put("HB_IMPREST", CASH_LOAN_SUCCESS);
        SUCCESS_TRIGGER.put("FLASH_PAY_EMPLOYEE", FLASH_PAY_EMPLOYEE_LOAN_SUCCESS);

        AUDITING_TRIGGER.put("BALANCE_TRANSFER",BT_LOAN_AUDITING);
        AUDITING_TRIGGER.put("CASH",CASH_LOAN_AUDITING);
        AUDITING_TRIGGER.put("BUSINESS_LOAN",CASH_LOAN_AUDITING);
        AUDITING_TRIGGER.put("HUGE_LOAN",HUGE_LOAN_AUDITING);
        AUDITING_TRIGGER.put("HB_IMPREST", CASH_LOAN_AUDITING);

        FAILED_TRIGGER.put("HUGE_LOAN", HUGE_LOAN_FAILED);
        FAILED_TRIGGER.put("ENJOY_PAY", ENJOY_PAY_LOAN_FAILED);
        FAILED_TRIGGER.put("ECOM_PAY", ENJOY_PAY_LOAN_FAILED);
        FAILED_TRIGGER.put("FLASH_PAY", FLASH_PAY_LOAN_FAILED);
        FAILED_TRIGGER.put("FLASH_PAY_EMPLOYEE", FLASH_PAY_EMPLOYEE_LOAN_FAILED);
        FAILED_TRIGGER.put("HUGE_LOAN_OFFLINE", HUGE_LOAN_OFFLINE_LOAN_FAILED);
        FAILED_TRIGGER.put("LARGE_LOAN", CASH_LOAN_FAILED);
        FAILED_TRIGGER.put("CASH", CASH_LOAN_FAILED);
        FAILED_TRIGGER.put("TRIAL_FUND", CASH_LOAN_FAILED);
        FAILED_TRIGGER.put("BUSINESS_LOAN", CASH_LOAN_FAILED);
        FAILED_TRIGGER.put("CREDIT_TRANSACTION", CT_LOAN_FAILED);
        FAILED_TRIGGER.put("HB_IMPREST", CASH_LOAN_FAILED);

    }


}
