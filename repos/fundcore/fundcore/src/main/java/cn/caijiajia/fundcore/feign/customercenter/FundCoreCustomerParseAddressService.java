package cn.caijiajia.fundcore.feign.customercenter;

import cn.caijiajia.customercenter.base.req.address.CustomerParseAddressInfoReq;
import cn.caijiajia.customercenter.base.resp.address.CustomerParseAddressInfoResp;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.feignclient.CustomerParseAddressInfoFeignClient;
import cn.caijiajia.customercenter.feignclient.DistrictCodeFeignClient;
import cn.caijiajia.customeroperation.common.resp.DistrictCodeResp;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerDistrictCodeBo;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerParseAddressInfoBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.sunline.common.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author 黄士民
 * @date 2025/11/5 14:58
 */
@Slf4j
@Service
public class FundCoreCustomerParseAddressService {

    @Autowired
    private CustomerParseAddressInfoFeignClient customerParseAddressInfoFeignClient;

    @Autowired
    private DistrictCodeFeignClient districtCodeFeignClient;

    @Autowired
    private FundCoreCustomerInfoService fundCoreCustomerInfoService;

    /**
     * 获取客户地址信息
     * @param uid 用户ID
     * @param parseType 解析类型
     * @return 客户地址信息
     */
    public CustomerParseAddressInfoBo getParseAddressInfo(String uid, String parseType) {
        // 先通过旧接口获取用户信息和parseValue
        UserApplyInfoResp userInfo = fundCoreCustomerInfoService.getUserApplyInfoByUid(uid);
        String parseValue = getParseValueByType(userInfo, parseType);

        if (StringUtils.isEmpty(parseValue)) {
            return null;
        }

        return getCustomerParseAddressInfo(Integer.parseInt(parseType), parseValue);
    }

    /**
     * 获取客户地址信息
     * @param parseType 解析类型
     * 1 - 身份证所在地
     * 2 - 身份证ocr地址
     * 3 - LBS地址
     * 4 - 手机号码归属地编码
     * 8 - 公司名称
     *
     * @param parseValue 解析值
     * @return 客户地址信息
     */
    public CustomerParseAddressInfoBo getCustomerParseAddressInfo(Integer parseType, String parseValue) {
        CustomerParseAddressInfoReq req = new CustomerParseAddressInfoReq();
        req.setParseType(parseType);
        req.setParseValue(parseValue);
        ResponseData<CustomerParseAddressInfoResp> customerParseAddressInfoRespResponseData = customerParseAddressInfoFeignClient.parseAddressInfo(req);
        if (customerParseAddressInfoRespResponseData.isSuccess()) {
            CustomerParseAddressInfoResp customerParseAddressInfoResp = customerParseAddressInfoRespResponseData.getData();
            CustomerParseAddressInfoBo customerParseAddressInfoBo = new CustomerParseAddressInfoBo();
            BeanUtils.copyProperties(customerParseAddressInfoResp, customerParseAddressInfoBo);
            return customerParseAddressInfoBo;
        }
        return null;
    }

    public CustomerDistrictCodeBo getIdAddressCode(String address, String idNo) {
        ResponseData<DistrictCodeResp> idAddressCode = districtCodeFeignClient.getIdAddressCode(address, null);
        if (idAddressCode.isSuccess()) {
            DistrictCodeResp data = idAddressCode.getData();
            CustomerDistrictCodeBo customerDistrictCodeBo = new CustomerDistrictCodeBo();
            BeanUtils.copyProperties(data, customerDistrictCodeBo);
            return customerDistrictCodeBo;
        }
        return null;
    }

    /**
     * 根据parseType获取对应的parseValue
     *
     * @param userInfo 用户信息
     * @param parseType 解析类型
     * @return parseValue
     */
    private String getParseValueByType(UserApplyInfoResp userInfo, String parseType) {
        String parseValue;
        switch (parseType) {
            case "1":
                parseValue = userInfo.getIdentificationNo();
                break;
            case "2":
                parseValue = userInfo.getIdentAddress();
                break;
            case "3":
                if (StringUtils.isNotEmpty(userInfo.getAddress()) && StringUtils.isNotEmpty(userInfo.getProvince()) && StringUtils.isNotEmpty(userInfo.getCity()) &&
                        !userInfo.getAddress().contains(userInfo.getProvince().replace("省", "")) &&
                        !userInfo.getAddress().contains(userInfo.getCity())
                ) {
                    //address值不全的时候防止取不到code,拼接地址全路径
                    parseValue = userInfo.getProvince() + userInfo.getCity() + userInfo.getCountryTown() + userInfo.getAddress();
                } else {
                    if (StringUtils.isEmpty(userInfo.getAddress())) {
                        parseValue = userInfo.getProvince() + userInfo.getCity();
                    } else {
                        parseValue = userInfo.getAddress();
                    }
                }
                break;
            case "4":
                parseValue = userInfo.getMobile();
                break;
            case "8":
                parseValue = userInfo.getCompanyName();
                break;
            default:
                parseValue = userInfo.getIdentAddress();
        }
        return parseValue;
    }
}
