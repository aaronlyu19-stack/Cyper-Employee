package cn.caijiajia.accountingoperation.common.resp.manualdeduction.suning;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 苏宁银行线下还款查询响应
 * </pre>
 * Created by maxinyu on 2022-03-25.
 */
@Data
public class SuningQueryResp {

    private String uid;
    /** 订单号 */
    private String orderNo;
    /** 客户姓名 */
    private String custName;
    /** 转账姓名 */
    private String transferName;
    /** 转账卡号 */
    private String transferCardNo;
    /** 转账金额 */
    private Double transferAmount;
    /** 结清方式 */
    private String settleType;
    /** 还款结果 */
    private String repayResult;
    /** 还款结果描述 **/
    private String resultDesc;
    /** 操作人 */
    private String operator;
    /** 提交日期 */
    private Date submitDate;
    /** 入账日期 */
    private Date incomeDate;
    /** 苏宁订单号 */
    private List<String> orderNos;

}
