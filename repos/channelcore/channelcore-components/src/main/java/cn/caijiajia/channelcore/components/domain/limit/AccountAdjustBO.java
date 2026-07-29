package cn.caijiajia.channelcore.components.domain.limit;

import cn.caijiajia.channelcore.components.domain.BaseInfoBo;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.contract.ContractInfoBO;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.constants.enums.LimitAdjustBizSceneEnum;
import cn.caijiajia.channelcore.resp.BaseResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/8/14 10:31
 */
@Getter
@Setter
@NoArgsConstructor
public class AccountAdjustBO extends BaseInfoBo {


    @ApiModelProperty("授信申请号")
    private String applyNo;


    @ApiModelProperty("调额流水号")
    private String bizSerial;

    /**
     * 调额场景
     */
    @ApiModelProperty("调额场景")
    private LimitAdjustBizSceneEnum adjustScene;

    @ApiModelProperty("协议信息列表")
    private List<ContractInfoBO> contractSnapshots;

    private ChannelConfigBo channelConfigBo;

    private List<FileInfoBo> fileInfoBoList;
}
