package cn.caijiajia.repayengine.common.api.resp;

import cn.caijiajia.repayengine.common.enums.RepayStatus;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * 还款提交结果返回
 * @description: 还款提交结果返回
 * @author: wuqingwu
 * @create: 2024/09/05 15:02
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款提交结果返回")
public class RepaySubmitResp {

    /**
     * 请求流水号
     */
    @ApiModelProperty("请求流水号")
    private String bizSerial;
    /**
     * 还款状态
     * @see RepayStatus
     */
    @ApiModelProperty("还款状态 @see cn.caijiajia.repayengine.common.enums.RepayStatus")
    private String repayStatus;
    /**
     * 错误码
     */
    @ApiModelProperty("错误码")
    private String code;
    /**
     * 错误描述
     *
     */
    @ApiModelProperty("错误描述")
    private String desc;
}
