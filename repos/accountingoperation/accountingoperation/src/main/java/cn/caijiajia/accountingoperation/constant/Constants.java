package cn.caijiajia.accountingoperation.constant;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Name: Constants<br>
 * Date: 2018/5/18<br>
 * Time: 上午10:28<br>
 *
 * @author yaocheng
 */
public final class Constants {
    public static final String EMPTY = "";
    public static final String REPAY_REVERSE_WORK_ORDER_SEQ_KEY = "repay_reverse_work_order";

    public static final String BANK_ORDER_LENDING_STATUS = "LENDING";

    public static final List<String> LOAN_ORDER_STATUSList = Lists.newArrayList("LEND_FAIL", "CANCELLED", "LOAN_DENIED");

    public static final String EFFECT_Y = "Y";

    public static final String ERRORMESSAGE = "系统异常";

    public static final String ZHIHE = "zhihe";
    public static final String SHUHE = "shuhe";
    public static final String SHUHE_UPPER_CASE = "SHUHE";
    public static final String SHUHE_ZHIHE = "shuhe,zhihe";
    public static final String BIZ_NAME = "BIZ_NAME";
    public static final String COLLECTION_ACCOUNT = "COLLECTION_ACCOUNT";
    public static final String MOCK_ENTERPRISE = "mockEnterprise";
    public static final String SHUHE_ENTERPRISE = "shuhe";
    public static final String OFFLINE = "OFFLINE";
    public static final String TYPE = "TYPE";
    public static final String ACCT_TYPE = "ACCT_TYPE";
    public static final String ACCOUNT_PUBLIC = "PUBLIC";
    public static final String EXCEPTION_REJECT = "异常工单作废处理";
    public static final String STATUS_APPROVED = "STATUS_APPROVED";
    public static final String STATUS_REJECTED = "STATUS_REJECTED";
    public static final String STATUS_EXPIRED = "STATUS_EXPIRED";
    public static final String STATUS_APPROVING = "STATUS_APPROVING";
    public static final String OFFLINE_REPAY_LOCK_PRE = "ACCOUNTINGOPERATION:OFFLINE_REPAY:WORK_ORDER:";
    public static final String REPAY_REVERSE_LOCK_PRE = "ACCOUNTINGOPERATION:REPAY_REVERSE:WORK_ORDER:";
    public static final String ACCOUNT_ADJUST_LOCK_PRE = "ACCOUNTINGOPERATION:ACCOUNT_ADJUST:WORK_ORDER:";
    public static final String ACCOUNT_ADJUST_CONFIG_LOCK_PRE = "ACCOUNTINGOPERATION:ACCOUNT_ADJUST_CONFIG:WORK_ORDER:";
    public static final String REMITTANCE_LOCK_PRE = "ACCOUNTINGOPERATION:REMITTANCE:WORK_ORDER:";
    public static final String ORDER_TAG_LOCK_PRE = "ACCOUNTINGOPERATION:ORDER_TAG:WORK_ORDER:";
    public static final String REFUND_LOCK_PRE = "ACCOUNTINGOPERATION:REFUND:WORK_ORDER:";
    public static final String RECREATE_LOCK_PRE = "ACCOUNTINGOPERATION:RECREATE:WORK_ORDER:";
    public static final String MANUAL_DEDUCTION_LOCK_PRE="ACCOUNTINGOPERATION:MANUALDEDUCTION:ORDERNO:";
    public static final String CHARGE_UP_LOCK_PRE="ACCOUNTINGOPERATION:CHARGEUP:WORK_ORDER:";
    public static final String CHARGE_UP_UPDATE_LOCK_PRE="ACCOUNTINGOPERATION:CHARGEUP:UPDATE:WORK_ORDER:";
    public static final String CHARGE_OFF_LOCK_PRE="ACCOUNTINGOPERATION:CHARGEOFF:WORK_ORDER:";
    public static final String POINT_ADJUST_LOCK_PRE = "ACCOUNTINGOPERATION:POINT_ADJUST:WORK_ORDER:";
    public static final String POINT_WORK_ORDER_NO_LOCK_KEY = "ACCOUNTINGOPERATION:POINTADJUST:";

    public static final String SYSTEMNAME = "accountingoperation";
    public static final String FORMATE1 = "yyyy-MM-dd";
    public static final String FORMATE2 = "yyyy-MM-dd HH:mm:ss";

    public static final Set<String> NOT_FINISHED_WORK_ORDER_STATUS = Sets.newHashSet(WorkOrderStatusEnum.APPROVING.name(),
            WorkOrderStatusEnum.PENDING.name());
    public static final Set<String> NOT_FINISHED_OFFLINE_WORK_ORDER_STATUS = Sets.newHashSet(WorkOrderStatusEnum.APPROVING.name(),
            WorkOrderStatusEnum.PENDING.name(), WorkOrderStatusEnum.SUCCESS.name());

    public static final Set<String> ORDER_VIEW_SHOW_LIST = Sets.newHashSet(StageOrderStatusEnum.LENDING.name(),
            StageOrderStatusEnum.PAY_OFF.name(), StageOrderStatusEnum.EXCEED.name(),
            StageOrderStatusEnum.WRITING_OFF.name(), StageOrderStatusEnum.WRITE_OFF.name(), StageOrderStatusEnum.SOLD.name());
    public static final Set<String> STAGE_PLAN_STATUS_SHOW = Sets.newHashSet(StagePlanStatusEnum.LENDING.name(), StagePlanStatusEnum.THIRD_PAYING.name());
    public static final Set<String> REDUND_PLAN_STATUS = Sets.newHashSet(StagePlanStatusEnum.LENDING.name(), StagePlanStatusEnum.PAY_OFF.name());
    public static final String TAG_APPLY_SUCCESS = "SUCCESS";

    public static final String TAG_APPLY_FAILURE = "FAILURE";

    public static final String TAG_NULL_INPUT =  "存在空输入项;";

    public static final String TAG_TYPE_ERROR = "标签不正确;";
    public static final String TAG_SOLDTO_ERROR = "受让方不能为空;";
    public static final String TAG_PROJECTNO_ERROR = "项目编号不能为空;";

    public static final String TAG_CONSIDERRATE_ERROR = ":只有是回购、受让时，才可以小于等于100;";

    public static final String TAG_CONSIDERRATE_EQUAL_100_ERROR = ":代偿时，只能等于100;";

    public static final String TAG_CONSIDERRATE_NOT_NUM_ERROR = ":对价比例不是数字;";
    public static final String TAG_CONSIDERRATE_RANGE = ":对价比例0-100;";

    public static final String TAG_AMOUNT_TWO_PLACE_ERROR = ":金额保留2位小数;";

    public static final String TAG_AMOUNT_ERROR = ":金额值异常;";

    public static final String TAG_TAG_DATE_ERROR = ":打标时间不正确;";

    public static final String TAG_ORDER_NOT_FOUND = "订单号不存在;";
    public static final String TAG_PLAN_NOT_FOUND = "分期号不存在;";
    public static final String TAG_ASSET_NOT_MATCH = "资金包ID不匹配;";
    public static final String TAG_PLAN_STATUS_PAYOFF = "分期状态已结清;";

    public static final String OUTTABLE_PROCESS_IS_PRESOLE = "过程标签为待出让";
    public static final String OUTTABLE_HANDLE_IS_SOLE = "处置标签为出让";

    public static final String  TAG_QUERY_BATCH_SIZE =  "queryBatchSize";

    public static final String  TAG_UPLOAD_SIZE = "uploadSize";
    public static final String  TAG_BATCH_TAG_SIZE = "batchTagSize";

    public static final String ASSET = "资金包ID";
    public static final String ORDER = "订单号";
    public static final String PLAN = "分期号";
    public static final String TAG = "标签";
    public static final String TAG_TIME = "打标时间";
    public static final String LITI_COM = "诉讼机构";
    public static final String TAG_CONSIDERATION = "对价比例";
    public static final String TAG_BUYBACK = "回购/受让金额";
    public static final String BLANK = "不能为空;";
    public static final String DUPLICATE_TAG = "重复的标签;";
    public static final String SOLD_PAY_OFF ="所有分期计划还款状态都为已还清，不能打SOLD标";
    public static final String ABS_PAY_OFF ="所有分期计划还款状态都为已还清，不能打ABS标";
    public static final String ABS_UNEXPECTED_PRE ="状态为待出让、诉讼中、已判决或者核销标状态为已核销时，不能打ABS标";
    public static final String ABS_REVERT ="处置标状态为ABS时，才可以打ABS_REVERT";
    public static final String ORIGIN_TAG_NULL ="原始标不存在";
    public static final String TAG_GROUP_ERROR ="标签未被分组";
    public static final String OBTAIN_COMPENSATE_TAG_EXIST ="当前计划已打代偿标，不可重复打标";
    public static final String OBTAIN_TAG_EXIST_CONFIRM ="当前计划已打获取标，请确认是否打标";
    public static final String OBTAIN_BUYBACK_TAG_EXIST ="当前计划已打回购标，不可重复打标";
    public static final String OBTAIN_TRANSFER_TAG_EXIST ="当前计划已打受让标，不可重复打标";
    public static final String LITIG_UN_PAY_OFF ="当前订单未结清";
    public static final String LITIG_PROCESS_VALIDATE ="当前订单非诉讼中";
    public static final String FPN_PROCESS_TAG_NOT_EXIST ="富强公证过程标不存在";

    //打标文件上传区分标示，bank-按资方统计金额，over-文件上传是否完成
    public static final String TAG_UP_BANK ="bank";
    public static final String TAG_UP_OVER ="over";
    public static final String BUY_BACK_TYPE ="buyback";

    public static final String TAG_UPLOAD_PROCESS = "done";
    public static final String TAG_EXTEND_NEMPTY = "{}";
    //新核心分期状态
    public static final String TERM_STATUS_U = "U";

    public static final String KEY_NTHREAD = "nThread";
    public static final String KEY_LIMIT = "limit";

    public static final String ABS_PRE = "abszhonghe/";

    public static final String ABS_DATA_LOAN = "abs_data_loan";
    public static final String ABS_EXCEED_STATUS_NOT_M0 = "分期计划逾期状态不为M0";
    public static final String BANK_NOT_FOCUS_LOAN = "资金包不是分众小贷";
    public static final String STAGE_PLAN_PERIOD = "分期期数";
    public static final String MORTGAGE_PAY_OFF ="所有分期计划还款状态都为已还清，不能打抵押标";
    public static final String MORTGAGE_UNEXPECTED_PRE ="状态为待出让、诉讼中、已判决或者核销标状态为已核销时，不能打抵押标";
    public static final String HANDLE_SOLD_ABS ="当处置标状态为出让或abs时，资产无法打上抵押标签";
    public static final String MORTGAGE_ONLY_CHANGE_RELEASE_MORTGAGE = "当前标签为抵押标签，抵押标签只能变更为解抵押标签";
    public static final String RELEASE_MORTGAGE ="只有当前处置标状态为抵押标时，才可以打解抵押标";
    public static final String STAGE_PLAN_NOT_FOUND = "该分期不存在;";
    public static final String PRE_SOLD_VALIDATE = "已结清、归属标不正确、未到期、不处于lending状态、无剩余未还本金;";
    public static final String PROCESS_TAG_VALIDATE = "过程标不正确;";
    public static final String PROCESS_HANDLE_TABLE_VALIDATE = "处置标不正确;";
    public static final String OUT_TABLE_VALIDATE = "第%s期：已结清、归属标不正确、未到期、无剩余未还本金;";
    public static final String BATCH_MERGE_PARAM_ERR = "批次合并job参数错误，格式：[新批次号,备注]";
    public static final String BATCH_RETRY_PARAM_ERR = "批次重试job参数为空";

    public static final String SUCCESS = "SUCCESS";
    public static final String FAIL = "FAIL";

    public static final String EMAIL_TRIGGER = "email_trigger";
    public static final String SMS_REPAY_TRIGGER_SUCCESS = "ao.trigger.success.repayMsgWithScene";
    public static final String SMS_REPAY_TRIGGER_FAIL = "ao.trigger.fail.repayMsgWithScene";

    public static final String SYSTEM = "system";
    public static final String SYSTEM_AO = "AO";
    public static final String SYS_AUTO = "SYS_AUTO";


    // 逾期查询
    public static final String DEDUCT_TAG_O = "O";
    // 结清查询
    public static final String DEDUCT_TAG_A = "A";

    public static final String LINE_FEED = "\n";

    /**
     * 线下还款自动入账off_aut_rep，短信场景码
     */
    public static final String OFF_AUT_REP = "off_aut_rep";

    public static final String COMMA = ",";

    // 扣款通道-甜橙金融
    public static final String TCJR = "TCJR";
    public static final String TCJR_NAME = "甜橙金融";

    public static final String Y = "Y";
    public static final String N = "N";

    public static final String OFFLINE_REPAY_RESERVE_LOCK = "ACCOUNTINGOPERATION:OFFLINE:MATCH:";
    public static final String OFFLINE_REPAY_REPAYAPPLY_LOCK = "ACCOUNTINGOPERATION:OFFLINE:REPAYAPPLY:";
    public static final String OFFLINE_REPAY_CHARGEOFF_LOCK = "ACCOUNTINGOPERATION:OFFLINE:CHARGEOFF:";
    public static final String OFFLINE_REPAY_ENJOY_REPAYAPPLY_LOCK = "ACCOUNTINGOPERATION:OFFLINE:ENJOYREPAYAPPLY:";
    // 提交RE还款，记录重试次数redis-key
    public static final String OFFLINE_REPAY_EXCEPTION = "ACCOUNTINGOPERATION:OFFLINE:EXCEPTION:%s";
    public static final Long OFFLINE_REPAY_EXCEPTION_TIME = 12L;

    // 查询RE还款结果记录redis-key
    public static final String OFFLINE_REPAY_QUERY = "ACCOUNTINGOPERATION:OFFLINE:QUERY:%S";
    public static final Long OFFLINE_REPAY_QUERY_EXCEPTION_TIME = 6L;

    // 老线下还款工单，记录请求参数redis-key
    public static final String OFFLINE_REPAY_REQ_KEY = "ACCOUNTINGOPERATION:OFFLINE:REQ:%S";
    public static final Long OFFLINE_REPAY_REQ_KEY_TTL = 24L;

    // 预约线下还款，记录分期信息快照redis-key
    public static final String OFFLINE_REPAY_LOANINFO_KEY = "ACCOUNTINGOPERATION:OFFLINE:LOANINFO:%s";
    public static final Long OFFLINE_REPAY_LOANINFO_KEY_TTL = 192L;

    // 人工扣款-批次号处理的key
    public static final String MANUAL_BATCH_KEY = "ACCOUNTINGOPERATION:MANUAL:BATCH:%s";

    // 客户纬度调账-redisdKey
    public static final String ADJUST_KEY = "ADJUST:%s";

    public static final String CHARGE_UP_UPDATE_KEY = "CHARGE_UP_UPDATE_KEY:%s";

    public static final String OFFLINE_APPLY_TRIAL_MODE = "trialMode";
    public static final String OFFLINE_APPLY_CHARGE_UP_RECORD = "chargeUpRecord";

    public static final String APP_CHANNEL = "APP";

    public static final String OPEN = "open";
    public static final String CLOSE = "close";

    // re返回的code码，表示锁单
    public static final String RE_CODE = "5012";

    /**
     * 还款状-U|未结清
     */
    public static final String U = "U";

    /**
     * 还款状-S|已结清
     */
    public static final String S = "S";

    public static final String EXPIRE_DAY_AUTO_ADJUST_DES = "D+%s日内未按约定还款自动调增";

    public static final String HNB = "HNB";
    public static final String HNB_NAME = "还呗";

    public static final String EXCEPTION_MSG = "放款机构正在处理您的上一笔还款";

    /**
     * 产品组：账单制
     */
    public static final String PRODUCT_GROUP_CD = "DCP_GROUP";

    public static final int EXCEPTION_CODE = 1502;
    public static final String PAY_FLAG = "Y";

    public static final String AO_ADJUST_POINT = "积分调整";

    public static final String DOWNLOAD_TEMPLATE_TYPE = "point";
    public static final String ADJUST_TRAIL_EXCEPTION = "提交的分期发生了变化，请重新试算";

    /**
     * 客户维度调账，默认的推荐比例：100%
     */
    public static final BigDecimal ADJUST_AMOUNT_RATE = new BigDecimal(10000);

    public static final String INIT = "INIT";
    public static final String ABORT = "ABORT";

    public static final String USR_RPY_MAN_OFL_DDT = "usr_rpy_man_ddt_and_ofl_ddt";

    /**
     * 事件名称：用户_完成_线下还款_预约
     */
    public static final String USR_COMP_OFL_DDT_RESV = "usr_comp_ofl_ddt_resv";

    public static final String EXCEED_STATUS_M0 = "M0";
    public static final String OHTER_REPAY = "他人代还";
    /**
     * 预约时客户状态:逾期/非逾期
     */
    public static final String RESERVE_CUST_STATUS = "custSatus";
    public static final String SCENE_OTHER_PAY = "代还入账场景";

    /**
     * 组织架构废弃状态
     */
    public static final String ORG_DISABLE_STATUS = "DELETED";

    /**
     * 流水管控状态
     * SSGZ:诉讼管制
     * YCGZ:异常管制
     */
    public static final String CONTROL_TYPE_SSGZ = "SSGZ";
    public static final String CONTROL_TYPE_YCGZ = "YCGZ";
    //长期-默认10年 3600天
    public static final int CONTROL_LONG_DATE = 3600;

    public static final String IS_EXTEND = "isExtend";

    /**
     * 预约线下还款迁移
     * inner内部调用
     * Outter外部调用
     */
    public static final String INNER_INVOKE = "INNER";
    public static final String OUTTER_INVOKE = "OUTTER";

    public static final String SYNC_INVOKE = "SYNC";

    public static final String ADJUST_AMOUNT_ERROR = "调账金额大于订单最大可调金额";
    /**
     * 人工扣款卡轮询
     */
    public static final String MANUAL_DEDUCT_TASK = "MANUAL_DEDUCT_TASK";

    public static final String MANUAL_DEDUCT_TASK_BATCH_REQUEST_EXPIRE_TIME = " 批量扣款跨日自动失效";

    public static final String TAG_REQUEST_SUBMIT_FAIL = " 打标提交失败";
    public static final String MANUAL_DEDUCT_TASK_SUBMIT_FAIL = " 人工扣款提交失败";
    public static final String MANUAL_DEDUCT_TASK_SUBMIT_FAIL_DEDUCT_AMOUNT_NOT_ENOUGH = " 本次提交金额不支持全部订单或账单结清，请重新发起";
    public static final String MANUAL_DEDUCT_TASK_SUBMIT_FAIL_AMOUNT_NOT_ENOUGH = "无可扣款金额";
    public static final String MANUAL_DEDUCT_TASK_SUBMIT_FAIL_NO_DEDUCT_DETAIL = "没有可扣款明细";

    public static final String DEDUCT_TAG_SPLIT_FACT = "DEDUCT_TAG_SPLIT_FACT";

    /**
     * 人工扣款最小金额默认值（单位：分，即 10 元）
     * 当账务车间未配置部门最小扣款金额时使用此默认值
     */
    public static final Integer MANUAL_DEDUCT_MIN_AMOUNT = 1000;

    /**
     * 退款场景：开票查询退款
     */
    public static final String INVOICE_QUERY_REFUND_SCENE = "INVOICE_QUERY";

    /**
     * 订单类型：联合贷
     */
    public static final String ORDER_TYPE_JOINT = "JOINT";

    /**
     * 订单类型：非联合贷
     */
    public static final String ORDER_TYPE_NON_JOINT = "NON_JOINT";
}
