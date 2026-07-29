package cn.caijiajia.accountingoperation.fixdata;

import cn.caijiajia.accountingoperation.excel.ExClolumn;
import cn.caijiajia.accountingoperation.excel.ExData;
import cn.caijiajia.accountingoperation.excel.ExSheet;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;

/**
 * @author yuyizhao
 */
@ExSheet(dataStart = 1)
@Setter
@Getter
public class ExFix implements   ExData{
    private int rowIndex;
    private String errorMsg;

    private String orderNo;

    @ExClolumn(index = 0)
    @NotBlank(message = "stagePlan不能为空")
    private String stagePlan;

    @ExClolumn(index = 1)
    @NotBlank(message = "direction不能为空")
    private String direction;

    @ExClolumn(index = 2)
    @NotBlank(message = "component不能为空")
    private String component;

    @ExClolumn(index = 3)
    @NotBlank(message = "amount不能为空")
    private String amount;


}
