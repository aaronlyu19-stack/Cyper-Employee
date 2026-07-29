package cn.caijiajia.accountingoperation.bo;

import cn.caijiajia.accountingoperation.excel.ExClolumn;
import cn.caijiajia.accountingoperation.excel.ExData;
import cn.caijiajia.accountingoperation.excel.ExObatin;
import cn.caijiajia.accountingoperation.excel.ExSheet;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@ExSheet
@Data
public  class ReconciliationExcelBO implements ExData {

    @ExClolumn(index = 0)
    @NotBlank(message = "转账日期不能为空")
    private String transferDate;
    @ExClolumn(index = 1)
    @NotBlank(message = "转账时间不能为空")
    private String transferTime;
    @ExClolumn(index = 2)
    @NotBlank(message = "总金额不能为空")
    private String transferAmount;
    @ExClolumn(index = 3)
    @NotBlank(message = "流水号不能为空")
    private String serialNumber;

    private int rowIndex;
    private String errorMsg;


    @Override
    public void setRowIndex(int index) {
        this.rowIndex = index;
    }

    @Override
    public void setErrorMsg(String msg) {
        this.errorMsg = msg;
    }
}
