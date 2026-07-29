package cn.caijiajia.customercenter.base.resp.customer;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 客户基本信息，一级和二级信息
 *
 * @author 林选伟
 * @date 2024/4/25 17:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerInfoDto {

    /**
     * 用户ID
     */
    @ApiModelProperty("uid")
    private String uid;

    /**
     * 客户号
     */
    @ApiModelProperty("客户号")
    private String customerNo;

    /**
     * 客户主要信息
     */
    @ApiModelProperty("客户主要信息")
    private CustomerMainDto customerMainDto;

    /**
     * 客户渠道信息
      */
    @ApiModelProperty("客户渠道信息")
    private List<CustomerChannelDto> customerChannelDtoList;

    /**
     * 客户联系人信息
     */
    @ApiModelProperty("客户联系人信息")
    private List<CustomerContactDto> customerContactDtoList;

    /**
     * 客户工作信息
     */
    @ApiModelProperty("客户工作信息")
    private List<CustomerWorkDto> customerWorkDtoList;

    /**
     * 客户学历信息
     */
    @ApiModelProperty("客户学历信息")
    private List<CustomerEducationDto> customerEducationDtoList;

    /**
     * 客户地址信息
     */
    @ApiModelProperty("客户地址信息")
    private List<CustomerAddressDto> customerAddressDtoList;

    /**
     * 客户号码信息
     */
    @ApiModelProperty("客户号码信息")
    private List<CustomerMobileDto> customerMobileDtoList;

}
