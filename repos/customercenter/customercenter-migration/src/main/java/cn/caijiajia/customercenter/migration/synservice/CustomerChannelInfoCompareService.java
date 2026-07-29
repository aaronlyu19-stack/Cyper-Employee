package cn.caijiajia.customercenter.migration.synservice;

import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.enums.MobileTypeEnum;
import cn.caijiajia.customercenter.customer.po.*;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyChannelInfo;
import cn.caijiajia.customercenter.migration.personas.po.UserOccupationInfoBo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 客户信息比对服务
 *
 * @author 付晓飞
 * @date 2024/9/3 下午4:52
 */
@Component
public class CustomerChannelInfoCompareService {

    @Resource
    private CommonConfigs commonConfigs;

    /**
     * 比对渠道信息
     * @param applyChannelInfo  渠道申请数据
     * @param thirdApplyInfo    第三方数据
     * @param channelInfo   客户中心渠道信息
     */
    public void compareChannelInfo(UserApplyChannelInfo applyChannelInfo,
                                   UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo,
                                   CustomerChannelInfo channelInfo) {
        if (channelInfo == null) {
            throw IDataSynHandle.CompareException.of("渠道比对失败:uid:" + applyChannelInfo.getUid() + "，客户中心渠道信息为空");
        }
        StringBuilder notEqualsChannelInfo = new StringBuilder();
        // 渠道信息和申请信息比对
        if (StringUtils.isNotBlank(applyChannelInfo.getProvince()) && !StringUtils.equals(applyChannelInfo.getProvince(), channelInfo.getProvince())) {
            notEqualsChannelInfo.append("province,");
        }
        if (StringUtils.isNotBlank(applyChannelInfo.getCity()) && !StringUtils.equals(applyChannelInfo.getCity(), channelInfo.getCity())) {
            notEqualsChannelInfo.append("city,");
        }
        if (StringUtils.isNotBlank(applyChannelInfo.getCountryTown()) && !StringUtils.equals(applyChannelInfo.getCountryTown(), channelInfo.getCountryTown())) {
            notEqualsChannelInfo.append("countryTown,");
        }
        if (StringUtils.isNotBlank(applyChannelInfo.getMeridian()) && !StringUtils.equals(applyChannelInfo.getMeridian(), channelInfo.getLongitude())) {
            notEqualsChannelInfo.append("meridian,");
        }
        if (StringUtils.isNotBlank(applyChannelInfo.getParallel()) && !StringUtils.equals(applyChannelInfo.getParallel(), channelInfo.getLatitude())) {
            notEqualsChannelInfo.append("parallel,");
        }
        if (StringUtils.isNotBlank(applyChannelInfo.getAddress()) && !StringUtils.equals(applyChannelInfo.getAddress(), channelInfo.getDetailAddress())) {
            notEqualsChannelInfo.append("detailAddress,");
        }
        String marriage = applyChannelInfo.getMarriage();
        String email = applyChannelInfo.getEmail();
        Integer incomeLowerLimit = getIncome(applyChannelInfo.getIncome());
        Integer incomeUpperLimit = incomeLowerLimit;
        UserApplyInfoParse.ThirdApplyInfoBo thirdApplyChannelInfo = UserApplyInfoParse.parseThirdApplyInfo(applyChannelInfo.getThirdApplyInfo());
        if (StringUtils.isNotBlank(thirdApplyChannelInfo.getMarriage())) {
            marriage = thirdApplyChannelInfo.getMarriage();
        }
        if (StringUtils.isNotBlank(thirdApplyChannelInfo.getEmail())) {
            email = thirdApplyChannelInfo.getEmail();
        }
        if (thirdApplyChannelInfo.getIncomeMaxLimit() != null) {
            incomeUpperLimit = thirdApplyChannelInfo.getIncomeMaxLimit();
        }
        if (thirdApplyChannelInfo.getIncomeMinLimit() != null) {
            incomeLowerLimit = thirdApplyChannelInfo.getIncomeMinLimit();
        }
        if (!StringUtils.equals(marriage, channelInfo.getMarriage())) {
            notEqualsChannelInfo.append("marriage,");
        }
        if (!StringUtils.equals(email, channelInfo.getEmail())) {
            notEqualsChannelInfo.append("email,");
        }
        if (incomeLowerLimit != null && !incomeLowerLimit.equals(channelInfo.getIncomeLowerLimit())) {
            notEqualsChannelInfo.append("incomeLowerLimit,");
        } else if (incomeLowerLimit == null && channelInfo.getIncomeLowerLimit() != null) {
            notEqualsChannelInfo.append("incomeLowerLimit,");
        }
        if (incomeUpperLimit != null && !incomeUpperLimit.equals(channelInfo.getIncomeUpperLimit())) {
            notEqualsChannelInfo.append("incomeUpperLimit,");
        } else if (incomeUpperLimit == null && channelInfo.getIncomeUpperLimit() != null) {
            notEqualsChannelInfo.append("incomeUpperLimit,");
        }
        if (notEqualsChannelInfo.length() > 0) {
            throw IDataSynHandle.CompareException.of("渠道比对失败:uid:" + applyChannelInfo.getUid() + "，渠道:" + channelInfo.getChannel() + ",不匹配渠道信息:" + notEqualsChannelInfo);
        }
    }

    /**
     * 比对地址信息
     *
     * @param userApplyChannelInfo 用户申请信息
     * @param thirdApplyInfo       第三方信息解析后数据
     * @param customerAddressInfos 客户中心地址列表
     */
    public void compareAddressInfo(UserApplyChannelInfo userApplyChannelInfo,
                                   UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo,
                                   List<CustomerAddressInfo> customerAddressInfos) {
        StringBuilder notEqualsAddressType = new StringBuilder();
        List<CustomerAddressInfo> addresses = parseAddresses(userApplyChannelInfo, thirdApplyInfo);
        if (CollectionUtils.isEmpty(addresses)) {
            return;
        }
        Map<String, List<CustomerAddressInfo>> customerAddressMap = customerAddressInfos.stream().collect(Collectors.groupingBy(CustomerAddressInfo::getAddressType));
        boolean b = addresses.stream().allMatch(address -> {
            if (customerAddressMap.containsKey(address.getAddressType())) {
                boolean anyMatch = customerAddressMap.get(address.getAddressType()).stream().anyMatch(x -> StringUtils.equals(address.getAddress(), x.getAddress()));
                if (anyMatch) {
                    return true;
                }
            }
            notEqualsAddressType.append(address.getAddressType() + ",");
            return false;
        });
        if (!b) {
            throw IDataSynHandle.CompareException.of("地址比对失败:uid:" + userApplyChannelInfo.getUid() + "，渠道:" + userApplyChannelInfo.getChannel() + ",不匹配地址类型:" + notEqualsAddressType);
        }
    }

    /**
     * 比对学历信息
     *
     * @param userApplyChannelInfo 用户申请信息
     * @param educationInfos       客户中心学历信息列表
     */
    public void compareEducationInfo(UserApplyChannelInfo userApplyChannelInfo, List<CustomerEducationInfo> educationInfos) {
        String academic = userApplyChannelInfo.getAcademic();
        if (StringUtils.isNotBlank(academic)) {
            if (educationInfos.stream().noneMatch(educationInfo -> StringUtils.equals(educationInfo.getAcademic(), academic))) {
                throw IDataSynHandle.CompareException.of("学历比对失败:uid:" + userApplyChannelInfo.getUid() + "，渠道:" + userApplyChannelInfo.getChannel() + ",不匹配学历:" + academic);
            }
        }
    }

    /**
     * 比对手机信息
     *
     * @param userApplyChannelInfo 用户申请信息
     * @param mobileInfos          客户中心手机信息列表
     */
    public void compareMobileInfo(UserApplyChannelInfo userApplyChannelInfo, List<CustomerMobileInfo> mobileInfos) {
        String mobile = userApplyChannelInfo.getMobile();
        String auditMobile = userApplyChannelInfo.getAuditMobile();
        if (StringUtils.isNotBlank(mobile)) {
            if (mobileInfos.stream().noneMatch(mobileInfo ->
                    StringUtils.equals(mobileInfo.getMobile(), mobile) && StringUtils.equals(mobileInfo.getMobileType(), MobileTypeEnum.REIGSTER.getDesc()))) {
                throw IDataSynHandle.CompareException.of("注册手机号比对失败:uid:" + userApplyChannelInfo.getUid() + "，渠道:" + userApplyChannelInfo.getChannel() + ",不匹配手机号:" + mobile);
            }
        }
        if (StringUtils.isNotBlank(auditMobile)) {
            if (mobileInfos.stream().noneMatch(mobileInfo ->
                    StringUtils.equals(mobileInfo.getMobile(), auditMobile) && StringUtils.equals(mobileInfo.getMobileType(), MobileTypeEnum.AUDIT.getDesc()))) {
                throw IDataSynHandle.CompareException.of("审核手机号比对失败:uid:" + userApplyChannelInfo.getUid() + "，渠道:" + userApplyChannelInfo.getChannel() + ",不匹配手机号:" + auditMobile);
            }
        }
    }

    /**
     * 比较联系人信息，如果联系人信息不存在，则抛出异常。
     *
     * @param userApplyChannelInfo 用户申请信息对象。
     * @param contactInfos         联系人信息列表。
     */
    public void compareContactInfo(UserApplyChannelInfo userApplyChannelInfo, List<CustomerContactInfo> contactInfos) {
        boolean anyMatch;
        if (StringUtils.isNotBlank(userApplyChannelInfo.getCloseMobile())) {
            anyMatch = contactInfos.stream().anyMatch(contactInfo -> StringUtils.equals(contactInfo.getContactMobile(), userApplyChannelInfo.getCloseMobile())
                    && StringUtils.equals(contactInfo.getContactName(), userApplyChannelInfo.getCloseName()));
            if (!anyMatch) {
                throw IDataSynHandle.CompareException.of("亲密联系人比对失败:uid:" + userApplyChannelInfo.getUid() + "，渠道:" + userApplyChannelInfo.getChannel() + ",不匹配联系人信息:" + userApplyChannelInfo.getCloseMobile() + "," + userApplyChannelInfo.getCloseName());
            }
        }
        if (StringUtils.isNotBlank(userApplyChannelInfo.getCommonMobile())) {
            anyMatch = contactInfos.stream().anyMatch(contactInfo -> StringUtils.equals(contactInfo.getContactMobile(), userApplyChannelInfo.getCommonMobile())
                    && StringUtils.equals(contactInfo.getContactName(), userApplyChannelInfo.getCommonName()));
            if (!anyMatch) {
                throw IDataSynHandle.CompareException.of("一般联系人比对失败:uid:" + userApplyChannelInfo.getUid() + "，渠道:" + userApplyChannelInfo.getChannel() + ",不匹配联系人信息:" + userApplyChannelInfo.getCommonMobile() + "," + userApplyChannelInfo.getCommonName());
            }
        }
    }

    private Integer getIncome(Long income) {
        if (income == null) {
            return null;
        }
        return income > Integer.MAX_VALUE ? Integer.MAX_VALUE : income.intValue();
    }

    /**
     * 处理用户申请信息中的地址数据，将地址信息转换为CustomerAddressInfo对象并保存。
     *
     * @param applyInfo 用户申请信息，包含地址相关字段。
     */
    private List<CustomerAddressInfo> parseAddresses(UserApplyChannelInfo applyInfo,
                                                     UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo) {
        List<CustomerAddressInfo> addressInfos = new ArrayList<>(4);
        // 进件地址
        String address = applyInfo.getAddress();
        if (StringUtils.isNotBlank(address)) {
            // 进件地址
            String desc = CustomerAddressType.APPLY_LBS_ADDRESS.getDesc();
            CustomerAddressInfo applyAddress = CustomerAddressInfo.builder()
                    .addressType(desc)
                    .address(StringUtils.replace(address, "/", ""))
                    .city(applyInfo.getCity())
                    .countryTown(applyInfo.getCountryTown())
                    .province(applyInfo.getProvince())
                    .latitude(applyInfo.getParallel())
                    .longitude(applyInfo.getMeridian())
                    .createdAt(applyInfo.getCreatedAt())
                    .updatedAt(applyInfo.getUpdatedAt())
                    .build();
            addressInfos.add(applyAddress);
        }
        // 户籍地址
        String identAddress = applyInfo.getIdentAddress();
        if (StringUtils.isNotBlank(identAddress)) {
            String desc = CustomerAddressType.HOUSEHOLD_ADDRESS.getDesc();
            CustomerAddressInfo addressInfo = CustomerAddressInfo.builder()
                    .addressType(desc)
                    .address(StringUtils.replace(identAddress, "/", ""))
                    .createdAt(applyInfo.getCreatedAt())
                    .updatedAt(applyInfo.getUpdatedAt())
                    .build();
            addressInfos.add(addressInfo);
        }
        // 工作地址
        String residence = applyInfo.getResidence();
        if (StringUtils.isNotBlank(residence)) {
            String desc = CustomerAddressType.LEND_RESIDENCE_ADDRESS.getDesc();
            CustomerAddressInfo residenceAddress = CustomerAddressInfo.builder()
                    .addressType(desc)
                    .address(StringUtils.replace(residence, "/", ""))
                    .createdAt(applyInfo.getCreatedAt())
                    .updatedAt(applyInfo.getUpdatedAt()).build();
            addressInfos.add(residenceAddress);
        }
        // 居住地址
        String residentialAddress = applyInfo.getResidentialAddress();
        String residentialDetailAddress = applyInfo.getResidentialDetailAddress();
        if (StringUtils.isNotBlank(residentialAddress) || StringUtils.isNotBlank(residentialDetailAddress)) {
            String desc = CustomerAddressType.RESIDENCE_ADDRESS.getDesc();
            String addressResidential = StringUtils.isNotBlank(residentialDetailAddress) ? residentialDetailAddress : residentialAddress;
            CustomerAddressInfo householdAddress = CustomerAddressInfo.builder()
                    .addressType(desc)
                    .address(StringUtils.replace(addressResidential, "/", ""))
                    .createdAt(applyInfo.getCreatedAt())
                    .updatedAt(applyInfo.getCreatedAt()).build();
            addressInfos.add(householdAddress);
        }

        // 居住地址
        String thirdAddress = thirdApplyInfo.getAddress();
        String thirdDetailAddress = thirdApplyInfo.getDetailAddress();
        if (StringUtils.isNotBlank(thirdAddress) || StringUtils.isNotBlank(thirdDetailAddress)) {
            if (!StringUtils.equals(thirdDetailAddress, residentialDetailAddress)) {
                String desc = CustomerAddressType.RESIDENCE_ADDRESS.getDesc();
                String addressThird = StringUtils.isNotBlank(thirdDetailAddress) ? thirdDetailAddress : thirdAddress;
                CustomerAddressInfo householdAddress = CustomerAddressInfo.builder()
                        .addressType(desc)
                        .address(StringUtils.replace(addressThird, "/", ""))
                        .createdAt(applyInfo.getUpdatedAt())
                        .updatedAt(applyInfo.getUpdatedAt()).build();
                addressInfos.add(householdAddress);
            }
        }
        return addressInfos;
    }

    /**
     * 比较工作信息，如果客户中心工作信息为空，则抛出比对异常。
     *
     * @param occupationInfo 工作信息对象，包含工作信息字段。
     * @param mainInfo       客户信息对象，包含工作信息字段。
     */
    public void compareJobInfo(UserOccupationInfoBo occupationInfo, CustomerMainInfo mainInfo) {
        if (occupationInfo == null && StringUtils.isNotBlank(mainInfo.getProfessionCode())) {
            throw IDataSynHandle.CompareException.of("职业信息比对失败:uid:" + mainInfo.getUid() + "，客户中心职业信息不为空");
        }
        if (occupationInfo != null && !StringUtils.equals(mainInfo.getProfessionCode(), occupationInfo.getOccupationDesc())) {
            throw IDataSynHandle.CompareException.of("职业信息比对失败:uid:" + mainInfo.getUid() + "，客户中心职业信息与进件信息不一致");
        }
    }
}
