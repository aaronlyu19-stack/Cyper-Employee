package cn.caijiajia.customercenter.base.resp;

import cn.caijiajia.customercenter.base.resp.customer.*;
import cn.caijiajia.customercenter.base.resp.customer.property.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 客户全量信息，该类主要用来承载customer_change_log表的变更记录
 *
 * @author 林选伟
 * @date 2024/4/25 17:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerTotalDto {
    // 用户ID
    private String uid;

    // 客户ID
    private String customerNo;

    // 客户主要信息，一级信息
    private CustomerMainDto customerMainDto;

    // 客户渠道信息，二级信息，可能包含多个渠道
    private List<CustomerChannelDto> customerChannelDtos;

    // 客户联系人列表
    private List<CustomerContactDto> customerContactDtos;

    // 客户地址列表
    private List<CustomerAddressDto> customerAddressDtos;

    // 客户工作信息列表
    private List<CustomerWorkDto> customerWorkDtos;

    // 客户资产：客户名下公司列表
    private List<CustomerCompanyDto> customerCompanyDtos;

    // 客户资产：客户房产列表
    private List<CustomerHouseDto> customerHouseDtos;

    // 客户资产：客户公积金列表
    private List<CustomerHousingFoundDto> customerHouseingFoundDtos;

    // 客户资产：客户车辆列表
    private List<CustomerVehicleDto> customerVehicleDtos;

    // 客户资产：客户保单列表
    private List<CustomerInsuranceDto> customerInsuranceDtos;

}
