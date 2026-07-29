package cn.caijiajia.channelcore.components.domain.credit;


import cn.caijiajia.channelcore.components.domain.BaseInfoBo;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.components.domain.user.UserApplyInfoBO;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.channelcore.enums.SupplementSceneEnum;
import cn.caijiajia.channelcore.vo.UserSupplementInfoVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <strong>审核申请</strong>
 *
 * @author shaowei.duan
 */
@Getter
@Setter
@ApiModel("授信申请请求对象")
public class CreditSupplementInfoBo extends BaseInfoBo {


    @ApiModelProperty("入口场景")
    @NotNull(message = "入口场景不能为空")
    private SupplementSceneEnum supplementSceneEnum;
    /**
     * 业务流水号
     */
    @ApiModelProperty("业务流水号")
    private String bizSerial;

    @Valid
    @NotNull(message = "进件信息不能为空")
    private UserApplyInfoBO supplementInfo;

    private List<FileInfoBo> fileInfoBoList;

}


