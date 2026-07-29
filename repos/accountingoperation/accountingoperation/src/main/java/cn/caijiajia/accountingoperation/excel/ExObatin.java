package cn.caijiajia.accountingoperation.excel;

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
public class ExObatin implements   ExData{
    private int rowIndex;
    private String errorMsg;

    @ExClolumn(index = 0)
    @NotBlank(message = "assetId不能为空")
    private String assetId;

    @ExClolumn(index = 1)
    @NotBlank(message = "orderNo不能为空")
    private String orderNo;

    @ExClolumn(index = 2)
    @NotBlank(message = "planNo不能为空")
    private String planNo;

    @ExClolumn(index = 3)
    @NotBlank(message = "content不能为空")
    private String content;

    @ExClolumn(index = 4)
    @NotBlank(message = "ratiossetId不能为空")
    private String ratio;

    @ExClolumn(index = 5)
    @NotBlank(message = "buyback不能为空")
    @DecimalMin(value = "1",message = "最小1")
    @DecimalMax(value = "2",message = "最大2")
    private String buyBack;

    @ExClolumn(index = 6)
    @NotBlank(message = "time不能为空")
    private String time;

}
