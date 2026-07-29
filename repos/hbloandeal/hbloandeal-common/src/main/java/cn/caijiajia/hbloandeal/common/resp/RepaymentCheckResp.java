package cn.caijiajia.hbloandeal.common.resp;

import cn.caijiajia.hbloandeal.common.bo.PoundageInfo;
import cn.caijiajia.hbloandeal.common.bo.RepayAmountComponent;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author shehong
 * @date 2019/3/14
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description ="还款校验结果")
public class RepaymentCheckResp {
    @ApiModelProperty("状态")
    private String status;
    @ApiModelProperty("信息")
    private String message;
    @ApiModelProperty("分期号集合")
    private List<String> stagePlanNoList;
    @ApiModelProperty("实际还款金额")
    private Integer actualRepayAmount;
    @ApiModelProperty("实际还款金额字符串")
    private String actualRepayAmountStr;
    @ApiModelProperty("还款金额")
    private Integer repayAmount;
    @ApiModelProperty("还款金额字符串")
    private String repayAmountStr;
    @ApiModelProperty("手续费信息")
    private PoundageInfo poundageInfo;
    @ApiModelProperty("是否提示")
    private Boolean needPop;
    @ApiModelProperty("提示信息")
    private String popMsg;
    @ApiModelProperty("切换卡提示信息")
    private String switchMsg;
    @ApiModelProperty("还款金额具体组成")
    private RepayAmountComponent repayAmountComponent;
}
