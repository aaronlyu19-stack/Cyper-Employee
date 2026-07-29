package cn.caijiajia.fundcore.job.buyback.hrbbc;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.metadata.BaseRowModel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * @author liuhai
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class HrbbcExcelPropertyIndexMode extends BaseRowModel implements Serializable {
    @ExcelProperty(value = {"loan_receipt_no"}, index = 1)
    private String loanReceiptNo;

}
