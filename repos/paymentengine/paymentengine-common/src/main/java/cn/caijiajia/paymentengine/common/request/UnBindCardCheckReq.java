package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 解绑卡校验请求对象
 * 用于解绑卡前置校验场景，与 UnBindCardReq 的区别：
 * 1. 仅用于业务规则校验，不涉及数据库操作
 * 2. 不会生成交易流水记录
 * 3. 适用于预校验、前置校验等场景
 *
 * @author: wuqingwu
 * @create: 2026/01/05 14:30
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnBindCardCheckReq {

    @ApiModelProperty("申请流水号,全局唯一")
    @NotBlank(message = "申请流水号不能为空")
    private String bizSerial;

    @ApiModelProperty("用户标识")
    @NotBlank(message = "uid不能为空")
    private String uid;

    @ApiModelProperty("银行卡ID")
    @NotBlank(message = "卡Id不能为空")
    private String cardId;

    @ApiModelProperty("交易类型")
    @NotNull(message = "交易类型不能为空")
    private TransTypeEnum transType;

    @ApiModelProperty("所属渠道")
    @NotNull(message = "所属渠道不能为空")
    private Function cardChannel;

    @ApiModelProperty("请求来源")
    @NotBlank(message = "请求来源不能为空")
    private String requestSource;

    @ApiModelProperty("是否校验默认卡,默认TRUE")
    private Boolean checkDefaultCard = Boolean.TRUE;

    @ApiModelProperty("扩展域,不可随意传值,需下游确认")
    private Map<String,Object> reqExtInfo;

}