package cn.caijiajia.repayfront.common.vo;

import cn.caijiajia.repayfront.common.enums.RepayGrayCheckMode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "待还款单信息")
public class RepayOrderVo {

    /**
     * 订单号
     */
    @NotNull(message = "订单号不能为空")
    @ApiModelProperty(name = "订单号", required = true)
    private String orderNo;

    /**
     * uid
     */
    @ApiModelProperty(name = "UID", required = true)
    @Deprecated
    private String uid;

    /**
     * assetId
     */
    @NotNull(message = "assetId不能为空")
    @ApiModelProperty(name = "资金包", required = true)
    private String assetId;

    /**
     * bank
     */
    @NotNull(message = "bank不能为空")
    @ApiModelProperty(name = "资金方", required = true)
    private String bank;

    /**
     * productType
     */
    @NotNull(message = "productType不能为空")
    @ApiModelProperty(name = "产品类型", required = true)
    private String productType;

    /**
     * 分期数据
     */
    @Valid
    @ApiModelProperty(name = "分期数据", required = true)
    private List<StagePlanVo> stagePlanVos;

    /**
     * 还款置灰模式
     *
     * @see RepayGrayCheckMode
     */
    private String grayCheckMode;

}
