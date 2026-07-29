package cn.caijiajia.accountingoperation.domain.excel;

import cn.caijiajia.accountingoperation.excel.ExcelExport;
import io.github.biezhi.excel.plus.annotation.ExcelColumn;
import lombok.*;

/**
 * @author : wangzhicheng
 * @create 2023/1/13 9:59 AM
 */
@Data
public class RefundEduce {

    @ExcelExport("订单号")
    private String orderNo;

    @ExcelExport("退款分类")
    private String refundType;

    @ExcelExport("退款原因")
    private String refundReason;

    @ExcelExport("退款金额")
    private String refundAmount;

}
