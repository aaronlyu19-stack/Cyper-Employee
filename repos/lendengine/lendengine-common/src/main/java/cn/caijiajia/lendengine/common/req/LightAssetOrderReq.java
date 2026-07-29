package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Pattern;
import java.util.List;

/**
 * Name: cn.caijiajia.lendengine.common.req<br>
 * Date: 2020-04-24<br>
 * Time: 17:11<br>
 *
 * @author zhangzhiwei
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("轻资产查询参数")
public class LightAssetOrderReq {

    @ApiModelProperty(value = "uid")
    private String uid;

    @ApiModelProperty(value = "交易流水号")
    private String bizSerial;

    @ApiModelProperty(value = "订单号")
    private List<String> orderNos;

    @ApiModelProperty(value = "订单状态")
    @Pattern(regexp = "lending|lent|lendFailed|payoff|rejected", message = "lendStatues的值不支持")
    private List<String> lendStatues;

    @ApiModelProperty(value = "资方")
    private List<String> assetBanks;

    @ApiModelProperty(value = "资方资产编号")
    private List<String> assetProductIds;

    @ApiModelProperty(value = "账号类型")
    private List<String> accountTypes;

    @ApiModelProperty(value = "对客订单号")
    private List<String> cusOrderNos;

    @ApiModelProperty(value = "是否查询资方接口更新订单")
    private boolean queryBankPayOff = false;

    @ApiModelProperty(value = "是否查询tidb冷备数据")
    private boolean coldBackupQuery = false;

}
