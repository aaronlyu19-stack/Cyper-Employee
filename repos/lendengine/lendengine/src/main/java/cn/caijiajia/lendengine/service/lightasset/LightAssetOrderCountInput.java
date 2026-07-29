package cn.caijiajia.lendengine.service.lightasset;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author handian
 * @Date 2022/02/09 17:03
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("轻资产订单个数查询参数")
public class LightAssetOrderCountInput {

    @ApiModelProperty(value = "uid")
    @NotBlank(message = "uid不能为空")
    private String uid;

    @ApiModelProperty(value = "订单状态")
    private List<String> applyStatus;

    @ApiModelProperty(value = "资方")
    private List<String> assetBanks;

    @ApiModelProperty(value = "账号类型")
    private List<String> accountTypes;

}
