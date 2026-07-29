package cn.caijiajia.customercenter.customer.po;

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
public class CustomerTotalInfo {
    // 用户ID
    private String uid;

    // 客户ID
    private String customerNo;

    // 客户主要信息，一级信息
    private CustomerMainInfo customerMainInfo;

    // 客户渠道信息，二级信息
    private CustomerChannelInfo customerChannelInfo;

    // 客户联系人列表
    private List<CustomerContactInfo> contactList;

    // 客户地址列表
    private List<CustomerAddressInfo> addressList;

    // 客户工作信息列表
    private List<CustomerWorkInfo> workList;

    /**
     * 客户学历信息
     */
    private CustomerEducationInfo customerEducationInfo;

    // 客户资产：客户名下公司列表
    private List<CustomerCompanyInfo> comanyList;

    // 客户资产：客户房产列表
    private List<CustomerHouseInfo> houseList;

    // 客户资产：客户公积金列表
    private List<CustomerHousingFundInfo> houseingFoundList;

    // 客户资产：客户车辆列表
    private List<CustomerVehicleInfo> vehicleList;

    // 客户资产：客户保单列表
    private List<CustomerInsuranceInfo> insuranceList;

}
