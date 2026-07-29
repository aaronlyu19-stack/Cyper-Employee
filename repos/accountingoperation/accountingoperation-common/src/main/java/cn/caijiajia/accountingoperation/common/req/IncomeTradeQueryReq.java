package cn.caijiajia.accountingoperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import java.util.Date;

/**
 * @author LiLinZhi
 * @date 2018-05-08 上午10:49
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class IncomeTradeQueryReq {

    public static final String YYYY_MM_DD = "yyyy-MM-dd";
    /**
     * 客户姓名
     */
    private String name;
    private String mobile;
    /**
     * 客户号
     */
    private String customerNo;

    /**
     * 传入的是一个 unix 时间戳
     * 入账开始日期 create_date in account_trade_history
     */
    private Date incomeDateFrom;

    /**
     * 流水号
     */
    private String incomeSerial;

    /**
     * 入账截止日期
     */
    private Date incomeDateTo;

    /**
     * 线下还款工单号
     */
    private String offlineWorkOrderNo;

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 分期计划号
     */
    private String stagePlanNo;

    @Min(value = 1, message = "page is not less than one!")
    private Integer pageNo = 1;

    @Min(value = 1, message = "size is not less than one!")
    private Integer pageSize = 10;

}
