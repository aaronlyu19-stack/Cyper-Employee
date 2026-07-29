package cn.caijiajia.repayengine.common.resp;

import cn.caijiajia.repayengine.common.enums.VerifyResultEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 轻资产同步还款验码响应
 *
 * @author RepayEngine
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "轻资产同步还款验码响应")
public class LightAssetSyncVerifyResp {

    @ApiModelProperty("还款申请号")
    private String repayApplyNo;

    @ApiModelProperty("验码结果 SUCCESS/FAIL")
    private VerifyResultEnum verifyResult;

    @ApiModelProperty("描述信息")
    private String desc;
}