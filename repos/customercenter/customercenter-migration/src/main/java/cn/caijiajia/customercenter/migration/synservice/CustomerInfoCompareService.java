package cn.caijiajia.customercenter.migration.synservice;

import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.customercenter.base.aspect.ChannelConvertAspect;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.AcademicEnum;
import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.enums.CustomerStatusEnum;
import cn.caijiajia.customercenter.base.enums.MobileTypeEnum;
import cn.caijiajia.customercenter.base.util.DateStyle;
import cn.caijiajia.customercenter.base.util.DateUtil;
import cn.caijiajia.customercenter.customer.po.*;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyChannelInfo;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyInfo;
import cn.caijiajia.customercenter.migration.personas.po.UserOccupationInfoBo;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.customercenter.migration.compareservice.PersonasUserApplyInfoService.parseDate;

/**
 * 客户信息比对服务
 *
 * @author 付晓飞
 * @date 2024/9/3 下午4:52
 */
@Slf4j
@Component
public class CustomerInfoCompareService {

    @Resource
    private CommonConfigs commonConfigs;

    // 二十年
    private final static long twenty_years = 20L * 366 * 24 * 60 * 60 * 1000;

    /**
     * 其他字段比对
     */
    public void otherFieldsCompare(UserApplyInfoResp applyInfo, UserApplyInfoResp customerInfo, StringBuilder fieldsEqualsBuilder) {
        if (StringUtils.isNotBlank(applyInfo.getAcademic())
                && !StringUtils.equals(UserApplyInfoParse.parseAcademic(applyInfo.getAcademic()), customerInfo.getAcademic())) {
            // 学历比对
            String academic = UserApplyInfoParse.parseAcademic(applyInfo.getAcademic());
            AcademicEnum academicEnum = AcademicEnum.getByDesc(academic);
            AcademicEnum highestAcademic = AcademicEnum.getByDesc(customerInfo.getAcademic());
            // applyINFO 中的级别大于等于客户中心时 比对异常
            if (academicEnum.compareLevel(highestAcademic)) {
                fieldsEqualsBuilder.append("academic,");
            }
        }
        if (StringUtils.isNotBlank(applyInfo.getResidence())
                && !StringUtils.equals(applyInfo.getResidence(), customerInfo.getResidence())) {
            log.warn("uid:{},residence信息对比异常,apply:{},customer:{}", applyInfo.getUid(),
                    applyInfo.getResidence(), customerInfo.getResidence());
            fieldsEqualsBuilder.append("residence,");
        }
        if (StringUtils.isNotBlank(applyInfo.getResidentialAddress())
                && !StringUtils.equals(StringUtils.trim(applyInfo.getResidentialAddress()), StringUtils.trim(customerInfo.getResidentialAddress()))) {
            log.warn("uid:{},residentialAddress信息对比异常,apply:{},customer:{}", applyInfo.getUid(),
                    applyInfo.getResidentialAddress(), customerInfo.getResidentialAddress());
            fieldsEqualsBuilder.append("residentialAddress,");
        }
        if (StringUtils.isNotBlank(applyInfo.getResidentialDetailAddress())
                && !StringUtils.equals(StringUtils.trim(applyInfo.getResidentialDetailAddress()), StringUtils.trim(customerInfo.getResidentialDetailAddress()))) {
            log.warn("uid:{},residentialDetailAddress信息对比异常,apply:{},customer:{}", applyInfo.getUid(),
                    applyInfo.getResidentialDetailAddress(), customerInfo.getResidentialDetailAddress());
            fieldsEqualsBuilder.append("residentialDetailAddress,");
        }
        if (!StringUtils.equalsIgnoreCase(applyInfo.getIdentificationNo(), customerInfo.getIdentificationNo())) {
            fieldsEqualsBuilder.append("identificationNo,");
        }
        if (applyInfo.getBirthday() != null) {
            if (customerInfo.getBirthday() == null || !StringUtils.equals(DateUtil.dateFormat(applyInfo.getBirthday(), DateStyle.YYYY_MM_DD),
                    DateUtil.dateFormat(customerInfo.getBirthday(), DateStyle.YYYY_MM_DD))) {
                fieldsEqualsBuilder.append("birthday,");
            }
        }
        if (StringUtils.isNotBlank(applyInfo.getCardValidDate())
                && !(StringUtils.equals(applyInfo.getCardValidDate(), customerInfo.getCardValidDate())
                || StringUtils.equals(cardValidDateChange(applyInfo.getCardValidDate()), cardValidDateChange(customerInfo.getCardValidDate())))) {
            if (!StringUtils.equals(applyInfo.getCardValidDate(), "-")) {
                log.warn("uid:{},cardValidDate信息对比异常,apply:{},customer:{}", applyInfo.getUid(),
                        applyInfo.getCardValidDate(), customerInfo.getCardValidDate());
                fieldsEqualsBuilder.append("cardValidDate,");
            }
        }
        if (StringUtils.isNotBlank(applyInfo.getCardValidDateBegin())
                && !StringUtils.equals(applyInfo.getCardValidDateBegin(), customerInfo.getCardValidDateBegin())) {
            fieldsEqualsBuilder.append("cardValidDateBegin,");
        }
        if (StringUtils.isNotBlank(applyInfo.getCardValidDateEnd()) &&
                !(StringUtils.equals(applyInfo.getCardValidDateEnd(), customerInfo.getCardValidDateEnd())
                || StringUtils.equals(cardValidDateEndChange(applyInfo.getCardValidDateEnd()), cardValidDateEndChange(customerInfo.getCardValidDateEnd())))) {
            fieldsEqualsBuilder.append("cardValidDateEnd,");
        }
    }


    /**
     * 其他字段比对
     */
    public void otherFieldsCompareWarn(UserApplyInfoResp applyInfo, UserApplyInfoResp customerInfo, StringBuilder fieldsEqualsWarnBuilder) {
        if (StringUtils.isNotBlank(applyInfo.getParallel())
                && !StringUtils.equals(applyInfo.getParallel(), customerInfo.getParallel())) {
            fieldsEqualsWarnBuilder.append("parallel,");
        }
        if (StringUtils.isNotBlank(applyInfo.getMeridian())
                && !StringUtils.equals(applyInfo.getMeridian(), customerInfo.getMeridian())) {
            fieldsEqualsWarnBuilder.append("meridian,");
        }
        if (StringUtils.isNotBlank(applyInfo.getCity())
                && !StringUtils.equals(applyInfo.getCity(), customerInfo.getCity())) {
            fieldsEqualsWarnBuilder.append("city,");
        }
        if (StringUtils.isNotBlank(applyInfo.getProvince())
                && !StringUtils.equals(applyInfo.getProvince(), customerInfo.getProvince())) {
            fieldsEqualsWarnBuilder.append("province,");
        }
        if (StringUtils.isNotBlank(applyInfo.getCountryTown())
                && !StringUtils.equals(applyInfo.getCountryTown(), customerInfo.getCountryTown())) {
            fieldsEqualsWarnBuilder.append("countryTown,");
        }
        if (StringUtils.isNotBlank(applyInfo.getAddress())
                && !StringUtils.equals(StringUtils.trim(applyInfo.getAddress()), StringUtils.trim(customerInfo.getAddress()))) {
            log.warn("uid:{},address信息对比异常,apply:{},customer:{}", applyInfo.getUid(),
                    applyInfo.getAddress(), customerInfo.getAddress());
            fieldsEqualsWarnBuilder.append("address,");
        }
    }


    /**
     * 比对主表信息
     *
     * @param userApplyInfo 进件信息
     * @param mainInfo      主表信息
     */
    public void compareMainInfo(UserApplyInfo userApplyInfo,
                                UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo,
                                CustomerMainInfo mainInfo) {
        if (mainInfo == null) {
            throw IDataSynHandle.CompareException.of("主信息比对失败:uid:" + userApplyInfo.getUid() + "，客户中心主信息为空");
        }
        StringBuilder notEqualsFields = new StringBuilder();
        if (!StringUtils.equals(userApplyInfo.getName(), mainInfo.getName())) {
            notEqualsFields.append("name,");
        }
        if (!StringUtils.equalsIgnoreCase(userApplyInfo.getIdentificationNo(), mainInfo.getCertificateNo())) {
            notEqualsFields.append("identificationNo,");
        }
        if (!StringUtils.equals(userApplyInfo.getSex(), mainInfo.getGender())) {
            notEqualsFields.append("sex,");
        }
        if (!StringUtils.equals(userApplyInfo.getMobile(), mainInfo.getLatestMobile())) {
            notEqualsFields.append("mobile,");
        }
        if (!StringUtils.equals(userApplyInfo.getIssueGroup(), mainInfo.getIssueGroup())) {
            notEqualsFields.append("issueGroup,");
        }
        if (StringUtils.isNotBlank(userApplyInfo.getCardValidDateBegin())
                && !StringUtils.equals(userApplyInfo.getCardValidDateBegin(), mainInfo.getCertificateValidFrom())
                && !StringUtils.equals(userApplyInfo.getCardValidDateBegin(), parseDate(mainInfo.getCertificateValidFrom()))) {
            notEqualsFields.append("cardValidDateBegin,");
        }
        if (StringUtils.isNotBlank(userApplyInfo.getCardValidDateEnd())
                && !StringUtils.equals(cardValidDateEndChange(userApplyInfo.getCardValidDateEnd()), cardValidDateEndChange(parseDate(mainInfo.getCertificateValidTo())))) {
            notEqualsFields.append("cardValidDateEnd,");
        }
        if (StringUtils.isNotBlank(userApplyInfo.getAcademic())) {
            // 学历比对
            String academic = UserApplyInfoParse.parseAcademic(userApplyInfo.getAcademic());
            AcademicEnum academicEnum = AcademicEnum.getByDesc(academic);
            AcademicEnum highestAcademic = AcademicEnum.getByDesc(mainInfo.getHighestAcademic());
            // applyINFO 中的级别大于等于客户中心时 比对异常
            if (academicEnum.compareLevel(highestAcademic)) {
                notEqualsFields.append("academic,");
            }
        }
        if (!StringUtils.equals(userApplyInfo.getNation(), mainInfo.getNation())) {
            notEqualsFields.append("nation,");
        }
        if (userApplyInfo.getBirthday() != null) {
            if (!StringUtils.equals(DateUtil.dateFormat(userApplyInfo.getBirthday(), DateStyle.YYYY_MM_DD), mainInfo.getBirthday())) {
                notEqualsFields.append("birthday,");
            }
        }
        if (userApplyInfo.getMarriage() != null) {
            if (!StringUtils.equals(userApplyInfo.getMarriage(), mainInfo.getMarriage())) {
                notEqualsFields.append("marriage,");
            }
        }
//        if (thirdApplyInfo.getIncomeMinLimit() != null) {
//            if (!thirdApplyInfo.getIncomeMinLimit().equals(mainInfo.getIncomeLowerLimit())) {
//                notEqualsFields.append("thirdApplyInfo.incomeMinLimit,");
//            }
//            if (thirdApplyInfo.getIncomeMaxLimit() != null && !thirdApplyInfo.getIncomeMaxLimit().equals(mainInfo.getIncomeUpperLimit())) {
//                notEqualsFields.append("thirdApplyInfo.incomeMaxLimit,");
//            }
//        } else {
//            if (userApplyInfo.getIncome() != null && !userApplyInfo.getIncome().equals(Long.valueOf(mainInfo.getIncomeLowerLimit()))) {
//                notEqualsFields.append("incomeToIncomeLowerLimit,");
//            }
//            if (userApplyInfo.getIncome() != null && !userApplyInfo.getIncome().equals(Long.valueOf(mainInfo.getIncomeUpperLimit()))) {
//                notEqualsFields.append("incomeToIncomeUpperLimit,");
//            }
//        }
        if (StringUtils.isNotBlank(thirdApplyInfo.getCompanyName()) && !StringUtils.equals(thirdApplyInfo.getCompanyName(), mainInfo.getWorkCompanyName())) {
            notEqualsFields.append("thirdApplyInfo.companyName,");
        } else if (StringUtils.isBlank(mainInfo.getWorkCompanyName()) && !StringUtils.equals(userApplyInfo.getCompanyName(), mainInfo.getWorkCompanyName())) {
            notEqualsFields.append("companyName,");
        }
        if (StringUtils.isNotBlank(thirdApplyInfo.getHouseInfo()) && !StringUtils.equals(thirdApplyInfo.getHouseInfo(), mainInfo.getResidenceStatus())) {
            notEqualsFields.append("thirdApplyInfo.houseInfo,");
        }
        // 最近联系地址比对
        if (StringUtils.isNotBlank(thirdApplyInfo.getDetailAddress()) || StringUtils.isNotBlank(thirdApplyInfo.getAddress())) {
            if (!StringUtils.equals(StringUtils.join(thirdApplyInfo.getAddress(), thirdApplyInfo.getDetailAddress()), mainInfo.getLatestDetailAddress())) {
//                notEqualsFields.append("thirdApplyInfo.detailAddressToLatestDetailAddress,");
                log.warn("主表信息比对异常，uid:{}，thirdApplyInfo.detailAddressToLatestDetailAddress");
            }
        } else {
            if (StringUtils.isNotBlank(userApplyInfo.getResidentialAddress()) || StringUtils.isNotBlank(userApplyInfo.getResidentialDetailAddress())) {
                if (!StringUtils.join(userApplyInfo.getResidentialAddress(), userApplyInfo.getResidentialDetailAddress()).equals(mainInfo.getLatestDetailAddress())) {
                    notEqualsFields.append("residentialDetailAddressToLatestDetailAddress,");
                }
            } else {
                if (StringUtils.isNotBlank(userApplyInfo.getIdentAddress())) {
                    if (!userApplyInfo.getIdentAddress().equals(mainInfo.getLatestDetailAddress())) {
                        notEqualsFields.append("identAddressToLatestDetailAddress,");
                    }
                }
            }
        }
        if (StringUtils.isNotBlank(notEqualsFields.toString())) {
            throw IDataSynHandle.CompareException.of("主表信息比对失败:uid:" + userApplyInfo.getUid() + "，不匹配字段:" + notEqualsFields);
        }
    }

    /**
     * 比对地址信息
     *
     * @param userApplyInfo        用户申请信息
     * @param thirdApplyInfo       第三方信息解析后数据
     * @param customerAddressInfos 客户中心地址列表
     */
    public void compareAddressInfo(UserApplyInfo userApplyInfo,
                                   UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo,
                                   List<CustomerAddressInfo> customerAddressInfos) {
        StringBuilder notEqualsAddressType = new StringBuilder();
        List<CustomerAddressInfo> addresses = parseAddresses(userApplyInfo, thirdApplyInfo);
        Map<String, List<CustomerAddressInfo>> customerAddressMap = customerAddressInfos.stream().collect(Collectors.groupingBy(CustomerAddressInfo::getAddressType));
        boolean b = addresses.stream().allMatch(address -> {
            if (customerAddressMap.containsKey(address.getAddressType())) {
                boolean anyMatch = customerAddressMap.get(address.getAddressType()).stream()
                        .anyMatch(x -> StringUtils.equals(address.getAddress(), x.getAddress()));
                if (anyMatch) {
                    return true;
                }
            }
            notEqualsAddressType.append(address.getAddressType()).append(",");
            return false;
        });
        if (!b) {
            throw IDataSynHandle.CompareException.of("地址比对失败:uid:" + userApplyInfo.getUid() + "，不匹配地址类型:" + notEqualsAddressType);
        }
    }

    /**
     * 比对学历信息
     *
     * @param userApplyInfo  用户申请信息
     * @param educationInfos 客户中心学历信息列表
     */
    public void compareEducationInfo(UserApplyInfo userApplyInfo, List<CustomerEducationInfo> educationInfos) {
        String academic = userApplyInfo.getAcademic();
        if (StringUtils.isNotBlank(academic)) {
            if (educationInfos.stream().noneMatch(educationInfo ->
                    StringUtils.equals(educationInfo.getAcademic(), UserApplyInfoParse.parseAcademic(academic)))) {
                throw IDataSynHandle.CompareException.of("学历比对失败:uid:" + userApplyInfo.getUid() + "，不匹配学历:" + academic);
            }
        }
    }

    /**
     * 比对手机信息
     *
     * @param userApplyInfo 用户申请信息
     * @param mobileInfos   客户中心手机信息列表
     */
    public void compareMobileInfo(UserApplyInfo userApplyInfo, List<CustomerMobileInfo> mobileInfos) {
        String mobile = userApplyInfo.getMobile();
        String auditMobile = userApplyInfo.getAuditMobile();
        if (StringUtils.isNotBlank(mobile)) {
            if (mobileInfos.stream().noneMatch(mobileInfo ->
                    StringUtils.equals(mobileInfo.getMobile(), mobile) && StringUtils.equals(mobileInfo.getMobileType(), MobileTypeEnum.REIGSTER.getDesc()))) {
                throw IDataSynHandle.CompareException.of("注册手机号比对失败:uid:" + userApplyInfo.getUid() + "，不匹配手机号:" + mobile);
            }
        }
        if (StringUtils.isNotBlank(auditMobile)) {
            if (mobileInfos.stream().noneMatch(mobileInfo ->
                    StringUtils.equals(mobileInfo.getMobile(), auditMobile) && StringUtils.equals(mobileInfo.getMobileType(), MobileTypeEnum.AUDIT.getDesc()))) {
                throw IDataSynHandle.CompareException.of("审核手机号比对失败:uid:" + userApplyInfo.getUid() + "，不匹配手机号:" + auditMobile);
            }
        }
    }

    /**
     * 比较联系人信息，如果联系人信息不存在，则抛出异常。
     *
     * @param data         用户申请信息对象。
     * @param contactInfos 联系人信息列表。
     */
    public void compareContactInfo(UserApplyInfo data, List<CustomerContactInfo> contactInfos) {
        boolean anyMatch;
        if (StringUtils.isNotBlank(data.getCloseMobile())) {
            String closeName = data.getCloseName();
            if (StringUtils.isBlank(closeName)) {
                closeName = "未知";
            }
            String finalCloseName = closeName;
            anyMatch = contactInfos.stream().anyMatch(contactInfo -> StringUtils.equals(contactInfo.getContactMobile(), data.getCloseMobile())
                    && StringUtils.equals(StringUtils.trim(contactInfo.getContactName()), StringUtils.trim(finalCloseName)));
            if (!anyMatch) {
                throw IDataSynHandle.CompareException.of("亲密联系人比对失败:uid:" + data.getUid() + "，不匹配联系人信息:" + data.getCloseMobile() + "," + closeName);
            }
        }
        if (StringUtils.isNotBlank(data.getCommonMobile())) {
            String commonName = data.getCommonName();
            if (StringUtils.isBlank(commonName)) {
                commonName = "未知";
            }
            String finalCommonName = commonName;
            anyMatch = contactInfos.stream().anyMatch(contactInfo -> StringUtils.equals(contactInfo.getContactMobile(), data.getCommonMobile())
                    && StringUtils.equals(StringUtils.trim(contactInfo.getContactName()), StringUtils.trim(finalCommonName)));
            if (!anyMatch) {
                throw IDataSynHandle.CompareException.of("一般联系人比对失败:uid:" + data.getUid() + "，不匹配联系人信息:" + data.getCommonMobile() + "," + commonName);
            }
        }
    }

    /**
     * 比对实名信息
     *
     * @param realInfo 实名信息
     * @param mainInfo 客户中心主信息
     */
    public void compareRealInfo(UserRealInfo realInfo, CustomerMainInfo mainInfo) {
        if (realInfo == null) {
            if (StringUtils.equals(CustomerStatusEnum.CLOSED.name(), mainInfo.getStatus())) {
                return;
            }
            if (mainInfo.hasRealName()) {
                throw IDataSynHandle.CompareException.of("实名信息比对失败:uid:" + mainInfo.getUid() + "，实名信息为空，客户中心已实名");
            }
            return;
        }
        StringBuilder notEqualsRealInfo = new StringBuilder();
        if (!StringUtils.equals(realInfo.getCertificateNo(), mainInfo.getCertificateNo())) {
            notEqualsRealInfo.append("certificateNo,");
        }
        if (!StringUtils.equals(realInfo.getUname(), mainInfo.getName())) {
            notEqualsRealInfo.append("name,");
        }
        if (!mainInfo.hasRealName()) {
            notEqualsRealInfo.append("实名状态,");
        }
        if (notEqualsRealInfo.length() > 0) {
            throw IDataSynHandle.CompareException.of("实名信息比对失败:uid:" + mainInfo.getUid() + "，不匹配实名信息:" + notEqualsRealInfo);
        }
    }

    /**
     * 比对渠道信息
     *
     * @param applyInfo         用户申请信息对象。
     * @param thirdApplyInfo    第三方信息解析后数据
     * @param applyChannelInfos 渠道申请信息
     * @param channelInfos      渠道信息列表。
     */
    public void compareChannelInfo(UserApplyInfo applyInfo,
                                   UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo,
                                   List<UserApplyChannelInfo> applyChannelInfos,
                                   List<CustomerChannelInfo> channelInfos,
                                       StringBuilder notEqualsChannelInfoWarn) {
        if (CollectionUtils.isEmpty(channelInfos)) {
            throw IDataSynHandle.CompareException.of("渠道比对失败:uid:" + applyInfo.getUid() + "，客户中心渠道信息为空");
        }
        StringBuilder notEqualsChannelInfo = new StringBuilder();
        if ((CollectionUtils.isEmpty(applyChannelInfos) ||
                applyChannelInfos.size() == 1) && channelInfos.size() == 1) {
            String channel = ChannelConvertAspect.channelConvert(applyInfo.getChannel(), commonConfigs.getChannelConvertMapper());
            if (StringUtils.isBlank(channel)) {
                channel = "HB";
            }
            String channelInfoChannel = CollectionUtils.isEmpty(applyChannelInfos) ?
                    channel : ChannelConvertAspect.channelConvert(applyChannelInfos.get(0).getChannel(), commonConfigs.getChannelConvertMapper());
            if (StringUtils.isBlank(channelInfoChannel)) {
                channelInfoChannel = "HB";
            }
            if (channelInfos.size() != 1) {
                log.warn("渠道比对失败:uid:{}，客户中心渠道信息不唯一", applyInfo.getUid());
            }
            Map<String, CustomerChannelInfo> channelInfoMap = channelInfos.stream().collect(Collectors.toMap(CustomerChannelInfo::getChannel, Function.identity()));

            if (StringUtils.equals(channelInfoChannel, channel)) {
                if (!channelInfoMap.containsKey(channel)) {
                    throw IDataSynHandle.CompareException.of("渠道比对失败:uid:" + applyInfo.getUid() + "，客户中心渠道信息不存在:" + channel);
                }
                CustomerChannelInfo channelInfo = channelInfoMap.get(channel);
                // 渠道信息和申请信息比对
                if (!StringUtils.equals(channel, channelInfo.getChannel())) {
                    notEqualsChannelInfo.append(channel).append(".channel,");
                }
                String marriage = applyInfo.getMarriage();
                String email = applyInfo.getEmail();
                Integer incomeLowerLimit = getIncome(applyInfo.getIncome());
                Integer incomeUpperLimit = incomeLowerLimit;
                if (thirdApplyInfo != null && StringUtils.equals(channelInfoChannel, "HB")) {
                    // 渠道信息
                    if (StringUtils.isNotBlank(thirdApplyInfo.getMarriage())) {
                        marriage = thirdApplyInfo.getMarriage();
                    }
                    if (StringUtils.isNotBlank(thirdApplyInfo.getEmail())) {
                        email = thirdApplyInfo.getEmail();
                    }
                    if (thirdApplyInfo.getIncomeMaxLimit() != null || thirdApplyInfo.getIncomeMinLimit() != null) {
                        incomeUpperLimit = thirdApplyInfo.getIncomeMaxLimit();
                    }
                    if (thirdApplyInfo.getIncomeMinLimit() != null) {
                        incomeLowerLimit = thirdApplyInfo.getIncomeMinLimit();
                    }
                }
                if (StringUtils.isNotBlank(marriage) && !StringUtils.equals(marriage, channelInfo.getMarriage())) {
                    notEqualsChannelInfoWarn.append(channel).append(".marriage,");
                }
                if (StringUtils.isNotBlank(email) && !StringUtils.equals(email, channelInfo.getEmail())) {
                    notEqualsChannelInfoWarn.append(channel).append(".email,");
                }
                if (incomeLowerLimit != null && !incomeLowerLimit.equals(channelInfo.getIncomeLowerLimit())) {
                    notEqualsChannelInfoWarn.append(channel).append(".incomeLowerLimit,");
                }
                if (incomeUpperLimit != null && !incomeUpperLimit.equals(channelInfo.getIncomeUpperLimit())) {
                    notEqualsChannelInfoWarn.append(channel).append(".incomeUpperLimit,");
                }
                if (notEqualsChannelInfo.length() > 0) {
                    throw IDataSynHandle.CompareException.of("渠道比对失败:uid:" + applyInfo.getUid() + "，不匹配渠道信息:" + notEqualsChannelInfo);
                }
                return;
            }
        }
        Map<String, CustomerChannelInfo> channelInfoMap = channelInfos.stream().collect(Collectors.toMap(CustomerChannelInfo::getChannel, Function.identity()));
        for (UserApplyChannelInfo applyChannelInfo : applyChannelInfos) {
            String channel = ChannelConvertAspect.channelConvert(applyChannelInfo.getChannel(), commonConfigs.getChannelConvertMapper());
            if (StringUtils.isBlank(channel)) {
                channel = "HB";
            }
            if (!channelInfoMap.containsKey(channel)) {
                throw IDataSynHandle.CompareException.of("渠道比对失败:uid:" + applyInfo.getUid() + "，客户中心渠道信息不存在:" + channel);
            }
            CustomerChannelInfo channelInfo = channelInfoMap.get(channel);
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
            if (thirdApplyChannelInfo.getIncomeMaxLimit() != null || thirdApplyChannelInfo.getIncomeMinLimit() != null) {
                incomeUpperLimit = thirdApplyChannelInfo.getIncomeMaxLimit();
            }
            if (thirdApplyChannelInfo.getIncomeMinLimit() != null) {
                incomeLowerLimit = thirdApplyChannelInfo.getIncomeMinLimit();
            }
            if (StringUtils.isNotBlank(marriage) && !StringUtils.equals(marriage, channelInfo.getMarriage())) {
                notEqualsChannelInfoWarn.append(channel).append(".marriage,");
            }
            if (StringUtils.isNotBlank(email) && !StringUtils.equals(email, channelInfo.getEmail())) {
                notEqualsChannelInfoWarn.append(channel).append(".email,");
            }
            if (incomeLowerLimit != null && !incomeLowerLimit.equals(channelInfo.getIncomeLowerLimit())) {
                notEqualsChannelInfoWarn.append(channel).append(".incomeLowerLimit,");
            }
            if (incomeUpperLimit != null && !incomeUpperLimit.equals(channelInfo.getIncomeUpperLimit())) {
                notEqualsChannelInfoWarn.append(channel).append(".incomeUpperLimit,");
            }
        }
        if (notEqualsChannelInfo.length() > 0) {
            throw IDataSynHandle.CompareException.of("渠道比对失败:uid:" + applyInfo.getUid() + "，不匹配渠道信息:" + notEqualsChannelInfo);
        }
    }

    /**
     * 比对渠道信息
     *
     * @param applyInfo         用户申请信息对象。
     * @param thirdApplyInfo    第三方信息解析后数据
     * @param applyChannelInfos 渠道申请信息
     * @param channelInfos      渠道信息列表。
     */
    public void compareChannelInfoWarn(UserApplyInfo applyInfo,
                                       UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo,
                                       List<UserApplyChannelInfo> applyChannelInfos,
                                       List<CustomerChannelInfo> channelInfos,
                                       StringBuilder notEqualsChannelInfoWarn) {
        if ((CollectionUtils.isEmpty(applyChannelInfos) ||
                applyChannelInfos.size() == 1) && channelInfos.size() == 1) {
            String channel = ChannelConvertAspect.channelConvert(applyInfo.getChannel(), commonConfigs.getChannelConvertMapper());
            if (StringUtils.isBlank(channel)) {
                channel = "HB";
            }
            String channelInfoChannel = CollectionUtils.isEmpty(applyChannelInfos) ?
                    channel : ChannelConvertAspect.channelConvert(applyChannelInfos.get(0).getChannel(), commonConfigs.getChannelConvertMapper());
            if (StringUtils.isBlank(channelInfoChannel)) {
                channelInfoChannel = "HB";
            }
            if (channelInfos.size() != 1) {
                log.warn("渠道比对失败:uid:{}，客户中心渠道信息不唯一", applyInfo.getUid());
            }
            Map<String, CustomerChannelInfo> channelInfoMap = channelInfos.stream().collect(Collectors.toMap(CustomerChannelInfo::getChannel, Function.identity()));

            if (StringUtils.equals(channelInfoChannel, channel)) {
                CustomerChannelInfo channelInfo = channelInfoMap.get(channel);
                // 渠道信息和申请信息比对
                if (!StringUtils.equals(channel, channelInfo.getChannel())) {
                    notEqualsChannelInfoWarn.append(channel).append(".channel,");
                }
                if (StringUtils.isNotBlank(applyInfo.getProvince()) && !StringUtils.equals(applyInfo.getProvince(), channelInfo.getProvince())) {
                    notEqualsChannelInfoWarn.append(channel).append(".province,");
                }
                if (StringUtils.isNotBlank(applyInfo.getCity()) && !StringUtils.equals(applyInfo.getCity(), channelInfo.getCity())) {
                    notEqualsChannelInfoWarn.append(channel).append(".city,");
                }
                if (StringUtils.isNotBlank(applyInfo.getCountryTown()) && !StringUtils.equals(applyInfo.getCountryTown(), channelInfo.getCountryTown())) {
                    notEqualsChannelInfoWarn.append(channel).append(".countryTown,");
                }
                if (StringUtils.isNotBlank(applyInfo.getMeridian()) && !StringUtils.equals(applyInfo.getMeridian(), channelInfo.getLongitude())) {
                    notEqualsChannelInfoWarn.append(channel).append(".meridian,");
                }
                if (StringUtils.isNotBlank(applyInfo.getParallel()) && !StringUtils.equals(applyInfo.getParallel(), channelInfo.getLatitude())) {
                    notEqualsChannelInfoWarn.append(channel).append(".parallel,");
                }
                if (StringUtils.isNotBlank(applyInfo.getAddress()) && !StringUtils.equals(applyInfo.getAddress(), channelInfo.getDetailAddress())) {
                    notEqualsChannelInfoWarn.append(channel).append(".detailAddress,");
                }
                return;
            }
        }
        Map<String, CustomerChannelInfo> channelInfoMap = channelInfos.stream().collect(Collectors.toMap(CustomerChannelInfo::getChannel, Function.identity()));
        for (UserApplyChannelInfo applyChannelInfo : applyChannelInfos) {
            String channel = ChannelConvertAspect.channelConvert(applyChannelInfo.getChannel(), commonConfigs.getChannelConvertMapper());
            if (StringUtils.isBlank(channel)) {
                channel = "HB";
            }
            CustomerChannelInfo channelInfo = channelInfoMap.get(channel);
            // 渠道信息和申请信息比对
            if (StringUtils.isNotBlank(applyChannelInfo.getProvince()) && !StringUtils.equals(applyChannelInfo.getProvince(), channelInfo.getProvince())) {
                notEqualsChannelInfoWarn.append(channel).append(".province,");
            }
            if (StringUtils.isNotBlank(applyChannelInfo.getCity()) && !StringUtils.equals(applyChannelInfo.getCity(), channelInfo.getCity())) {
                notEqualsChannelInfoWarn.append(channel).append(".city,");
            }
            if (StringUtils.isNotBlank(applyChannelInfo.getCountryTown()) && !StringUtils.equals(applyChannelInfo.getCountryTown(), channelInfo.getCountryTown())) {
                notEqualsChannelInfoWarn.append(channel).append(".countryTown,");
            }
            if (StringUtils.isNotBlank(applyChannelInfo.getMeridian()) && !StringUtils.equals(applyChannelInfo.getMeridian(), channelInfo.getLongitude())) {
                notEqualsChannelInfoWarn.append(channel).append(".meridian,");
            }
            if (StringUtils.isNotBlank(applyChannelInfo.getParallel()) && !StringUtils.equals(applyChannelInfo.getParallel(), channelInfo.getLatitude())) {
                notEqualsChannelInfoWarn.append(channel).append(".parallel,");
            }
            if (StringUtils.isNotBlank(applyChannelInfo.getAddress()) && !StringUtils.equals(applyChannelInfo.getAddress(), channelInfo.getDetailAddress())) {
                notEqualsChannelInfoWarn.append(channel).append(".detailAddress,");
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
    private List<CustomerAddressInfo> parseAddresses(UserApplyInfo applyInfo,
                                                     UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo) {
        List<CustomerAddressInfo> addressInfos = new ArrayList<>(4);
        // 进件地址 不对比
//        String address = applyInfo.getAddress();
//        if (StringUtils.isNotBlank(address)) {
//            // 进件地址
//            String desc = CustomerAddressType.APPLY_LBS_ADDRESS.getDesc();
//            CustomerAddressInfo applyAddress = CustomerAddressInfo.builder()
//                    .addressType(desc)
//                    .address(address)
//                    .city(applyInfo.getCity())
//                    .countryTown(applyInfo.getCountryTown())
//                    .province(applyInfo.getProvince())
//                    .latitude(applyInfo.getParallel())
//                    .longitude(applyInfo.getMeridian())
//                    .createdAt(applyInfo.getCreatedAt())
//                    .updatedAt(applyInfo.getUpdatedAt())
//                    .build();
//            addressInfos.add(applyAddress);
//        }
        // 户籍地址
        String identAddress = applyInfo.getIdentAddress();
        if (StringUtils.isNotBlank(identAddress)) {
            String desc = CustomerAddressType.HOUSEHOLD_ADDRESS.getDesc();
            CustomerAddressInfo addressInfo = CustomerAddressInfo.builder()
                    .addressType(desc)
                    .address(identAddress)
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
                    .address(residence)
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
                    .address(addressResidential)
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
                        .address(addressThird)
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
            log.warn("职业信息比对异常:uid:{},客户中心职业信息不为空", mainInfo.getUid());
            return;
        }
        if (occupationInfo != null && !StringUtils.equals(mainInfo.getProfessionCode(), occupationInfo.getOccupationDesc())) {
            throw IDataSynHandle.CompareException.of("职业信息比对失败:uid:" + mainInfo.getUid() + "，客户中心职业信息与进件信息不一致");
        }
    }

    /**
     * 证件有效期转换
     * @param cardValidDate 客户主数据
     * @return 是否修改
     */
    protected String cardValidDateChange(String cardValidDate) {
        if (StringUtils.isBlank(cardValidDate)) {
            return null;
        }
        try {
            StringBuilder result = new StringBuilder();
            if (StringUtils.contains(cardValidDate, "-")) {
                String[] split = cardValidDate.split("-");
                if (split.length == 2) {
                    String validFrom = split[0];
                    String validTo = split[1];
                    result.append(validFrom).append("-");
                    if (StringUtils.isBlank(validTo) || StringUtils.contains(validTo, "null")) {
                        return result.toString();
                    }
                    if (StringUtils.contains(validTo, "长期")) {
                        result.append("长期");
                        return result.toString();
                    }
                    Date date = DateUtil.parseDate(validTo, DateStyle.YYYY_MM_DD1);
                    if (date.getTime() > System.currentTimeMillis() + twenty_years) {
                        result.append("长期");
                    } else {
                        result.append(validTo);
                    }
                } else {
                    if (cardValidDate.endsWith("-") && split.length > 0) {
                        String validFrom = split[0];
                        result.append(validFrom).append("-");
                    }
                }
                return result.toString();
            }
        } catch (Exception e) {
            log.warn("证件有效期转换异常，有效期:{}", cardValidDate, e);
        }
        return cardValidDate;
    }

    /**
     * 证件有效期转换
     * @param validTo 客户主数据
     * @return 是否修改
     */
    protected String cardValidDateEndChange(String validTo) {
        try {
            if (StringUtils.isBlank(validTo)) {
                return validTo;
            }
            if (StringUtils.contains(validTo, "长期")) {
                return "长期";
            }
            Date date = DateUtil.parseDate(validTo, DateStyle.YYYY_MM_DD1);
            if (date.getTime() > System.currentTimeMillis() + twenty_years) {
                return "长期";
            } else {
                return validTo;
            }
        } catch (Exception e) {
            log.warn("证件有效期至转换异常，有效期至:{}", validTo, e);
        }
        return validTo;
    }
}
