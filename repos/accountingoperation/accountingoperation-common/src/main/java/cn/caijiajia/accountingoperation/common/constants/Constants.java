package cn.caijiajia.accountingoperation.common.constants;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Constants {
    public static final String EMPTY = "";
    public static final String COLLECTION_ACCOUNT = "COLLECTION_ACCOUNT";
    public static final String SYSTEM = "SYSTEM";
    public static final String SYSTEM_DOWN = "system";

    public static final String APP = "accountingoperation";
    /**
     * 退款bizCode
     */
    public static final String BIZ_CODE_REFUND = "REFUND";
    /**
     * 补偿退款bizCode
     */
    public static final String BIZ_CODE_COMPENSATION_REFUND = "COMPENSATION_REFUND";
    /**
     * 银企退款-对公
     */
    public static final String BIZ_CODE_EULER_C = "EULER_C";
    /**
     * 银企退款-对私
     */
    public static final String BIZ_CODE_EULER_P = "EULER_P";
    /**
     * 三方代付-备用通道
     */
    public static final String REFUND_YC = "REFUND_YC";
    /**
     * 区分老人工扣款新老逻辑
     */
    public static final String OPERATOR_OLD_DEDUCT = "old_deduct";
    public static final String REQUEST_SOURCE = "ACCOUNTING_OPERATION";
    public static final String BIZ_TYPE_JXD = "jxd";
    public static final String ORDER_STATUS_LENDING = "LENDING";
    public static final String TRIAL_TYPE_REPAY = "REPAY";
    public static final String TRIAL_TYPE_REST = "REST";
    public static final String ALL = "ALL";
    public static final String EXCEED = "EXCEED";
    public static final String M0 = "M0";

    public static final String PAY_TYPE_DEBIT_CARD = "DEBIT_CARD";
    public static final String DATE_FORMAT_SHORT = "yyyy-MM-dd";
    public static final String DATETIME_FORMAT_SHORT = "yyyy-MM-dd HH:mm:ss";
    public static final String TRADE_BIZ_TYPE_REPAY = "REPAY";
    public static final String TRADE_BIZ_CODE_REPAY_MANUAL_DEDUCT = "REPAY_MANUAL_DEDUCT";
    public static final String RESOLVER_STAGE_PLAN = "STAGE_PLAN";
    public static final String RESOLVER_BILL = "BILL";
    public static final String TIME_FORMAT = "HH:mm:ss";
    public static final String TIME_HOUR_MINUTES_FORMAT = "HH:mm";
    public static final String TAG = "tag";
    public static final String MANUAL_DEDUCT_TYPE = "MANUAL_DEDUCT";
    public static final String MANUAL_PARTIAL_DEDUCT = "MANUAL_PARTIAL_DEDUCT";
    public static final String MANUAL_DEDUCT_ALL = "MANUAL_DEDUCT_ALL";

    public static final String CHARGE_LANSHAN = "charge_LanShan";

    public static final String BANK_NAME = "bankName";
    public static final String NAME = "name";
    public static final String IDENTIFICATION_NO = "identificationNo";
    public static final String MOBILE = "mobile";
    public static final String EXCEED_STATUS = "exceedStatus";
    public static final String FEE_DIRECTION = "feeDirection";
    public static final String INTEREST_DIRECTION = "interestDirection";
    public static final String LATE_FEE_DIRECTION = "lateFeeDirection";
    public static final String WARRANTY_FEE_DIRECTION = "warrantyFeeDirection";
    public static final String PRINCIPAL_DIRECTION = "principalDirection";
    public static final String ERROR_UPDATE = "errorUpdate";
    public static final String GRAY_ROUTE_OLD_ALL = "oldAll";
    public static final String GRAY_ROUTE_NEW_ALL = "newAll";
    public static final String BY_STAGE_PLAN = "BY_STAGE_PLAN";
    public static final String ANNEX_PATH = "annexPath";
    public static final String ASSET_ID = "assetId";
    public static final String CUSTOMER_NO = "customerNo";
    public static final String OBTAINED_LABEL = "obtainedLabel";
    public static final String UID = "uid";
    // 附件来源
    public static final String ANNEX_SOURCE = "annexSource";
    //他人代还需求
    public static final String DEFAULT_DIMENSION_VAL = "DEL";
    public static final String BACK_CHANNEL_NULL = "无";
    public static final String BACK_CHANNEL_TRIPARTITE = "三方代付";


    /**
     * 轻资产资金配置属性值 fundconfig
     */
    public static final String LIGHT_ASSET = "lightAsset";
    public static final String HEAVY_ASSET = "heavyAsset";

    public static final String OPEN = "open";
    public static final String CLOSE = "close";

    /**
     * 试算服务费
     */
    public static final String TRAIL_LOAN_FEE = "TRAIL_LOAN_FEE";
    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Service {

        public static final String REPAY_APPLY_SUBMIT_REQUEST_TRADEORDER = "TRADEORDER 系统还款申请提交请求";
        public static final String REPAYMENT_TRIAL_REQUEST_AO = "AO 系统还款试算请求";
        public static final String REPAYMENT_TRIAL_RESPONSE_AO = "AO 系统还款试算请求响应";
        public static final String REPAYMENT_TRIAL_RESPONSE_ORDER_INFO_AO = "AO 系统还款试算请求响应中 OrderInfoBo 包装类";
        public static final String MANUAL_DEDUCT_REQUEST_AO = "AO 系统人工扣款请求";
        public static final String REPAYMENT_TRIAL_REQUEST_LOAN = "LOAN 系统人工扣款请求";
        public static final String DEDUCTION_QUERY_REQUEST = "AO 系统扣款查询请求";
        public static final String DEDUCTION_QUERY_RESPONSE = "AO 系统扣款查询响应";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Status {

        public static final String INIT = "INIT";
        public static final String PRE_LOCK = "PRE_LOCK";
        public static final String PROCESSING = "PROCESSING";
        public static final String INIT_ABORT = "INIT_ABORT";
        public static final String SUCCESS = "SUCCESS";
        public static final String PART_SUCCESS = "PART_SUCCESS";
        public static final String FAILURE = "FAILURE";
        public static final String FAILURE_ABORT = "FAILURE_ABORT";

        public static final Integer SERVICEINIT = 1;
        public static final Integer SERVICEDEDUCTION = 2;
        public static final Integer SERVICESUCCESS = 3;
        public static final Integer SERVICEFAIL = 4;
        public static final Integer DAYSFAIL = 5;
        public static final Integer UNDERLINE = 6;
        public static final Integer PENDING = 7;


        private static final Map<String, StatusDetail> STATUS_DETAIL_MAP = Maps.newHashMap();

        /**
         * 所有失败状态
         */
        public static final List<String> ALL_FAIL_STATUS = Lists.newArrayList();

        /**
         * 所有成功状态
         */
        public static final List<String> ALL_SUCCESS_STATUS = Lists.newArrayList();
        private static final Map<Integer, LoanFeeStatusDetail> LOAN_FEE_STATUS_DETAIL_MAP = Maps.newHashMap();

        static {
            LOAN_FEE_STATUS_DETAIL_MAP.put(SERVICEINIT, new LoanFeeStatusDetail(SERVICEINIT, "服务费初始化", INIT,1, false,true));
            LOAN_FEE_STATUS_DETAIL_MAP.put(SERVICEDEDUCTION, new LoanFeeStatusDetail(SERVICEDEDUCTION, "服务费扣款中",PROCESSING, 2, false,false));
            LOAN_FEE_STATUS_DETAIL_MAP.put(SERVICESUCCESS, new LoanFeeStatusDetail(SERVICESUCCESS, "服务费扣款成功", SUCCESS,3, true,false));
            LOAN_FEE_STATUS_DETAIL_MAP.put(SERVICEFAIL, new LoanFeeStatusDetail(SERVICEFAIL, "服务费扣款失败", FAILURE,3, true, true));
            LOAN_FEE_STATUS_DETAIL_MAP.put(DAYSFAIL, new LoanFeeStatusDetail(DAYSFAIL, "当天扣款失败", FAILURE,3, true,true));
            LOAN_FEE_STATUS_DETAIL_MAP.put(UNDERLINE, new LoanFeeStatusDetail(UNDERLINE, "线下还款成功", SUCCESS,3, true,false));
            LOAN_FEE_STATUS_DETAIL_MAP.put(PENDING, new LoanFeeStatusDetail(PENDING, "扣款处理中",PROCESSING, 2, false,false));
        }

        static {
            STATUS_DETAIL_MAP.put(INIT, new StatusDetail(INIT, "初始化", 1, false));
            STATUS_DETAIL_MAP.put(PRE_LOCK, new StatusDetail(PRE_LOCK, "扣款中", 2, false));
            STATUS_DETAIL_MAP.put(PROCESSING, new StatusDetail(PROCESSING, "扣款中", 3, false));
            STATUS_DETAIL_MAP.put(INIT_ABORT, new StatusDetail(INIT_ABORT, "失败", 4, true));
            STATUS_DETAIL_MAP.put(SUCCESS, new StatusDetail(SUCCESS, "成功", 4, true));
            STATUS_DETAIL_MAP.put(PART_SUCCESS, new StatusDetail(PART_SUCCESS, "部分成功", 4, true));
            STATUS_DETAIL_MAP.put(FAILURE, new StatusDetail(FAILURE, "失败", 4, true));
            STATUS_DETAIL_MAP.put(FAILURE_ABORT, new StatusDetail(FAILURE_ABORT, "失败", 4, true));
        }

        static {
            ALL_FAIL_STATUS.add(Status.INIT_ABORT);
            ALL_FAIL_STATUS.add(Status.FAILURE);
            ALL_FAIL_STATUS.add(Status.FAILURE_ABORT);
        }

        static {
            ALL_SUCCESS_STATUS.add(Status.SUCCESS);
            ALL_SUCCESS_STATUS.add(Status.PART_SUCCESS);
        }

        public static Map<String, StatusDetail> getStatusDetailMap() {
            return STATUS_DETAIL_MAP;
        }

        public static Map<Integer, LoanFeeStatusDetail> getLoanFeeStatusDetailMap() {
            return LOAN_FEE_STATUS_DETAIL_MAP;
        }

        @Data
        @AllArgsConstructor
        public static class StatusDetail {

            private String status;
            private String desc;
            private int index;
            private boolean finalStatus;
        }

        @Data
        @AllArgsConstructor
        public static class LoanFeeStatusDetail {
            private Integer status;
            private String desc;
            private String saveStatus;
            private int index;
            private boolean finalStatus;
            private boolean pageShow;
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public class Mark {

        public static final String COMMA = ",";
        public static final String DOLLAR = "$";
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public class Error {

        @NoArgsConstructor(access = AccessLevel.PRIVATE)
        public class Client {

            public static final String REPAYMENT_TRIAL_INVALID_USER_INFO = "请传入正确的用户信息";
            public static final String MANUAL_DEDUCTION_REPEATED_COMMIT_PLAN = "分期计划已被锁定，不可重复提交";
            public static final String MANUAL_DEDUCTION_REPEATED_COMMIT_BILL = "当前账单已被锁定，不可重复提交";
            public static final String INVALID_BUSINESS_TYPE = "无效的业务类型";
            public static final String MANUAL_DEDUCTION_INVALID_USER_INFO = "无法获取到客户信息";
            public static final String MANUAL_DEDUCTION_INVALID_BILL_DATE = "请传入正确的账单日期";
            public static final String INVALID_CARD_INFO = "无效的扣款卡信息";
            public static final String MANUAL_DEDUCTION_MULTI_COMMIT_PLAN = "请等待已提交的分期扣款处理完成";
            public static final String REPAYMENT_TRIAL_INVALID_ORDER = "提交扣款的订单数据异常";
            public static final String MANUAL_DEDUCTION_ANY_REPAY_EXCEED = "随借随还订单需要先还清逾期才能提前结清，逾期分期号：%s";
            public static final String INVALID_USER_INFO = "无效的用户信息, uid: %s";
            public static final String CHECK_CARD_INFO = "检查卡信息错误";

            public static final String PLAN_INFO_NOT_EXIST = "分期信息不存在";
            public static final String REPAY_TIME_ERROR = "当前时间(提前结清时间)不在可还款时间范围内";
            public static final String CURRENT_STAGE_NOT_ARRIVEDREPAY_TIME = "当前分期还未到批扣日请耐心等待";
            public static final String EXIST_PAYOFF_STAGE = "存在已还清分期不能提前结清";

            public static final String HAI_ER_TRAIL_NO_RESULT = "海尔试算没有结果";

            public static final String HAI_ER_TRAIL_NO_SUPPORT = "当前试算不支持3月26号之前的海尔订单";
            public static final String REPAYMENT_TRIAL_NO_PERMISSION = "你没有权限查看该用户信息";
            public static final String REPAYMENT_TRIAL_ALREADY_PROCESSING = "正在处理中，请不要重复提交";

        }
    }
}