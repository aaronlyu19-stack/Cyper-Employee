package cn.caijiajia.customercenter.sdk;

import cn.caijiajia.customercenter.base.enums.PropertyEnum;
import cn.caijiajia.customercenter.base.req.customer.property.CustomerPropertyInfoReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerCompanyDto;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerPropertyDto;
import cn.caijiajia.customercenter.feignclient.CustomerPropertyFeignClient;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 客户资产服务双写接口
 *
 * @author 黄士民
 * @date 2024/7/25 16:00
 */
@Component
@Slf4j
public class CustomerPropertyFeignClientProxy {

    @Autowired
    private CustomerPropertyFeignClient customerPropertyFeignClient;

    /**
     * 获取企业信息
     *
     * @param uid 用户uid
     * @return 企业信息
     */
    public Map<String, Object> getCompanyInfo(String uid) {
        return queryCompanyInfoFromCC(uid);
    }

    /**
     * 从cc获取客户企业信息
     *
     * @param uid 用户uid
     * @return 企业信息
     */
    private Map<String, Object> queryCompanyInfoFromCC(String uid) {
        ResponseData<CustomerPropertyDto> customerCompanyInfoResult = customerPropertyFeignClient
                .queryPropertyInfo(uid, null, null, Lists.newArrayList(PropertyEnum.COMPANY));
        CustomerPropertyDto customerPropertyDto = ProxyHelper.analysisCcResp(customerCompanyInfoResult);
        if (Objects.isNull(customerPropertyDto)) {
            return Maps.newHashMap();
        }
        List<CustomerCompanyDto> customerCompanyDtos = customerPropertyDto.getCustomerCompanyDtos();
        if (CollectionUtils.isEmpty(customerCompanyDtos)) {
            return Maps.newHashMap();
        }
        CustomerCompanyDto customerCompanyDto = customerCompanyDtos.stream()
                .max(Comparator.comparing(CustomerCompanyDto::getCreatedAt)).get();
        return PersonasRespConvertUtil.convertCustomerCompany(customerCompanyDto);
    }


    /**
     * 保存客户公司服务
     *
     * @param customerPropertyInfoReq
     */
    public ResponseData<Boolean> saveCompanyPropertyInfo(CustomerPropertyInfoReq customerPropertyInfoReq) {
        return customerPropertyFeignClient.saveProperty(customerPropertyInfoReq);

    }

}
