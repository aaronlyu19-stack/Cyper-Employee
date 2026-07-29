package cn.caijiajia.repayengine.common.api.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 创建卡
 * @description: 创建卡
 * @author: wuqingwu
 * @create: 2024/09/14 11:17
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "创建卡请求")
public class CreateCardReq {

    /**
     * 用户标识
     */
    @ApiModelProperty("用户标识")
    @NotBlank(message = "用户标识不能为空")
    private String uid;
    /**
     * 用户名
     */
    @ApiModelProperty("用户名")
    @NotBlank(message = "用户名不能为空")
    private String userName;
    /**
     * 手机号
     */
    @ApiModelProperty("手机号")
    @NotBlank(message = "手机号不能为空")
    private String bankMobile;
    /**
     * 卡号
     */
    @ApiModelProperty("卡号")
    @NotBlank(message = "卡号不能为空")
    private String cardNo;
    /**
     * 卡类型，信用卡CREDIT, 储蓄卡DEBIT
     */
    @ApiModelProperty("卡类型,CREDIT-信用卡, DEBIT-储蓄卡")
    @NotBlank(message = "卡类型不能为空")
    private String cardType;
    /**
     * 证件类型，1身份证
     */
    @ApiModelProperty("证件类型,1-身份证")
    @NotNull(message = "证件类型不能为空")
    private Integer certificateType;
    /**
     * 证件号码
     */
    @ApiModelProperty("证件号码")
    @NotBlank(message = "证件号码不能为空")
    private String certificateNo;
    /**
     * 卡所属渠道
     */
    @ApiModelProperty("卡所属渠道")
    @NotBlank(message = "卡所属渠道不能为空,默认SHHB")
    private String cardChannel;
    /**
     * 场景
     */
    @ApiModelProperty("场景码")
    @NotBlank(message = "场景不能为空")
    private String sceneCode;
    /**
     * 信用卡额度
     */
    @ApiModelProperty("信用卡额度")
    private Integer creditLimit;
    /**
     * 信用卡还款日
     */
    @ApiModelProperty("信用卡还款日")
    private String repaymentDay;
}
