package cn.caijiajia.customeroperation.common.resp.view;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 功能:客户证件信息视图响应
 *
 * @author 刘豪
 * @date 2025/12/4
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerIdCardViewVo {

    /**
     * 客户姓名
     */
    @ApiModelProperty("客户姓名")
    private String name;

    /**
     * 性别,男、女、未知
     */
    @ApiModelProperty("客户性别")
    private String gender;

    /**
     * 证件类型，身份证、护照
     */
    @ApiModelProperty("客户证件类型")
    private String certificateType;
    /**
     * 证件号码，身份证号码
     */
    @ApiModelProperty("客户证件号码")
    private String certificateNo;
    /**
     * 客户民族
     */
    @ApiModelProperty("客户民族")
    private String nation;


    /**
     * 身份证地址
     */
    @ApiModelProperty("身份证地址")
    private String identificationAddress;
    /**
     * 发证机关
     */
    @ApiModelProperty("发证机关")
    private String issueGroup;

    /**
     * 证件有效期
     */
    @ApiModelProperty("客户证件有效期")
    private String certificateValid;

}
