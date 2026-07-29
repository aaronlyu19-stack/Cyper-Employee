package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author handian
 * @Date 2021/12/6 11:38
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryOrderInfoReq {

    @NotBlank(message = "uid 不能为空")
    @ApiModelProperty(value = "uid")
    private String uid;

    @ApiModelProperty(value = "订单流水号")
    private List<String> bizSerial;

    @ApiModelProperty(value = "订单号")
    private List<String> orderNos;

    @ApiModelProperty(value = "订单状态")
//    @Pattern(regexp = "lending|lent|lendFailed|payoff|rejected", message = "lendStatues的值不支持")
    private List<String> lendStatues;

    @ApiModelProperty(value = "账户类型,为空默认不查询还享花数据")
    private List<String> accountTypes;

    @ApiModelProperty(value = "业务类型")
    private List<String> bizType;

    @ApiModelProperty(value = "是否查询资方标签")
    private Boolean fetchFundTag;

    @ApiModelProperty(value = "是否查询tidb冷备数据")
    private boolean coldBackupQuery = false;

    @ApiModelProperty(value = "是否不同步保存轻资产结清状态")
    private boolean noSyncLightOrderStatus = false;//默认同步保存轻资产结清状态

    @ApiModelProperty(value = "是否只查询借款所在地")
    private boolean onlyQueryLendLocation = false;

    @ApiModelProperty(value = "查询曝光权益信息")
    private boolean queryExposeEquity = false;

    @ApiModelProperty(value = "是否是通过订单号查询，如果是by订单号，则忽律其他查询条件")
    private boolean byOrderNo = false;
}
