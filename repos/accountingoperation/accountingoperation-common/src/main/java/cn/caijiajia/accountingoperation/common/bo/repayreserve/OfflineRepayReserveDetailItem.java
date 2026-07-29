package cn.caijiajia.accountingoperation.common.bo.repayreserve;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 线下预约还款查询预约明细
 * @author maxinyu
 * @description:
 * @date 2023-10-12 18:59
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OfflineRepayReserveDetailItem {
    /**预约单号*/
    private String reserveNo;
    /**订单号*/
    private String orderNo;
    /**分期号*/
    private String stagePlanNo;
    /**期数*/
    private Integer stageNo;
    /**应还金额*/
    private Integer amount;
    /**实还金额*/
    private Integer repayAmount;
    /**还款日期*/
    private Date repayDate;
    /**扩展字段*/
    private String extend;
    /**账期*/
    protected String stmtNo;

}
