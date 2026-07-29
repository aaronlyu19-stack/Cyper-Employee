package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.paymentengine.common.enums.RealNameStatusEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 创建绑卡协议请求对象
 * @author: wuqingwu
 * @create: 2024/07/17 11:45
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RealNameCreateCardContract {

    @ApiModelProperty("用户标识")
    @NotBlank(message = "用户标识不能为空")
    private String uid;

    @ApiModelProperty("渠道")
    @NotBlank(message = "渠道不能为空")
    private String channel;

    @ApiModelProperty("身份证号")
    @NotBlank(message = "身份证号不能为空")
    private String identificationNo;

    @ApiModelProperty("实名认证状态")
    @NotNull(message = "实名认证状态不能为空")
    private RealNameStatusEnum realNameStatus;

    @ApiModelProperty("失败描述")
    private String failureDesc;

    @ApiModelProperty("姓名")
    @NotBlank(message = "姓名不能为空")
    private String name;
}
