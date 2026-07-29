package cn.caijiajia.customercenter.base.req.customer.property;

import cn.caijiajia.customercenter.base.req.BaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 客户资产信息
 *
 * @author 黄士民
 * @date 2024/5/23 17:38
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerPropertyInfoReq extends BaseReq {


    @ApiModelProperty("公司信息")
    private List<CustomerCompanyInfoForm> customerCompanyInfoList = new ArrayList<>();

    @ApiModelProperty("房产信息")
    private List<CustomerHouseInfoForm> customerHouseInfoList = new ArrayList<>();

    @ApiModelProperty("公积金信息")
    private List<CustomerHousingFundInfoForm> customerHousingFundInfoList = new ArrayList<>();


    @ApiModelProperty("保险信息")
    private List<CustomerInsuranceInfoForm> customerInsuranceInfoList = new ArrayList<>();


    @ApiModelProperty("车辆信息")
    private List<CustomerVehicleInfoForm> customerVehicleInfoList = new ArrayList<>();

}
