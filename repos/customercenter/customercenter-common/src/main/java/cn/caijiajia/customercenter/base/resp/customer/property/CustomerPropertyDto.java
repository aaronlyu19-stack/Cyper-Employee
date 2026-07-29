package cn.caijiajia.customercenter.base.resp.customer.property;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author 黄士民
 * @date 2024/5/27 16:00
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerPropertyDto {

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 客户ID
     */
    private String customerNo;

    /**
     * 客户资产：客户名下公司列表
     */
    private List<CustomerCompanyDto> customerCompanyDtos;

    /**
     * 客户资产：客户房产列表
     */
    private List<CustomerHouseDto> customerHouseDtos;

    /**
     * 客户资产：客户公积金列表
     */
    private List<CustomerHousingFoundDto> customerHousingFoundDtos;

    /**
     * 客户资产：客户车辆列表
     */
    private List<CustomerVehicleDto> customerVehicleDtos;

    /**
     * 客户资产：客户保单列表
     */
    private List<CustomerInsuranceDto> customerInsuranceDtos;
}
