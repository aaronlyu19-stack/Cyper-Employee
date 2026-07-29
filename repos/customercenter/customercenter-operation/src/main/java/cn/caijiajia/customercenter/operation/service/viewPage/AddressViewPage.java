package cn.caijiajia.customercenter.operation.service.viewPage;

import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.customer.po.CustomerAddressInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerAddressInfoRepo;
import cn.caijiajia.customercenter.operation.service.maskRule.DataMaskUtils;
import cn.caijiajia.customeroperation.common.enums.ViewTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerMainInfoViewResp;
import cn.caijiajia.customeroperation.common.resp.view.CustomerAddressViewVo;
import cn.hutool.core.bean.BeanUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 功能描述:地址信息视图页面
 * 展示客户的地址详细信息
 *
 * @author 刘豪
 * @date 2024/12/01
 */
@Slf4j
@Component
public class AddressViewPage extends AbstractCustomerViewPage {

    @Resource
    private CustomerAddressInfoRepo customerAddressInfoRepo;

    @Override
    public void buildViewData(CustomerMainInfoViewResp viewInfo, CustomerInfoDto customerInfoDto) {
        if (!isValidBasicInfo(customerInfoDto)) {
            return;
        }

        List<CustomerAddressInfo> addressList = customerAddressInfoRepo.findAll(customerInfoDto.getUid(), null);
        if (addressList == null || addressList.isEmpty()) {
            return;
        }

        List<CustomerAddressViewVo> addressViewList = addressList.stream()
                .map(this::buildAddressViewVo)
                .collect(Collectors.toList());

        viewInfo.setAddressInfo(addressViewList);

    }

    /**
     * 构建地址视图对象
     *
     * @param addressInfo 地址信息
     * @return 地址视图VO
     */
    private CustomerAddressViewVo buildAddressViewVo(CustomerAddressInfo addressInfo) {
        CustomerAddressViewVo viewVo = BeanUtil.copyProperties(addressInfo, CustomerAddressViewVo.class);

        // 地址脱敏
        viewVo.setAddress(DataMaskUtils.maskAddress(addressInfo.getAddress()));

        // 地址类型转换为中文描述
        viewVo.setAddressType(getAddressTypeDesc(addressInfo.getAddressType()));

        return viewVo;
    }

    /**
     * 获取地址类型的中文描述
     *
     * @param addressType 地址类型枚举名称
     * @return 地址类型中文描述
     */
    private String getAddressTypeDesc(String addressType) {
        if (addressType == null) {
            return "";
        }

        try {
            CustomerAddressType type = CustomerAddressType.valueOf(addressType);
            return type.getDesc();
        } catch (IllegalArgumentException e) {
            log.warn("未知的地址类型: {}", addressType);
            return addressType;
        }
    }

    @Override
    public String getViewType() {
        return ViewTypeEnum.ADDRESS.getCode();
    }

}
