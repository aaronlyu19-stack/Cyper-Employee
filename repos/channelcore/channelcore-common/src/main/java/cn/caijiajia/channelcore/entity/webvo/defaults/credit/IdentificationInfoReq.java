package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("身份证信息")
public class IdentificationInfoReq {

    /**
     * 身份证-身份证号
     */
    @ApiModelProperty("身份证号")
    private String identificationNo; // user_apply_info

    /**
     * 身份证-姓名
     */
    @ApiModelProperty("身份证-姓名")
    private String name; // user_apply_info

    /**
     * 身份证-户籍地址
     */
    @ApiModelProperty("身份证-户籍地址")

    private String identificationAddress; // user_apply_info

    /**
     * 身份证-有效期限
     */
    @ApiModelProperty("身份证-有效期限 格式 2018.10.10-2038.10.10  或者 2018.10.10-长期")
    private String validDate; // user_apply_info

    /**
     * 性别
     */
    @ApiModelProperty("性别")
    private String sex;

    /**
     * 民族
     */
    @ApiModelProperty("民族")
    private String nation; // user_apply_info

    /**
     * 签发机关
     */
    @ApiModelProperty("签发机关")
    private String issueGroup; // user_apply_info

    /**
     * 身份证-正面照片
     */
    @ApiModelProperty("身份证-正面照片")
    private ImageInfoReq idCardFront;

    /**
     * 身份证-反面照片
     */
    @ApiModelProperty("身份证-反面照片")
    private ImageInfoReq idCardBack;

    @ApiModelProperty("身份证-正面裁剪照片")
    private ImageInfoReq idCardCutFront;


    @ApiModelProperty("身份证-反面裁剪照片")
    private ImageInfoReq idCardCutBack;


    @ApiModelProperty("姓名是否手动修改过，大额贷项目会传该值")
    private Boolean nameModified;

}

