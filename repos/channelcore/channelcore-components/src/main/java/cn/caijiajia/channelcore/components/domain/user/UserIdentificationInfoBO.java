package cn.caijiajia.channelcore.components.domain.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 用户身份证信息
 * @author xiayu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("身份证信息对象")
public  class UserIdentificationInfoBO {

    /**
     * 身份证背面文件路径
     */
    @ApiModelProperty("身份证背面文件路径")
    @NotBlank(message = "身份证背面文件路径不能为空")
    private String idCardBack;

    /**
     * 身份证正面文件路径
     */
    @ApiModelProperty("身份证正面文件路径")
    @NotBlank(message = "身份证背面文件路径不能为空")
    private String idCardFront;

    /**
     * 影像件ocr供应商
     */
    @ApiModelProperty("影像件ocr供应商")
    private String supplier;

    /**
     * 身份证-户籍地址
     */
    @ApiModelProperty("身份证-户籍地址")
    // @NotBlank(message = "身份证-户籍地址不能为空")
    private String identificationAddress;

    /**
     * 身份证号
     */
    @ApiModelProperty("身份证号")
    @NotBlank(message = "身份证号不能为空")
    private String identificationNo;

    /**
     * 签发机关
     */
    @ApiModelProperty("签发机关")
    // @NotBlank(message = "签发机关不能为空")
    private String issueGroup;

    /**
     * 身份证-姓名
     */
    @ApiModelProperty("身份证-姓名")
    @NotBlank(message = "身份证-姓名不能为空")
    private String name;

    /**
     * 民族
     */
    @ApiModelProperty("民族")
    // @NotBlank(message = "民族不能为空")
    private String nation;


    /**
     * 证件有效期开始
     */
    @NotBlank(message = "客户证件有效开始日期不能为空")
    @ApiModelProperty("客户证件有效开始日期，格式为：YYYY-MM-dd")
    private String certificateValidFrom;

    /**
     * 证件有效期结束
     */
    @NotBlank(message = "客户证件有效结束日期不能为空")
    @ApiModelProperty("客户证件结束日期，格式为：YYYY-MM-dd")
    private String certificateValidTo;

    /**
     * 对客采集时间
     */
    @NotNull
    @ApiModelProperty("身份证-对客采集时间")
    private Date collectAt;
}