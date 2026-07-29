package cn.caijiajia.accountingoperation.constant;

import lombok.experimental.UtilityClass;

/**
 * Name: ErrorResponseConstants<br>
 * Date: 2018/5/9<br>
 * Time: 上午11:01<br>
 *
 * @author yaocheng
 */
@UtilityClass
public class ErrorResponseConstants {
    public static final int ORDER_NO_PLAN_NO_BOTH_BLANK_CODE = 9905;
    public static final String ORDER_NO_PLAN_NO_BOTH_BLANK_MSG = "线下还款工单号、流水号、订单号和分期计划号不能都为空";
    public static final int SUBMIT_IS_EMPTY_CODE = 9906;
    public static final String SUBMIT_IS_EMPTY_MSG = "提交的数据为空";
    public static final String SYSTEM_ORDER_CANNOT_REJECT_MESSAGE = "系统发单时不可踢退";
    public static final int SYSTEM_ORDER_CANNOT_REJECT_CODE = 9907;
    public static final int ORDER_NOT_EXIST_CODE = 9908;
    public static final String ORDER_NOT_EXIST_MESSAGE = "工单不存在";
    public static final String UPDATE_STATUS_ILLEGAL_MESSAGE = "当前工单状态和更新状态不匹配";
    public static final int UPDATE_STATUS_ILLEGAL_CODE = 9909;

    public static final int CAN_NOT_FIND_ACCOUNT_TRADE_CODE = 9910;
    public static final String CAN_NOT_FIND_ACCOUNT_TRADE_MESSAGE = "查询不到当前分期的 account trade";
    public static final int SUBMIT_DUPLICATE_9002 = 9911;
    public static final int CALL_FLOW_PLUS_500_CODE = 9912;
    public static final int USER_STATUS_ILLEGAL_CODE = 9913;

    public static final int UNDO_WRITE_OFF_ERROR_CODE = 9920;
    public static final String UNDO_WRITE_OFF_ERROR_MSG = "该批次号未核销成功，不能撤销核销";

    public static final int WRITE_OFF_TO_SOLE_ERROR_CODE = 9921;
    public static final String WRITE_OFF_TO_SOLE_ERROR_MSG = "该批次号未核销成功，不能出让";

    public static final int DATA_DIVIDE_ERROR_CODE = 9922;
    public static final String DATA_DIVIDE_ERROR_MSG = "数据切分出错";

    public static final int BATCH_NO_WRITE_OFF_SUCCESS_CODE = 9923;
    public static final String BATCH_NO_WRITE_OFF_SUCCESS_MSG = "该批次号已核销成功";

    public static final int BATCH_NO_SOLD_SUCCESS_CODE = 9924;
    public static final String BATCH_NO_SOLD_SUCCESS_MSG = "该批次号已出让成功";

    public static final int DATE_FORMAT_ERROR_CODE = 9925;
    public static final String DATE_FORMAT_ERROR_MSG = "时间格式转换出错";

    public static final int FILE_PARSE_ERROR_CODE = 9926;
    public static final String FILE_PARSE_ERROR_MSG = "文件解析失败";

    public static final int BATCH_NO_UNDO_WRITE_OFF_SUCCESS_CODE = 9927;
    public static final String BATCH_NO_UNDO_WRITE_OFF_SUCCESS_MSG = "该批次号已撤销核销成功";

    public static final int STAGE_ORDER_NOT_EXIST_CODE = 8965;
    public static final String STAGE_ORDER_NOT_EXIST_MSG = "订单不存在";

    public static final int NOLENDING_ORDER_REJECT_CODE = 7002;
    public static final String NOLENDING_ORDER_REJECT_MESSAGE = "订单中存在非LENDING状态订单";

    public static final int UID_DIF_WITH_OFFLINE_ACCOUNT_CODE = 100016;
    public static final String UID_DIF_WITH_OFFLINE_ACCOUNT_MSG = "用户信息与线下收款账号不匹配，请重新输入";

    public static final int ORDER_IS_NULL_CODE = 11100;
    public static final String ORDER_IS_NULL_MSG = "订单号为空";

    public static final int INPUT_INFO_ERROR_CODE = 8909;
    public static final String INPUT_INFO_ERROR_MESSAGE = "您输入的信息有误，请重新输入";

    public static final int NEW_HF_ORDER_REJECT_CODE = 7001;
    public static final String NEW_HF_ORDER_REJECT_MESSAGE = "新恒丰订单暂时不能进行缴款补入账";

    public static final int STAGE_ORDER_WRITE_OFF_CODE = 100010;
    public static final String STAGE_ORDER_WRITE_OFF_MSG = "该订单为核销订单，不予操作";

    public static final int FOTIC_ORDER_PARTIAL_REPAY_REJECT_CODE = 7007;
    public static final String FOTIC_ORDER_PARTIAL_REPAY_REJECT_MESSAGE = "所选分期资金方暂不支持部分还款";

    public static final int PLAN_LEFT_AMOUNT_ERROR_CODE = 9900;
    public static final String PLAN_LEFT_AMOUNT_ERROR_MSG = "数据失效,请重新获取分期计划再提交";

    public static final int WORK_ORDER_OVER_DUE_CODE = 9406;
    public static final String WORK_ORDER_OVER_DUE_MSG = "工单超时，请踢退";

    public static final int STAGE_PLAN_WRITE_OFF_CODE = 100011;
    public static final String STAGE_PLAN_WRITE_OFF_MSG = "该分期计划为出让或核销分期计划，不予操作";

    public static final int ERROR_STAGE_PLAN_UID_CODE = 9914;
    public static final String ERROR_STAGE_PLAN_UID_MSG = "还款分期订单来自不同用户uid";

    public static final int STAGE_PLAN_NOT_EXIST_CODE = 8962;
    public static final String STAGE_PLAN_NOT_EXIST_MSG = "分期计划不存在";


    public static final int FOTIC_OFFLINE_REPAY_EXCEPTION_CODE = 100003;
    public static final String FOTIC_OFFLINE_REPAY_EXCEPTION_MSG = "信托线下还款异常";

    public static final int OFFLINE_REPAY_EXCEPTION_CODE = 100006;
    public static final String OFFLINE_REPAY_EXCEPTION_MSG = "通知资方repay时，持续出现异常情况";

    public static final int EMPLOYEE_NOT_EXIST_CODE = 9505;
    public static final String EMPLOYEE_NOT_EXIST_MSG = "用户迁移进行中，暂无权限";

    public static final String RECEIVE_NULL_MSG = "接收消息内容错误:";
    public static final String RECEIVE_INFO_ERROR = "接收消息内容不包含所需要的参数";

    public static final int NEED_ALL_REPAY_BEFORE_COMPENSATE_CODE = 9922;
    public static final String NEED_ALL_REPAY_BEFORE_COMPENSATE_MSG = "代偿前不允许部分还款";

    public static final int FILE_NOT_EXIST_CODE = 9168;
    public static final String FILE_NOT_EXIST_MSG = "文件不存在";

    public static final int NOT_ADJUST_FEE_CODE = 7006;

    public static final int ORDERNO_NOT_EXIST_CODE = 9161;
    public static final String ORDERNO_NOT_EXIST_MSG = "客户不存在";

    public static final int BASE_INFO_NOT_EXIST_CODE = 9162;
    public static final String BASE_INFO_NOT_EXIST_MSG = "请必须输入一个基本信息";

    public static final int Tag_INFO_NOT_EXIST_CODE = 9200;
    public static final String Tag_INFO_NOT_EXIST_MSG = "该批次不存在符合条件的记录";

    public static final int TAG_INFO_EXIST_ERROR_CODE = 9201;
    public static final String TAG_INFO_EXIST_ERROR_MSG = "批次存在失败记录";

    public static final String TAG_INFO_SUCCESS_CODE = "000000";
    public static final String TAG_INFO_SUCCESS_MSG = "成功";

    public static final int TAG_BATCH_EXIST_CODE = 9202;
    public static final String TAG_BATCH_EXIST_MSG = "批次已存在";

    public static final int TAG_BATCH_UNDONE_CODE = 9203;
    public static final String TAG_BATCH_UNDONE_MSG = "批次未完成上传";

    public static final int CALL_LOAN_GET_UID_FAILED_CODE = 9300;
    public static final String CALL_LOAN_GET_UID_FAILED_MSG = "根据orderNos获取uid失败";

    public static final int CALL_LOAN_CORE_GRAY_FAILED_CODE = 9301;
    public static final String CALL_LOAN_CORE_GRAY_FAILED_MSG = "调用防腐层判断灰度失败";

    public static final int USER_QUERY_ERROR_CODE = 9302;
    public static final String USER_QUERY_ERROR_MSG = "用户信息查询失败";

    public static final int ORDER_NO_BIZ_SERIAL_NO_BOTH_BLANK_CODE = 4221;
    public static final String ORDER_NO_BIZ_SERIAL_NO_BOTH_BLANK_MSG = "流水号、订单号不能都为空";
    public static final String UNPAID_STATE_NOT_EXIST = "未找到待还分期";
    public static final String NEGOTIATING_STATE_EXISTED = "存在处于协商还款锁单中的订单";
    public static final String STAGE_PLAN_CHANGED = "分期发生了变化，请重新试算";

    public static final String OFFLINE_REPAYING_ORDER = "当前账单处于预约中，请确认后重新进行预约";
    public static final String OFFLINE_REPAYING_STMT = "订单%s处于预约中，请确认后重新进行预约";

    public static final String NOT_SUPPORTED_OVERDUE_PACK_CODE = "当前不支持逾期非逾期打包还款";
    public static final String UN_OVERDUE_REPAY_ERROR_CODE = "不支持非逾期多账期还款";

    public static final String REQUEST_SERIAL_IS_NULL_MSG = "批次号不能为空";
}
