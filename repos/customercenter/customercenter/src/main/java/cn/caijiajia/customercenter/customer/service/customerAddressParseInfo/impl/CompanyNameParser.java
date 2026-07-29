package cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.impl;

import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParseInfoBo;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.AbstractCustomerAddressParser;
import cn.caijiajia.customercenter.customer.service.district.AreaData;
import cn.caijiajia.customercenter.customer.service.district.City;
import cn.caijiajia.customercenter.customer.service.district.District;
import cn.caijiajia.customercenter.customer.service.district.Province;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * 根据公司的名称，解析省市区信息
 *
 * @author 黄士民
 * @date 2024/6/3 16:37
 */
@Service
public class CompanyNameParser extends AbstractCustomerAddressParser {

    /**
     * 前100无效公司名称
     */
    private static final Set<String> invalidCompanyNamesSets = new HashSet<>();

    static {
        String topOneHundredCompanyNames = "个人,个体,无,自由职业,个体户,没有,中国平安,美团外卖,个体经营," +
                "自由,富士康,美团,个体工商户,中国人寿,农民,顺丰速运,中国平安人寿保险股份有限公司,中通快递,工地," +
                "中国人寿保险股份有限公司,其他,中国人寿保险公司,自营,太平洋保险公司,韵达快递,务农,中国电信,富士康科技集团," +
                "饿了么,装修公司,建筑,申通快递,中国移动,中国平安保险公司,没有公司,装修,打工,百世快递,圆通快递,自由职业者,私营," +
                "平安保险公司,无业,泰康人寿,圆通速递,顺丰快递,中国平安保险股份有限公司,建筑公司,无公司,司机,中国平安人寿保险公司," +
                "个,货拉拉,餐饮,超市,德邦物流,农业,其它,碧桂园,中国邮政,中建三局,泰康人寿保险公司,学校,中国平安保险,退休,蓝思科技," +
                "微商,顺丰速运有限公司,中国联通,永辉超市,比亚迪,建筑工程,新华保险,华莱士,平安保险,中国建筑,京东物流,农民工,沙县小吃," +
                "自由工作,海底捞,京东,饭店,幼儿园,移动公司,天天快递,中建八局,中国体育彩票,滴滴,养殖,服装厂,滴滴出行,肯德基,苏宁易购,服装," +
                "个人企业,个人经营,滴滴公司,中国人民财产保险股份有限公司,顺丰";
        String[] companyNames = topOneHundredCompanyNames.split(",");
        invalidCompanyNamesSets.addAll(Arrays.asList(companyNames));
    }


    @Override
    protected CustomerParseAddressTypeEnum getSupportedParseType() {
        return CustomerParseAddressTypeEnum.COMPANY_NAME;
    }

    @Override
    protected String getParseValue(String uid) {
        return getCompanyName(uid);
    }

    @Override
    protected CustomerAddressParseInfoBo parseValue(String companyName) {
        CustomerAddressParseInfoBo result = initCustomerAddressParseResult(companyName);
        // Top 100无法解析公司名称撞库，直接返回即可
        if (invalidCompanyNamesSets.contains(companyName)) {
            return result;
        }

        // 第一步，按照开头解析，模糊匹配
        // 九江木业有限公司，重庆人人租科技有限公司，烟台恒黛商贸有限公司，广西中南铝业有限公司
        // 福建环宇工程安装有限责任公司，广东鼎龙实业集团有限公司，四川宏达创多科技有限公司
        AreaData areaData = districtAreaService.findAreaByCompanyName(companyName);
        // 判断属于哪个省份城市或县区
        if (Objects.nonNull(areaData)) {
            if (areaData instanceof District) {
                setProvinceCityDistrictCodeAndName(result, (District) areaData);
            } else if (areaData instanceof City) {
                setProvinceCityCodeAndName(result, (City) areaData);
            } else if (areaData instanceof Province) {
                setProvinceCodeAndName(result, (Province) areaData);
            }
        }

        // 第二步，尝试解析xx省xx市xx区
        CustomerAddressParseInfoBo parseResult = initCustomerAddressParseResult(companyName);
        String idAddress = replaceMunicipalityAndRegion(parseResult.getParseValue());
        matcherParseAddress(idAddress, parseResult);

        // 比较两次结果，采用解析程度最好的结果
        return optimizationResult(result, parseResult);
    }

    /**
     * 比较两次解析的结果
     *
     * @param result      是通过公司开头两个字符匹配地区
     * @param parseResult 是根据公司名称解析省市区
     * @return 返回解析程度最高的一个
     */
    private CustomerAddressParseInfoBo optimizationResult(CustomerAddressParseInfoBo result,
                                                          CustomerAddressParseInfoBo parseResult) {
        if (result.isParseSuccess() && parseResult.isParseSuccess()) {
            if (!StringUtils.hasText(result.getCityCode())) {
                result.setCityCode(parseResult.getCityCode());
                result.setCityName(parseResult.getCityName());
            }
            if (!StringUtils.hasText(result.getDistrictCode())) {
                result.setDistrictCode(parseResult.getDistrictCode());
                result.setDistrictName(parseResult.getDistrictName());
            }
        } else {
            if (parseResult.isParseSuccess()) {
                return parseResult;
            }
        }

        return result;
    }
}
