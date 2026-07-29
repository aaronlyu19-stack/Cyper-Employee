package cn.caijiajia.accountingoperation.common.resp.remittance;

import cn.caijiajia.accountingoperation.common.bo.RemittanceOrderBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * date 2019/8/21
 * time 下午2:43
 *
 * @author lilongsheng
 */
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel("确认退汇订单信息响应参数")
public class ConfirmRemittanceOrderInfoResp {
    @ApiModelProperty("订单信息")
    List<RemittanceOrderBo> remittanceOrderBos;

    /**
     * 若根据身份证号判断条数，该条数只显示Excel中的身份证记录数
     */
    @ApiModelProperty("成功条数）")
    private List<String> successTotalSerials;

    /**
     * 若根据身份证号判断条数，该条数只显示Excel中的身份证记录数
     */
    @ApiModelProperty("失败条数")
    private List<String> failTotalSerials;

    @ApiModelProperty("退汇处理方式")
    private String dealWithType;

    @ApiModelProperty("本金总金额")
    private Integer principalAmount;

    @ApiModelProperty("冲销总金额")
    private Integer reverseAmount;

    @ApiModelProperty("总条数")
    private Integer totalSize;

}
