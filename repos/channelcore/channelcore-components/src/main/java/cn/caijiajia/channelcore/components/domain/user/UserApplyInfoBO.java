package cn.caijiajia.channelcore.components.domain.user;

import cn.caijiajia.channelcore.components.domain.UserCardInfoBo;
import cn.caijiajia.channelcore.components.domain.contract.ContractInfoBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
public  class UserApplyInfoBO {

    /**
     * 个人基本信息
     */
    @ApiModelProperty("个人基本信息")
    private UserBasicInfoBO userBasicInfo;

    /**
     * 联系人信息
     */
    @ApiModelProperty("联系人信息")
    private List<UserContactInfoBO> contactInfoList;

    /**
     * 人脸信息
     */
    @ApiModelProperty("人脸信息")
    private List<UserFaceInfoBO> faceInfoList;

    /**
     * 身份信息
     */
    @ApiModelProperty("身份信息")
    private UserIdentificationInfoBO identificationInfo;

    /**
     * 卡信息列表
     */
    @ApiModelProperty("卡信息列表")
    private List<UserCardInfoBo> userCardInfoList;

    /**
     * 协议信息列表
     */
    @ApiModelProperty("协议信息列表")
    private List<ContractInfoBO> contractSnapshots;

}