package cn.caijiajia.customercenter.base.req.card;

import cn.caijiajia.customercenter.base.req.BaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 默认卡设置req
 *
 * @author 黄昊
 * @date 2024/7/19 4:37 PM
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DefaultCardSetReq extends BaseReq {


    @ApiModelProperty("卡号id")
    @NotBlank(message = "cardId不能为空")
    private String cardId;


    @ApiModelProperty("该卡绑定渠道")
    @NotBlank(message = "绑定渠道不能为空")
    private String bindChannel;

    /**
     * 请求数据来源（rc/re）
     */
    @ApiModelProperty("请求数据来源（rc/re）")
    private String dataSource;


    /**
     * 资方bank
     */
    @ApiModelProperty("资方bank")
    private String assetBank;

    /**
     * 资金包
     */
    @ApiModelProperty("资金包")
    private String assetId;

    /**
     * 是否设置为资方默认卡
     */
    @ApiModelProperty("是否设置为资方默认卡")
    private Boolean assetDefaultCard;

    /**
     * 是否设置为业务默认卡
     */
    @ApiModelProperty("是否设置为业务默认卡")
    private Boolean businessDefaultCard;

    /**
     * 卡适用业务类型
     */
    @ApiModelProperty("卡适用业务类型")
    private String businessType;

}
