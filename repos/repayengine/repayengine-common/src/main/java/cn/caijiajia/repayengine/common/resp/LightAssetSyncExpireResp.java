package cn.caijiajia.repayengine.common.resp;

import cn.caijiajia.repayengine.common.enums.ExpireResultEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 轻资产同步还款失效响应
 *
 * @author RepayEngine
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "轻资产同步还款失效响应")
public class LightAssetSyncExpireResp {

    @ApiModelProperty("还款申请号")
    private String repayApplyNo;

    @ApiModelProperty("失效结果 ACCEPTED")
    private ExpireResultEnum expireResult;

    @ApiModelProperty("描述信息")
    private String desc;
}