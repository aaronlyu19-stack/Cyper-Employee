package cn.caijiajia.payment.domain.bo.manage.mgr;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Created by zengxiaojie on 2019/6/24.
 */
@Data
@Builder
@ApiModel("业务编码")
@AllArgsConstructor
@NoArgsConstructor
public class BizCodeConfigShortInfoBo {

    /**
     * 业务编码
     */
    @ApiModelProperty("业务编码")
    private String bizCode;

    /**
     * 业务名称
     */
    @ApiModelProperty("业务名称")
    private String bizName;


    /**
     * 支付渠道名称
     */
    @ApiModelProperty("支付渠道名称")
    public List<String> payChannels;

    /**
     * 副本号
     */
    @ApiModelProperty("副本号")
    private String snapshotNo;

    /**
     * 副本号
     */
    @ApiModelProperty("副本号")
    private boolean snapshotFlag;

}
