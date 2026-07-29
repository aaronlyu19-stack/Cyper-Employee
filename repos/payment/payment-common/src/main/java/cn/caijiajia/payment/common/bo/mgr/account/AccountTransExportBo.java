package cn.caijiajia.payment.common.bo.mgr.account;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 账户交易导出对象
 *
 * @author: wuqingwu
 * @create: 2025/08/22 17:59
 */
@Setter
@Getter
public class AccountTransExportBo {

    @ExcelProperty(value = "账户名称", index = 0)
    private String accountName;

    @ExcelProperty(value = "交易时间", index = 1)
    private String transTime;

    @ExcelProperty(value = "内部单号", index = 2)
    private String innerSerial;

    @ExcelProperty(value = "交易流水号", index = 3)
    private String transSerial;

    @ExcelProperty(value = "交易类型", index = 4)
    private String transType;

    @ExcelProperty(value = "对方账户名称", index = 5)
    private String otherAccountName;

    @ExcelProperty(value = "交易摘要", index = 6)
    private String transSummary;

    @ExcelProperty(value = "交易金额(元)", index = 7)
    private String transAmount;

    @ExcelProperty(value = "交易状态", index = 8)
    private String transStatus;

    @ExcelProperty(value = "余额(元)", index = 9)
    private String accountBalance;
}
