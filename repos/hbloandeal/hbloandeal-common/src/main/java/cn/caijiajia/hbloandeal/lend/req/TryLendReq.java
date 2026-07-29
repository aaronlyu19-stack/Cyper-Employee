package cn.caijiajia.hbloandeal.lend.req;

import cn.caijiajia.hbloandeal.common.constant.LendTagEnum;
import cn.caijiajia.tradecommon.tradebase.enums.BizTypeCode;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.hibernate.validator.constraints.NotBlank;

/**
 * 借款
 *
 * @author wangtingting
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TryLendReq {

    @NotBlank
    @ApiModelProperty("用户UID")
    private String uid;

    @NotBlank
    @ApiModelProperty("借款业务类型")
    private String businessType;

    @ApiModelProperty("白条的订单号码")
    private String goodsOrderId;

    @ApiModelProperty("借款类型")
    private String lendType;

    @ApiModelProperty("待定字段")
    private String productId;

    @ApiModelProperty("代偿信用卡还款金额")
    private Integer preferredAmount;

    @ApiModelProperty("代偿信用卡卡号")
    private String preferredCardId;

    @ApiModelProperty("还呗代偿-借款流水号")
    private String preferredOrderId;

    @ApiModelProperty("信用卡还款方式的标志（目前仅有还呗代偿和还呗无忧的标志）")
    private LendTagEnum lendTagEnum;

    @ApiModelProperty("是否走贷中补资料逻辑")
    private Boolean supplementInLoaning;

    @ApiModelProperty("是否走贷中补资料逻辑")
    private String cjjId;

    @ApiModelProperty("设备信息")
    private JSONObject deviceInfo;

    @ApiModelProperty("是否从贷中补件可选弹窗来")
    private Boolean isOptionalSupplement;

    public String getBizTypeByBusinessType() {
        return (BizTypeCode.isCash(this.businessType)) && BizTypeCode.LARGE_LOAN.name().equals(this.lendType) ? BizTypeCode.LARGE_LOAN.name() : this.businessType;
    }

    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    /**
     * 是否是还呗代偿业务
     */
    public boolean isPreferredLend() {
        return (null != this.lendTagEnum && LendTagEnum.PREFERRED_LEND.name().equals(this.lendTagEnum.name()));
    }
}
