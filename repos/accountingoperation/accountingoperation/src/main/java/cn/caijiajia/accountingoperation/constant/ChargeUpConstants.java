package cn.caijiajia.accountingoperation.constant;

/**
 * Date:2018/11/23
 * Time:上午11:13
 *
 * @author:lilongsheng
 */

public class ChargeUpConstants {
    public static final String BANK_SERIAL_DUPLLICATION = "银行流水号重复";
    public static final String FORMAT_DATE_TIME = "yyyyMMdd HHmmss";
    public static final String FORMAT2_DATE_TIME = "yyyyMMdd HH:mm:ss";
    public static final String FORMAT_DATE = "yyyyMMdd";
    public static final String FORMAT_TIME = "HHmmss";
    public static final String SUCCESS_NAME = "success";
    public static final String TRANS_TIME_FORMAT_ERROR = "时间格式不对";
    public static final String FAIL_NAME = "fail";
    public static final Integer CHARGE_UP_SIZE_NOT_SAME_CODE = 20001;
    public static final String CHARGE_UP_SIZE_NOT_SAME_MESSAGGE = "挂账记录表和溢缴款表插数量入不一致";

    public static final Integer CHARGE_UP_NOT_DATA_UPLOAD_CODE = 20002;
    public static final String CHARGE_UP_NOT_DATA_UPLOAD_MESSAGE = "无数据需要上传";

    public static final Integer OFFLINE_PAY_NOT_WORK_NO_CODE = 20003;
    public static final String OFFLINE_PAY_NOT_WORK_NO_MESSAGE = "线下缴款工单号不能为空";

    public static final Integer NOT_CHARGE_UP_LOG_BY_BANK_SERIAL_CODE = 20004;
    public static final String NOT_CHARGE_UP_LOG_BY_BANK_SERIAL_MESSAGE = "该银行流水无挂账记录";

    public static final Integer OVER_FLOW_PAYMAENT_NOT_SAME_AND_CODE = 20005;
    public static final String OVER_FLOW_PAYMAENT_NOT_SAME_AND_MESSAGE = "溢缴款金额与表数据不同步";

    public static final Integer CHARGE_OFF_NOT_GREATER_OVER_FLOW_AMOUNT_CODE = 20006;
    public static final String CHARGE_OFF_NOT_GREATER_OVER_FLOW_AMOUNT_MESSAGE = "销账金额不能大于已缴款金额";

    public static final Integer EXCEL_SIZE_GRATER_NEEDED_CODE = 20007;
    public static final String EXCEL_SIZE_GRATER_NEEDED_MESSAGE = "Excel文件行数大于要求数量";

    public static final Integer CHARGE_OFF_DOING_CODE = 20008;
    public static final String CHARGE_OFF_DOING_MESSAGE = "该记录已被销账处理过";

    public static final Integer NOT_OVER_FLOW_AMOUNT_CODE = 20009;
    public static final String NOT_OVER_FLOW_AMOUNT_MESSAGE = "销账金额不能大于溢缴款金额或溢缴款金额等于0";

    public static final Integer REFUND_NOT_EQUAL_OVERFLOW_AMOUNT_CODE = 20010;
    public static final String REFUND_NOT_EQUAL_OVERFLOW_AMOUNT_MESSAGE = "销账中退款操作中，退款金额必须等于溢缴款金额";

    public static final Integer NOT_FUND_AMOUNT_BY_WORK_NO_CODE = 20011;
    public static final String NOT_FUND_AMOUNT_BY_WORK_NO_MESSAGE = "不存在该工单号记录";

    public static final Integer UPLOAD_ERROR_CODE = 20012;
    public static final String UPLOAD_ERROR_MESSAGE = "上传操作异常，请核对表数据：批次号和银行流水号";

    public static final Integer BANK_SERIAL_DONE_CODE = 20013;
    public static final String BANK_SERIAL_DONE_MESSAGE = "该银行流水已经被处理";

    public static final Integer CHOOSE_NONE_CODE = 20014;
    public static final String CHOOSE_NONE_MESSAGE = "请选择需要删除的记录";

    public static final Integer DATE_NOT_ALL_EMPTY_CODE = 20015;
    public static final String DATE_NOT_ALL_EMPTY_MESSAGE = "日期不能全为空";

    public static final Integer END_DATE_NOT_ALL_EMPTY_CODE = 20016;
    public static final String END_DATE_NOT_ALL_EMPTY_MESSAGE = "结束日期不能为空";

    public static final Integer DATE_TRANS_TIME_ERROR_CODE = 20017;
    public static final String DATE_TRANS_TIME_ERROR_MESSAGE = "请检查时间格式";

    public static final Integer OVER_FLOW_AMOUNT_NOT_NULL_CODE = 20018;
    public static final String OVER_FLOW_AMOUNT_NOT_NULL_MESSAGE = "溢缴款金额已被销账完毕";

    public static final Integer FIRST_GET_WORD_AMOUNT_CODE = 20019;
    public static final String FIRST_GET_WORD_AMOUNT_MESSAGE = "首次获取工单金额失败";

    public static final Integer UPLOAD_EXCEL_BIZSERIAL_ERROR_CODE= 20020;
    public static final String UPLOAD_EXCEL_BIZSERIAL_ERROR_MESSAGE = "上传文件失败，该批次已被上传";

    public static final Integer EXCEL_REPEAT_BANK_SERIAL_CODE= 20021;
    public static final String EXCEL_REPEAT_BANK_SERIAL_MESSAGE = "EXCEL含有重复流水号";

    public static final Integer EXCEL_PARSE_ERROR_CODE= 30001;
    public static final String EXCEL_PARSE_ERROR_CODE_MESSAGE = "EXCEL解析异常";

    public static final Integer CONTROL_TYPE_CONFIGED_CODE = 40001;
    public static final String CONTROL_TYPE_CONFIGED_MESSAGE = "流水:%s已管制,无法再次管制";
    public static final Integer CONTROL_TYPE_LOCKED_CODE = 40002;
    public static final String CONTROL_TYPE_LOCKED_MESSAGE = "流水:%s已锁定,无法管制";
    public static final String ACCOUNTINGOPERATION_CHARGE_UP_INFO_UPDATE = "updateProcessKey";
    public static final String UPDATE_DUE_DATE = "updateDueDate";

}
