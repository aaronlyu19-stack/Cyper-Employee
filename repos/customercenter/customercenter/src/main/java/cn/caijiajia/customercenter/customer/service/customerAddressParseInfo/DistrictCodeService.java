package cn.caijiajia.customercenter.customer.service.customerAddressParseInfo;

import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.customercenter.customer.po.AddressCode;
import cn.caijiajia.customercenter.customer.repository.DivisionCodeMappingRepo;
import cn.caijiajia.customeroperation.common.req.CommonAddressReq;
import cn.caijiajia.customeroperation.common.req.IdAddressReq;
import cn.caijiajia.customeroperation.common.resp.DistrictCodeResp;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;


/**
 * @author zhangnenghua
 * @date 2025/3/5 15:35
 * 省市区行政编码获取接口
 * 上游系统:personas、msxfdocking、creditcore、fundcore
 * 应用场景:lbs相关的资信在使用，用于兜底特征、通过地址入参获取当前地址的信息、中信授信取数、轻资产马消授信申请取数
 */
@Service
@Slf4j
public class DistrictCodeService {

    @Autowired
    private DistrictCodeCache addressCache;


    @Resource
    private DivisionCodeMappingRepo divisionCodeMappingRepo;

    /**
     * 根据身份证地址请求获取行政区划代码
     *
     * @param idAddressReq 包含身份证地址信息的请求对象
     * @return 行政区划代码响应对象
     * @throws CjjClientException 如果地址为空或解析异常
     */
    public DistrictCodeResp getIdAddressDivisionCode(IdAddressReq idAddressReq) {
        String idAddress = idAddressReq.getIdAddress();
        // 检查身份证地址是否为空，如果为空则抛出异常
        if (StringUtils.isBlank(idAddress)) {
            throw new CjjClientException(CodeEnum.ADDRESS_NOT_EMPTY.getCode(),
                    CodeEnum.ADDRESS_NOT_EMPTY.getDesc());
        }
        String provinceCode = null, cityCode = null, areaCode = null;
        String province = null, city = null, area = null;
        for (AddressCode addressCode : addressCache.getProvinceList()) {
            if (idAddress.startsWith(addressCode.getAddress())) {
                provinceCode = addressCode.getCode();
                province = addressCode.getAddress();
                break;
            }
        }

        if (StringUtils.isBlank(provinceCode)) {
            for (AddressCode addressCode : addressCache.getCityList()) {
                if (idAddress.contains(addressCode.getAddress())) {
                    cityCode = addressCode.getCode();
                    provinceCode = addressCode.getParentCode();
                    city = addressCode.getAddress();
                    province = Objects.requireNonNull(getProvinceByCode(provinceCode)).getAddress();
                    break;
                }
            }
            //province和city要么都空要么都不空
        } else {
            for (AddressCode addressCode : addressCache.getCityList()) {
                if (idAddress.contains(addressCode.getAddress()) && addressCode.getParentCode().equals(provinceCode)) {
                    cityCode = addressCode.getCode();
                    city = addressCode.getAddress();
                    break;
                }
            }
            //city可能为空
        }

        if (StringUtils.isBlank(cityCode)) {
            for (AddressCode addressCode : addressCache.getAreaList()) {
                if (idAddress.contains(addressCode.getAddress()) &&
                        (StringUtils.isBlank(provinceCode) || provinceCode.substring(0, 2).equals(addressCode.getParentCode().substring(0, 2)))) {
                    areaCode = addressCode.getCode();
                    cityCode = addressCode.getParentCode();
                    area = addressCode.getAddress();
                    city = Objects.requireNonNull(getCityByCode(cityCode)).getAddress();
                    break;
                }
            }
            //province可能为空
            //city和area要么都空要么都不空
        } else {
            for (AddressCode addressCode : addressCache.getAreaList()) {
                if (idAddress.contains(addressCode.getAddress()) && addressCode.getParentCode().equals(cityCode)) {
                    areaCode = addressCode.getCode();
                    area = addressCode.getAddress();
                    break;
                }
            }
            if (StringUtils.isBlank(areaCode)) {
                AddressCode areaAddressCode = getDefaultAreaCode(cityCode, idAddress);
                areaCode = areaAddressCode.getCode();
                area = areaAddressCode.getAddress();
            }
            //province可能空
            //area和city都不空
        }
        DistrictCodeResp resp;
        try {
            resp = checkCode(provinceCode, cityCode, areaCode, idAddress, province, city, area);
        } catch (CjjClientException e) {
            resp = getDivisionByIdNo(idAddressReq.getIdNo());
            if (resp == null) {
                throw e;
            }
        }
        return resp;
    }

    /**
     * 根据通用地址请求获取行政区划代码
     *
     * @param commonAddressReq 包含通用地址信息的请求对象
     * @return 行政区划代码响应对象
     * @throws CjjClientException 如果地址为空或解析异常
     */
    public DistrictCodeResp getAddressCode(CommonAddressReq commonAddressReq) {
        // 检查省、市、区信息是否都为空，如果都为空则抛出异常
        if (StringUtils.isBlank(commonAddressReq.getProvince()) &&
                StringUtils.isBlank(commonAddressReq.getCity()) &&
                StringUtils.isBlank(commonAddressReq.getArea())) {
            throw new CjjClientException(CodeEnum.ADDRESS_NOT_EMPTY.getCode(),
                    CodeEnum.ADDRESS_NOT_EMPTY.getDesc());
        }
        String provinceCode = null, cityCode = null, areaCode = null;
        String province = null, city = null, area = null;
        for (AddressCode addressCode : addressCache.getProvinceList()) {
            if (commonAddressReq.getProvince().contains(addressCode.getAddress())) {
                provinceCode = addressCode.getCode();
                province = addressCode.getAddress();
                break;
            }
        }
        if (StringUtils.isBlank(provinceCode)) {
            for (AddressCode addressCode : addressCache.getCityList()) {
                if (commonAddressReq.getCity().contains(addressCode.getAddress())) {
                    cityCode = addressCode.getCode();
                    provinceCode = addressCode.getParentCode();
                    city = addressCode.getAddress();
                    province = Objects.requireNonNull(getProvinceByCode(provinceCode)).getAddress();
                    break;
                }
            }
        } else {
            for (AddressCode addressCode : addressCache.getCityList()) {
                if (commonAddressReq.getCity().contains(addressCode.getAddress()) && addressCode.getParentCode().equals(provinceCode)) {
                    cityCode = addressCode.getCode();
                    city = addressCode.getAddress();
                    break;
                }
            }
        }

        if (StringUtils.isBlank(cityCode)) {
            for (AddressCode addressCode : addressCache.getAreaList()) {
                if (StringUtils.isNotBlank(commonAddressReq.getArea()) &&
                        commonAddressReq.getArea().contains(addressCode.getAddress()) &&
                        (StringUtils.isBlank(provinceCode) || provinceCode.substring(0, 2).equals(addressCode.getParentCode().substring(0, 2)))) {
                    areaCode = addressCode.getCode();
                    cityCode = addressCode.getParentCode();
                    area = addressCode.getAddress();
                    city = Objects.requireNonNull(getCityByCode(cityCode)).getAddress();
                    break;
                }
            }
        } else {
            for (AddressCode addressCode : addressCache.getAreaList()) {
                if (StringUtils.isNotBlank(commonAddressReq.getArea()) &&
                        commonAddressReq.getArea().contains(addressCode.getAddress()) &&
                        addressCode.getParentCode().equals(cityCode)) {
                    areaCode = addressCode.getCode();
                    area = addressCode.getAddress();
                    break;
                }
            }
            if (StringUtils.isBlank(areaCode)) {
                AddressCode areaAddressCode = getDefaultAreaCode(cityCode, commonAddressReq.getProvince() + commonAddressReq.getCity() + commonAddressReq.getArea());
                areaCode = areaAddressCode.getCode();
                area = areaAddressCode.getAddress();
            }
        }

        return checkCode(provinceCode, cityCode, areaCode, commonAddressReq.getProvince() + commonAddressReq.getCity() + commonAddressReq.getArea(),
                province, city, area);
    }

    /**
     * 获取默认的区县编码
     *
     * @param cityCode 城市编码
     * @param address  地址信息
     * @return 默认的区县编码对象
     * @throws CjjClientException 如果找不到对应的区县信息
     */
    public AddressCode getDefaultAreaCode(String cityCode, String address) {
        Hints<AddressCode> hints = new Hints<>();
        hints.addSort("code", Direction.ASC);
        List<AddressCode> addressCodeList = divisionCodeMappingRepo.getAddressCodeList(AddressCode.builder()
                .parentCode(cityCode)
                .build(), hints);
        if (CollectionUtils.isNotEmpty(addressCodeList)) {
            return addressCodeList.get(0);
        } else {
            throw new CjjClientException(CodeEnum.AREA_NOT_EXIST.getCode(), CodeEnum.AREA_NOT_EXIST.getDesc(), address);
        }
    }

    /**
     * 根据身份证号获取行政区划信息
     *
     * @param idNo 身份证号
     * @return 行政区划代码响应对象
     */
    public DistrictCodeResp getDivisionByIdNo(String idNo) {
        if (StringUtils.isNotBlank(idNo)) {
            AddressCode areaCode = null;
            AddressCode cityCode = null;
            AddressCode provinceCode = null;
            String idAreaCode = idNo.substring(0, 6);
            //get area
            for (AddressCode areaItem : addressCache.getAreaList()) {
                if (areaItem.getCode().equals(idAreaCode)) {
                    areaCode = areaItem;
                    //get city
                    for (AddressCode cityItem : addressCache.getCityList()) {
                        if (cityItem.getCode().equals(areaCode.getParentCode())) {
                            cityCode = cityItem;
                            //get province
                            for (AddressCode provinceItem : addressCache.getProvinceList()) {
                                if (provinceItem.getCode().equals(cityItem.getParentCode())) {
                                    provinceCode = provinceItem;
                                    break;
                                }
                            }
                            break;
                        }
                    }
                    break;
                }
            }
            if (areaCode == null || cityCode == null || provinceCode == null) {
                return null;
            } else {
                return DistrictCodeResp.builder()
                        .area(areaCode.getAddress())
                        .areaCode(areaCode.getCode())
                        .cityCode(cityCode.getCode())
                        .city(cityCode.getAddress())
                        .province(provinceCode.getAddress())
                        .provinceCode(provinceCode.getCode())
                        .build();
            }
        } else {
            return null;
        }
    }

    private AddressCode getProvinceByCode(String code) {
        for (AddressCode addressCode : addressCache.getProvinceList()) {
            if (addressCode.getCode().equals(code)) {
                return addressCode;
            }
        }
        return null;
    }

    private AddressCode getCityByCode(String code) {
        for (AddressCode addressCode : addressCache.getCityList()) {
            if (addressCode.getCode().equals(code)) {
                return addressCode;
            }
        }
        return null;
    }

    /**
     * 检查并返回有效的地区编码信息
     * 此方法主要用于验证和处理给定的省、市、区编码是否有效和一致如果给定的编码不完整或不一致，
     * 方法将尝试根据已提供的信息进行修正如果无法修正，将抛出异常
     *
     * @param provinceCode 省份编码
     * @param cityCode 城市编码
     * @param areaCode 地区编码
     * @param address 完整地址字符串，用于错误信息中
     * @param province 省份名称
     * @param city 城市名称
     * @param area 地区名称
     * @return 返回一个包含有效地区编码信息的DivisionCodeResp对象
     * @throws CjjClientException 如果地区编码信息无效或不一致且无法修正，抛出此异常
     */
    public DistrictCodeResp checkCode(String provinceCode, String cityCode, String areaCode, String address,
                                      String province, String city, String area) {
        if (StringUtils.isBlank(areaCode) && StringUtils.isBlank(cityCode)) {
            throw new CjjClientException(CodeEnum.CITY_AREA_NOT_EXIST.getCode(), CodeEnum.CITY_AREA_NOT_EXIST.getDesc(), address);
        } else {
            AddressCode cityAddressCode = null;
            for (AddressCode addressCode : addressCache.getCityList()) {
                if (addressCode.getCode().equals(cityCode)) {
                    cityAddressCode = addressCode;
                    break;
                }
            }
            //这里city不会为空
            if (StringUtils.isBlank(provinceCode) ) {
                if (cityAddressCode != null) {
                    provinceCode = cityAddressCode.getParentCode();
                }
                province = Objects.requireNonNull(getProvinceByCode(provinceCode)).getAddress();
            } else {
                if (cityAddressCode != null && !provinceCode.equals(cityAddressCode.getParentCode())) {
                    provinceCode = cityAddressCode.getParentCode();
                    province = Objects.requireNonNull(getProvinceByCode(provinceCode)).getAddress();
                }
            }
        }
        DistrictCodeResp resp = DistrictCodeResp.builder()
                .provinceCode(provinceCode)
                .cityCode(cityCode)
                .areaCode(areaCode)
                .province(province)
                .city(city)
                .area(area)
                .build();
        if (provinceCode.substring(0, 2).equals(cityCode.substring(0, 2)) &&
                cityCode.substring(0, 2).equals(areaCode.substring(0, 2)) &&
                provinceCode.substring(0, 2).equals(areaCode.substring(0, 2))) {
            return resp;
        } else {
            throw new CjjClientException(CodeEnum.DIVISION_CODE_NOT_MATCH.getCode(), CodeEnum.DIVISION_CODE_NOT_MATCH.getDesc(),
                    address + JSONObject.toJSONString(resp));
        }
    }
}
