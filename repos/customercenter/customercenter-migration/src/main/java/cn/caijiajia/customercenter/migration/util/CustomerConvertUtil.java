package cn.caijiajia.customercenter.migration.util;

import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.customercenter.base.enums.*;
import cn.caijiajia.customercenter.base.resp.customer.*;
import cn.caijiajia.customercenter.base.util.DateStyle;
import cn.caijiajia.customercenter.base.util.DateUtil;
import cn.caijiajia.customercenter.customer.po.*;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyInfo;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoChangeLogResp;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.personas.common.resp.UserContactInfoResp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.math3.util.Pair;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 客户信息转换工具类
 *
 * @author 付晓飞
 * @date 2024/8/26 下午5:23
 */
@Slf4j
public class CustomerConvertUtil {

    /**
     * 将客户信息转换为用户申请信息
     *
     * @param customer 客户信息
     * @return 用户申请信息
     */
    public static UserApplyInfoResp convertToApplyInfoResp(CustomerInfoDto customer) {
        if (customer == null) {
            return null;
        }
        UserApplyInfoResp resp = new UserApplyInfoResp();
        CustomerMainDto mainDto = customer.getCustomerMainDto();
        List<CustomerChannelDto> channelDtoList = customer.getCustomerChannelDtoList();
        List<CustomerAddressDto> addressDtoList = customer.getCustomerAddressDtoList();
        resp.setUid(customer.getUid());
        if (mainDto != null) {
            resp.setIdCardFront(mainDto.getCertificateFrontId());
            resp.setIdCardBack(mainDto.getCertificateBackId());
            resp.setName(mainDto.getName());
            resp.setAcademic(mainDto.getHighestAcademic());
            resp.setIdentificationNo(mainDto.getCertificateNo());
            resp.setMobile(mainDto.getLatestMobile());
            if (StringUtils.isNotBlank(mainDto.getBirthday())) {
                resp.setBirthday(DateUtil.parseDate(mainDto.getBirthday(), DateStyle.YYYY_MM_DD));
            }
            StringBuilder cardValidDate = new StringBuilder();
            if (StringUtils.isNotBlank(mainDto.getCertificateValidFrom())) {
                cardValidDate.append(mainDto.getCertificateValidFrom());
            }
            if (StringUtils.isNotBlank(mainDto.getCertificateValidFrom()) || StringUtils.isNotBlank(mainDto.getCertificateValidTo())) {
                cardValidDate.append("-");
            }
            if (StringUtils.isNotBlank(mainDto.getCertificateValidTo())) {
                cardValidDate.append(mainDto.getCertificateValidTo());
            }
            resp.setCardValidDate(cardValidDate.toString());
            resp.setIssueGroup(mainDto.getIssueGroup());
            resp.setIdentAddress(mainDto.getIdentificationAddress());
            resp.setCreatedAt(mainDto.getCreatedAt());
            resp.setUpdatedAt(mainDto.getCreatedAt());
            resp.setCompanyName(mainDto.getWorkCompanyName());
            resp.setSex(mainDto.getGender());
            resp.setNation(mainDto.getNation());
            resp.setCardValidDateBegin(mainDto.getCertificateValidFrom());
            resp.setCardValidDateEnd(mainDto.getCertificateValidTo());
            if (mainDto.getIncomeLowerLimit() != null || mainDto.getIncomeUpperLimit() != null) {
                resp.setIncome(Long.valueOf(mainDto.getIncomeLowerLimit() != null ? mainDto.getIncomeLowerLimit() : mainDto.getIncomeUpperLimit()));
            }
            if (StringUtils.isNotBlank(mainDto.getCertificateNo()) && StringUtils.equals(mainDto.getCertificateType(), CertificateType.ID_CARD.getDesc())) {
                int val = mainDto.getCertificateNo().charAt(mainDto.getCertificateNo().length() - 2) - '0';
                resp.setSex(val % 2 == 0 ? "女" : "男");
            }
            CustomerAddressDto applyAddress = mainDto.getApplyAddress();
            if (applyAddress != null) {
                resp.setAddress(applyAddress.getAddress());
                resp.setProvince(applyAddress.getProvince());
                resp.setCity(applyAddress.getCity());
                resp.setCountryTown(applyAddress.getCountryTown());
                resp.setMeridian(applyAddress.getLongitude());
                resp.setParallel(applyAddress.getLatitude());
            }
            CustomerAddressDto residenceAddress = mainDto.getResidenceAddress();
            if (residenceAddress != null) {
                resp.setResidentialAddress(StringUtils.join(new String[]{residenceAddress.getProvince(),
                        residenceAddress.getCity(), residenceAddress.getCountryTown()}, ""));
                resp.setResidentialDetailAddress(residenceAddress.getAddress());
            }
            resp.setMarriage(mainDto.getMarriage());
            resp.setEmail(mainDto.getEmail());
        }
        if (channelDtoList != null) {
            channelDtoList.sort(Comparator.comparing(CustomerChannelDto::getUpdatedAt));
            for (CustomerChannelDto channelDto : channelDtoList) {
                if (StringUtils.isNotBlank(channelDto.getChannel())) {
                    resp.setChannel(channelDto.getChannel());
                }
            }
        }
        if (CollectionUtils.isNotEmpty(addressDtoList)) {
            long residenceAddressId = -1;
            for (CustomerAddressDto customerAddressDto : addressDtoList) {
                if (CustomerAddressType.LEND_RESIDENCE_ADDRESS.getDesc().equals(customerAddressDto.getAddressType())
                        && residenceAddressId < customerAddressDto.getId()) {
                    residenceAddressId = customerAddressDto.getId();
                    resp.setResidence(customerAddressDto.getAddress());
                }
            }
        }
        List<CustomerContactDto> customerContactDtoList = customer.getCustomerContactDtoList();
        if (CollectionUtils.isNotEmpty(customerContactDtoList)) {
            for (CustomerContactDto customerContactDto : customerContactDtoList) {
                if (customerContactDto.getContactOrder() == 1 && StringUtils.isBlank(resp.getCloseMobile())) {
                    resp.setCloseName(customerContactDto.getContactName());
                    resp.setCloseMobile(customerContactDto.getContactMobile());
                }
                if (customerContactDto.getContactOrder() == 2 && StringUtils.isBlank(resp.getCommonMobile())) {
                    resp.setCommonName(customerContactDto.getContactName());
                    resp.setCommonMobile(customerContactDto.getContactMobile());
                }
            }
        }
        if (CollectionUtils.isNotEmpty(customer.getCustomerMobileDtoList())) {
            customer.getCustomerMobileDtoList().stream().filter(item ->
                    MobileTypeEnum.AUDIT.getDesc().equals(item.getMobileType()))
                    .max(Comparator.comparing(CustomerMobileDto::getUpdatedAt))
                    .ifPresent(item -> resp.setAuditMobile(item.getMobile()));
        }
        parseCardValidDate(resp);
        return resp;
    }


    /**
     * 统一日期格式化为"yyyy.MM.dd-yyyy.MM.dd"
     * @param userApplyInfo     进件信息
     */
    private static void parseCardValidDate(UserApplyInfoResp userApplyInfo) {
        String cardValidDate = userApplyInfo.getCardValidDate();
        if (!StringUtils.isEmpty(cardValidDate) && cardValidDate.contains("-")) {
            String[] split = userApplyInfo.getCardValidDate().split("-");
            if (split.length >= 2) {
                String cardValidDateBegin = split[0];
                String cardValidDateEnd = split[1];
                try {
                    cardValidDateBegin = parseDate(cardValidDateBegin);
                    cardValidDateEnd = parseDate(cardValidDateEnd);
                } finally {
                    userApplyInfo.setCardValidDateBegin(cardValidDateBegin);
                    userApplyInfo.setCardValidDateEnd(cardValidDateEnd);
                    userApplyInfo.setCardValidDate(cardValidDateBegin + "-" + cardValidDateEnd);
                }
            }
        }
    }

    private static String  parseDate(String validDateStr){
        SimpleDateFormat sf1 = new SimpleDateFormat("yyyy.MM.dd");
        Date validDate = null;
        try {
            if (!validDateStr.contains("长期")){
                validDate = sf1.parse(validDateStr);
                //可能原来的格式是2008.5.5,下面一句格式化成标准的2008.05.05
                validDateStr = sf1.format(validDate);
            }
        } catch (ParseException e) {
            SimpleDateFormat sf2 = new SimpleDateFormat("yyyyMMdd");
            try {
                if (!validDateStr.contains("长期")){
                    validDate = sf2.parse(validDateStr);
                    validDateStr = sf1.format(validDate);
                }
            } catch (Exception e1) {
                log.info("saveUserApplyInfo validDate:{}", validDate);
            }
        }
        return validDateStr;
    }

    /**
     * 将客户信息转换为personas 的客户信息
     *
     * @param customer 客户信息
     * @return 客户信息
     */
    public static CustomerInfoRes convertToCustomerInfoRes(CustomerInfoDto customer) {
        if (customer == null) {
            return null;
        }
        CustomerInfoRes customerInfoRes = new CustomerInfoRes();
        customerInfoRes.setCustomerNo(customer.getCustomerNo());
        CustomerMainDto mainDto = customer.getCustomerMainDto();
        customerInfoRes.setName(mainDto.getName());
        customerInfoRes.setMobile(mainDto.getLatestMobile());
        customerInfoRes.setUid(customer.getUid());
        customerInfoRes.setIdentificationNo(mainDto.getCertificateNo());
        if (!CustomerStatusEnum.ACTIVE.name().equals(mainDto.getStatus())) {
            customerInfoRes.setStatus(mainDto.getStatus());
        }
        return customerInfoRes;
    }

    /**
     * 将客户信息转换为personas 的用户实名信息
     *
     * @param customer 客户信息
     * @return 用户实名信息
     */
    public static UserRealInfo convertToUserRealInfo(CustomerInfoDto customer) {
        if (customer == null) {
            return null;
        }
        CustomerMainDto mainDto = customer.getCustomerMainDto();
        UserRealInfo userVo = new UserRealInfo();
        userVo.setCertificateNo(mainDto.getCertificateNo());
        boolean equals = CertificateType.ID_CARD.getDesc().equals(mainDto.getCertificateType());
        userVo.setCertificateType(equals ? 1 : 2);
        userVo.setUid(mainDto.getUid());
        userVo.setUname(mainDto.getName());
        return userVo;
    }

    /**
     * 将客户变更日志转换为personas 的客户变更日志
     *
     * @param data 客户变更日志
     * @return 客户变更日志
     */
    public static UserApplyInfoChangeLogResp.UserApplyChangeLog convertToUserApplyChangeLog(CustomerChangeLog data) {
        UserApplyInfoChangeLogResp.UserApplyChangeLog changeLog = new UserApplyInfoChangeLogResp.UserApplyChangeLog();
        changeLog.setUpdatedAt(data.getUpdatedAt());
        // 日志转换为 UserApplyInfo
        CustomerTotalInfo totalLast = JSON.parseObject(data.getLastInfo(), CustomerTotalInfo.class);
        CustomerTotalInfo totalCurr = JSON.parseObject(data.getCurrInfo(), CustomerTotalInfo.class);
        // 比较两个数据的不同
        Pair<CustomerTotalInfo, CustomerTotalInfo> pair = ObjectCompareUtil.objectDiff(totalLast, totalCurr);
        UserApplyInfo userApplyInfoLast = convertToUserApplyInfo(pair.getKey());
        UserApplyInfo userApplyInfoCurr = convertToUserApplyInfo(pair.getValue());
        changeLog.setPreContent(JSON.parseObject(JSON.toJSONString(userApplyInfoLast)));
        changeLog.setAfterContent(JSON.parseObject(JSON.toJSONString(userApplyInfoCurr)));
        changeLog.getAfterContent().forEach((k, v) -> {
            if (!changeLog.getPreContent().containsKey(k)) {
                changeLog.getPreContent().put(k, null);
            }
        });
        changeLog.getPreContent().forEach((k, v) -> {
            if (!changeLog.getAfterContent().containsKey(k)) {
                changeLog.getAfterContent().put(k, null);
            }
        });
        return changeLog;
    }

    /**
     * 将客户联系方式列表转换为personas 的客户联系方式列表
     *
     * @param dataList 客户联系方式列表
     * @return 客户联系方式列表
     */
    public static UserContactInfoResp convertToUserContactInfoResp(List<CustomerContactInfo> dataList) {
        if (CollectionUtils.isEmpty(dataList)) {
            return null;
        }
        UserContactInfoResp resp = new UserContactInfoResp();
        Map<Byte, List<CustomerContactInfo>> map = dataList.stream().collect(Collectors.groupingBy(CustomerContactInfo::getContactOrder));
        CustomerContactInfo contactFrs = getLastCustomerContactInfo(map.get((byte) 1));
        if (contactFrs != null) {
            resp.setContactNameFst(contactFrs.getContactName());
            resp.setContactNbrFst(contactFrs.getContactMobile());
            resp.setInfoTypeFst(contactFrs.getContactSourceType());
            resp.setContactRelFst(ContactRelationEnum.valueOf(contactFrs.getContactRelation()).getDesc());
        }
        CustomerContactInfo contactSec = getLastCustomerContactInfo(map.get((byte) 2));
        if (contactSec != null) {
            resp.setContactNameSec(contactSec.getContactName());
            resp.setContactNbrSec(contactSec.getContactMobile());
            resp.setInfoTypeSec(contactSec.getContactSourceType());
            resp.setContactRelSec(ContactRelationEnum.valueOf(contactSec.getContactRelation()).getDesc());
        }
        CustomerContactInfo contactThd = getLastCustomerContactInfo(map.get((byte) 3));
        if (contactThd != null) {
            resp.setContactNameThd(contactThd.getContactName());
            resp.setContactNbrThd(contactThd.getContactMobile());
            resp.setInfoTypeThd(contactThd.getContactSourceType());
            resp.setContactRelThd(ContactRelationEnum.valueOf(contactThd.getContactRelation()).getDesc());
        }
        CustomerContactInfo contactFor = getLastCustomerContactInfo(map.get((byte) 4));
        if (contactFor != null) {
            resp.setContactNameFor(contactFor.getContactName());
            resp.setContactNbrFor(contactFor.getContactMobile());
            resp.setInfoTypeFor(contactFor.getContactSourceType());
            resp.setContactRelFor(ContactRelationEnum.valueOf(contactFor.getContactRelation()).getDesc());
        }
        CustomerContactInfo contactInfo = dataList.get(0);
        resp.setUid(contactInfo.getUid());
        resp.setCreatedAt(contactInfo.getCreatedAt());
        resp.setUpdatedAt(contactInfo.getUpdatedAt());
        resp.setId(Math.toIntExact(contactInfo.getId()));
        return resp;
    }

    private static CustomerContactInfo getLastCustomerContactInfo(List<CustomerContactInfo> dataList) {
        if (CollectionUtils.isEmpty(dataList)) {
            return null;
        }
        if (dataList.size() == 1) {
            return dataList.get(0);
        }
        // 排除进件渠道信息表迁移信息和进件信息表迁移信息
        return dataList.stream()
                .filter(x -> !x.getContactInfoRemark().contains("进件渠道信息表迁移") && !x.getContactInfoRemark().contains("进件信息表迁移"))
                .max(Comparator.comparing(CustomerContactInfo::getCreatedAt)).orElse(null);
    }

    private static UserApplyInfo convertToUserApplyInfo(CustomerTotalInfo customer) {
        if (customer == null) {
            return null;
        }
        UserApplyInfo applyInfo = new UserApplyInfo();
        CustomerMainInfo mainDto = customer.getCustomerMainInfo();
        CustomerChannelInfo channelInfo = customer.getCustomerChannelInfo();
        List<CustomerAddressInfo> addressDtoList = customer.getAddressList();
        applyInfo.setUid(customer.getUid());
        if (mainDto != null) {
            applyInfo.setIdCardFront(mainDto.getCertificateFrontId());
            applyInfo.setIdCardBack(mainDto.getCertificateBackId());
            applyInfo.setName(mainDto.getName());
            applyInfo.setAcademic(mainDto.getHighestAcademic());
            applyInfo.setIdentificationNo(mainDto.getCertificateNo());
            applyInfo.setMobile(mainDto.getLatestMobile());
            if (StringUtils.isNotBlank(mainDto.getBirthday())) {
                applyInfo.setBirthday(DateUtil.parseDate(mainDto.getBirthday(), DateStyle.YYYY_MM_DD));
            }
            if (StringUtils.isNotBlank(mainDto.getCertificateValidFrom()) && StringUtils.isNotBlank(mainDto.getCertificateValidTo())) {
                applyInfo.setCardValidDate(mainDto.getCertificateValidFrom() + "-" + mainDto.getCertificateValidTo());
            }
            applyInfo.setIssueGroup(mainDto.getIssueGroup());
            applyInfo.setIdentAddress(mainDto.getIdentificationAddress());
            applyInfo.setCreatedAt(mainDto.getCreatedAt());
            applyInfo.setUpdatedAt(mainDto.getCreatedAt());
            applyInfo.setCompanyName(mainDto.getWorkCompanyName());
            applyInfo.setSex(mainDto.getGender());
            applyInfo.setNation(mainDto.getNation());
            applyInfo.setCardValidDateBegin(mainDto.getCertificateValidFrom());
            applyInfo.setCardValidDateEnd(mainDto.getCertificateValidTo());
            if (mainDto.getIncomeLowerLimit() != null || mainDto.getIncomeUpperLimit() != null) {
                applyInfo.setIncome(Long.valueOf(mainDto.getIncomeLowerLimit() != null ? mainDto.getIncomeLowerLimit() : mainDto.getIncomeUpperLimit()));
            }

        }
        if (channelInfo != null) {
            applyInfo.setEmail(channelInfo.getEmail());
            applyInfo.setMarriage(channelInfo.getMarriage());
            applyInfo.setAddress(channelInfo.getDetailAddress());
            applyInfo.setProvince(channelInfo.getProvince());
            applyInfo.setCity(channelInfo.getCity());
            applyInfo.setCountryTown(channelInfo.getCountryTown());
            applyInfo.setMeridian(channelInfo.getLongitude());
            applyInfo.setParallel(channelInfo.getLatitude());
            applyInfo.setChannel(channelInfo.getChannel());
        }
        if (CollectionUtils.isNotEmpty(addressDtoList)) {
            for (CustomerAddressInfo customerAddressDto : addressDtoList) {
                if (CustomerAddressType.LEND_RESIDENCE_ADDRESS.getDesc().equals(customerAddressDto.getAddressType())
                        && StringUtils.isBlank(applyInfo.getResidence())) {
                    applyInfo.setResidence(customerAddressDto.getAddress());
                }
                if (CustomerAddressType.RESIDENCE_ADDRESS.getDesc().equals(customerAddressDto.getAddressType())
                        && StringUtils.isBlank(applyInfo.getResidentialDetailAddress())) {
                    applyInfo.setResidentialAddress(StringUtils.join(new String[]{customerAddressDto.getProvince(),
                            customerAddressDto.getCity(), customerAddressDto.getCountryTown()}, " "));
                    applyInfo.setResidentialDetailAddress(customerAddressDto.getAddress());
                }
            }
        }
        List<CustomerContactInfo> customerContactDtoList = customer.getContactList();
        if (CollectionUtils.isNotEmpty(customerContactDtoList)) {
            for (CustomerContactInfo contactInfo : customerContactDtoList) {
                if (contactInfo.getContactOrder() == 1 && StringUtils.isBlank(applyInfo.getCloseMobile())) {
                    applyInfo.setCloseName(contactInfo.getContactName());
                    applyInfo.setCloseMobile(contactInfo.getContactMobile());
                }
                if (contactInfo.getContactOrder() == 2 && StringUtils.isBlank(applyInfo.getCommonMobile())) {
                    applyInfo.setCommonName(contactInfo.getContactName());
                    applyInfo.setCommonMobile(contactInfo.getContactMobile());
                }
            }
        }
        return applyInfo;
    }

}
