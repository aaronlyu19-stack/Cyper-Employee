package cn.caijiajia.channelcore.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 *
 * @author xiayu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("进件信息对象")
public class UserSupplementInfoVo {

    /**
     * 个人基本信息
     */
    @ApiModelProperty("个人基本信息")
    @Valid
    private UserBasicSupplementInfoVo userBasicInfo;

    /**
     * 联系人信息
     */
    @ApiModelProperty("联系人信息")
    @Valid
    private List<UserContactInfoVo> contactInfoList;

    /**
     * 人脸信息
     */
    @ApiModelProperty("人脸信息")
    @Valid
    private List<UserFaceInfoVO> faceInfoList;

    /**
     * 身份信息
     */
    @ApiModelProperty("身份信息")
    @Valid
    private UserIdentificationInfoVO identificationInfo;


}