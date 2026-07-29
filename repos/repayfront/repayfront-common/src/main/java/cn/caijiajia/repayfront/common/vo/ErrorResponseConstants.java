package cn.caijiajia.repayfront.common.vo;

import lombok.Getter;

/**
 * Created by zengxiaojie on 2019/07/03.
 */
@Getter
public enum ErrorResponseConstants {

    /**
     * errorResponseConstants
     */
    DARK_PERIOD(150001, "您好，放款机构正在进行系统维护，在此期间不能提交还款，详情可咨询客服"),
    SOLD(150002, "核销订单不支持还款，如有疑问请联系客服"),
    FIRST_LIMIT(150003, "首期还款日限制"),
    REPAY_THIRD_PAYING(150004, "您的还款交易正在处理中，稍后可以通过“还款记录”查询结果～"),
    DOCKING_DOWNGRADING(150005, "服务暂时不可用，请稍后再试"),

    SINGLE_EARLY_CLEAR(150010, "放款合作方不支持提前结清,请到期后还款"),
    SINGLE_EXCEED_CLEAR(150011, "放款合作方不支持逾期结清，建议您咨询客服后重试"),
    SINGLE_EXPIRE_CLEAR(150012, "放款合作方不支持到期结清，建议您咨询客服后重试"),

    MULTI_NO_EXCEED_CLEAR(150015, "放款合作方不支持提前结清"),
    MULTI_INCLUDE_EXCEED_CLEAR(150016, "根据放款合作方要求，请先还清逾期款项"),
    MULTI_ALL_EXCEED_CLEAR(150017, "放款合作方不支持多期逾期结清，建议您咨询客服后重试"),


    // 随借随还置灰话术
    REPAY_ANY_REPAY(150009, "本笔账单不支持部分提前还款，您可选择提前还本期或提前还全额"),

    MULTI_ALL_EXCEED_REPAY(150020, "放款合作方不支持多期逾期还款，请按顺序逐笔操作"),
    MULTI_INCLUDE_EXCEED_REPAY(150021, "根据放款合作方要求，请先还清逾期款项"),
    MULTI_NO_EXCEED_REPAY(150022, "放款合作方不支持多期合并还款，您可尝试按顺序逐笔操作"),

    SINGLE_EARLY_REPAY(150023, "您的分期计划未到期，暂不能还款，到期时系统会自动扣款，请耐心等待"),
    SINGLE_EXCEED_REPAY(150024, "您的分期计划已逾期，暂不能还款，建议您咨询客服后重试"),
    SINGLE_EXPIRE_REPAY(150025, "放款合作方不支持到期还款，建议您咨询客服后重试"),

    REPAY_MORE_DEFAULT_CARD(150030, "您选择的借款订单绑定了不同的自动还款卡，无法合并还款，请逐笔还款"),
    MULTIPLE_LOAN_BANK(150031, "因放款方不同，无法同时还款"),

    REPAYMENT_TIME_ERROR(150032, "系统暂不支持还款"),
    REPAYMENT_NUN_ORDER(150033, "请按顺序还款，如有分期计划在还款中状态，请稍后再试。"),

    ORDER_CLASSIFY_ERROR(150034, "订单分类有误"),
    PART_REPAY_NOT_SUPPORT(150035, "该借款分期不支持部分还款，请全额还款"),
    REPAY_BEFORE_DOCKING_INCOME_SUCCESS_NOT_SUPPORT(150036, "放款机构正在处理您的上一笔还款，请稍后再次提交或咨询在线客服"),

    BEFORE_PART_REPAY_EXCEED_NOT_SUPPORT(150037, "不支持逾期前部分还款"),
    AFTER_PART_REPAY_EXCEED_BEFORE_DEBT_TRANSFER_NOT_SUPPORT(150038, "不支持逾期后债转前部分还款"),
    AFTER_DEBT_TRANSFER_PART_REPAY_NOT_SUPPORT(150039, "不支持债转后部分还款"),
    MULTIPLE_ORDERS_PART_REPAY_NOT_SUPPORT(150040, "不支持多订单还款"),
    NOT_LAST_REPAYMENT_DATE_SETTLE_NOT_SUPPORT(150041, "不支持非最后一期的还款日结清"),
    PARTIAL_REPAYMENT_EARLY_REPAY_NOT_SUPPORT(150042, "不支持逾期前修改金额后提交（部分扣款）"),
    PARTIAL_REPAYMENT_EXPIRE_REPAY_NOT_SUPPORT(150043, "不支持逾期后修改金额后提交（部分扣款）"),
    AFTER_OVER_DUE_BEFORE_DEBT_TRANSFER_REPAY_NOT_SUPPORT(150044, "不支持逾期后债转前全部还款"),
    MULTIPLE_ORDERS_WITH_FREE_REPAY_NOT_SUPPORT(150045, "当前有订单不支持一起还，请重新选择后提交"),
    STAGE_PLAN_CAN_NOT_FOUND_FROM_FUND(150046, "未能正确获取到资方还款计划"),
    FREE_REPAY_LEFT_PRINCIPAL_LESS_THAN_MIN_LIMIT(150047, "剩余本金不能小于%s元，您可修改金额或全部归还"),
    FREE_REPAY_MIN_REPAY_AMOUNT_LESS_THAN_LEFT_PRINCIPAL_LIMIT(150048, "还款最小金额应大于总息费，您可修改金额归还"),
    FREE_REPAY_MIN_REPAY_AMOUNT_LESS_THAN_MIN_LIMIT(150049, "还款最小金额为0.01元，您可修改金额归还"),
    REPAY_BEFORE_FUND_PAY_OFF(150050, "不支持对资结清前还款"),
    GRAY_CHECK_MODE_NOT_SUPPORT(150051, "还款校验模式不支持"),
    GRAY_CHECK_MODE_PARAM_ERROR(150052, "还款校验模式参数异常"),
    REPAY_DAY_PART_REPAY_NOT_SUPPORT(150053, "不支持还款日部分还款"),
    REPAY_AFTER_FUND_PAY_OFF_NOT_SUPPORT(150054, "不支持对资结清后还款"),
    EARLY_SETTLE_AFTER_EARLY_REPAY_NOT_SUPPORT(150055, "不支持提前还款后订单提前结清"),
    REPAY_DEGRADATION(150056, "资方已下线,暂不支持还款"),
    ;


    ErrorResponseConstants(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    private int code;

    private String msg;

    public static String getTagByCode(int code) {
        for (ErrorResponseConstants errorItem : values()) {
            if (errorItem.code == code) {
                return errorItem.name();
            }
        }
        return null;
    }
}
