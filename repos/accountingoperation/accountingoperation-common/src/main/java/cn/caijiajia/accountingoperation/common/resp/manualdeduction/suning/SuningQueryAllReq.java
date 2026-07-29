package cn.caijiajia.accountingoperation.common.resp.manualdeduction.suning;

import lombok.Data;

/**
 * <pre>
 * 苏宁银行线下还款查询请求
 * </pre>
 * Created by maxinyu on 2022-03-25.
 */
@Data
public class SuningQueryAllReq {

    private String uid;
    /** 订单号 */
    private String orderNo;
    /** 客户号 */
    private String customerNo;
    /** 转账姓名 */
    private String transferName;
    /** 转账卡号 */
    private String transferCardNo;
    /** 还款结果 */
    private String repayResult;
    /** 操作人 */
    private String operator;
    /** 提交开始日期：00：00：00开始 */
    private String submitStartDate;
    /** 提交结束日期：23：59：59结束 */
    private String submitEndDate;

}
