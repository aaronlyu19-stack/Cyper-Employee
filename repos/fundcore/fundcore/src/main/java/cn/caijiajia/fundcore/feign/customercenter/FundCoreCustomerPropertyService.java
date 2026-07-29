package cn.caijiajia.fundcore.feign.customercenter;

import cn.caijiajia.customercenter.base.enums.PropertyEnum;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerCompanyDto;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerPropertyDto;
import cn.caijiajia.customercenter.feignclient.CustomerPropertyFeignClient;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCompanyInfoBo;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.Optional;

/**
 * 获取客户属性信息服务
 *
 * @author 黄士民
 * @date 2025/11/4 20:13
 */
@Slf4j
@Service
public class FundCoreCustomerPropertyService {


    @Autowired
    private CustomerPropertyFeignClient customerPropertyFeignClient;

    /**
     * 获取客户公司信息
     * 需要按照更新时间，倒叙拿最新的一条记录信息
     *
     * r_personas_r_xinlianCompanyInfo_API
     * r_personas_r_industryCode
     *
     * 返回样例
     * 体系化取数返回:["r_personas_r_xinlianCompanyInfo_API"],参数:{"r_personas_r_xinlianCompanyInfo_API":{"cost":9,"featurehubDataEmptyFlag":false,
     * "platform":"MAGIC","result":{"esDate":"2019-03-20 00:00:00","creditCode":"91610481MA6XUN2K01","entName":"兴平市绿润环保设备有限公司",
     * "openTo":"9999-12-12 00:00:00","reqEntName":"兴平市绿润环保设备有限公司","entStatus":"在营（开业）","entNameOcr":"兴平市绿润环保设备有限公司",
     * "reqCreditCode":"91610481MA6XUN2K01","frName":"豆高飞","industryCode":"419","creditCodeOcr":"91610481MA6XUN2K01"},"resultCode":20000,
     * "success":true,"successInclude21000":true}}
     *
     * @param uid 用户ID
     * @return 客户公司信息
     */
    public CustomerCompanyInfoBo getCustomerCompanyInfo(String uid) {
        ResponseData<CustomerPropertyDto> customerPropertyDtoResponseData = customerPropertyFeignClient.queryPropertyInfo(uid, null, null, Collections.singletonList(PropertyEnum.COMPANY));
        CustomerCompanyDto customerCompanyDto = Optional.ofNullable(customerPropertyDtoResponseData)
                // 1. 校验响应是否成功
                .filter(ResponseData::isSuccess)
                // 2. 提取 data（防护 data 为 null）
                .map(ResponseData::getData)
                // 3. 提取公司列表（防护列表为 null/空）
                .map(CustomerPropertyDto::getCustomerCompanyDtos)
                .filter(CollectionUtils::isNotEmpty)
                // 4. 倒序排序（按 updatedAt 降序，null 排在最后）
                .flatMap(list -> list.stream()
                        .sorted(Comparator.comparing(
                                CustomerCompanyDto::getUpdatedAt,
                                Comparator.nullsLast(Comparator.reverseOrder())
                        ))
                        .findFirst()) // 倒序后第一个是最新记录
                // 5. 无符合条件的记录返回 null
                .orElse(null);
        CustomerCompanyInfoBo customerCompanyInfoBo = new CustomerCompanyInfoBo();
        if (customerCompanyDto == null) {
            return customerCompanyInfoBo;
        }
        customerCompanyInfoBo.setCreditCode(customerCompanyDto.getUnifiedSocialCreditCode());
        customerCompanyInfoBo.setEntName(customerCompanyDto.getCompanyName());
        customerCompanyInfoBo.setIndustryPhyCode(customerCompanyDto.getIndustry());
        customerCompanyInfoBo.setReqEntName(customerCompanyDto.getCompanyName());
        customerCompanyInfoBo.setEntNameOcr(customerCompanyDto.getCompanyName());
        customerCompanyInfoBo.setEntStatus(customerCompanyDto.getRegisterStatus());
        customerCompanyInfoBo.setReqCreditCode(customerCompanyDto.getUnifiedSocialCreditCode());
        customerCompanyInfoBo.setFrName(customerCompanyDto.getLegalName());
        customerCompanyInfoBo.setIndustryCode(customerCompanyDto.getIndustryCode());
        customerCompanyInfoBo.setCreditCodeOcr(customerCompanyDto.getUnifiedSocialCreditCode());
        Optional.ofNullable(customerCompanyDto.getEstablishDate()).ifPresent(esDate -> customerCompanyInfoBo.setEsDate(DateUtils.dateToString(esDate, DateStyle.YYYY_MM_DD_HH_MM_SS)));
        Optional.ofNullable(customerCompanyDto.getExpireDate()).ifPresent(openTo -> customerCompanyInfoBo.setOpenTo(DateUtils.dateToString(openTo, DateStyle.YYYY_MM_DD_HH_MM_SS)));
        return customerCompanyInfoBo;
    }
}
