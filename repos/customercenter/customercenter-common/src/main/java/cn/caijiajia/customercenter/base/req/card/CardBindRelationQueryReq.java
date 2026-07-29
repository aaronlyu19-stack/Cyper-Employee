package cn.caijiajia.customercenter.base.req.card;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 卡绑定关系查询 req
 *
 * @author 黄昊
 * @date 2024/11/28 1:42 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardBindRelationQueryReq {

    @ApiModelProperty("uid")
    @NotBlank(message = "uid不能为空")
    private String uid;

    @ApiModelProperty("所属渠道")
    @NotBlank(message = "所属渠道不能为空")
    private String bindChannel;

    @ApiModelProperty("业务类型")
    private String busiType;

    @ApiModelProperty("资方")
    private String assetBank;

    @ApiModelProperty("资金包")
    private String assetId;

    @ApiModelProperty("是否查询所有卡")
    private Boolean isQueryAllCard;

    @ApiModelProperty("传入资方时，是否不by资方过滤卡列表")
    private Boolean notFilterByAsset;

}
