package cn.caijiajia.customercenter.customer.controller;

import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.util.DateStyle;
import cn.caijiajia.customercenter.base.util.DateUtil;
import cn.caijiajia.customercenter.customer.bo.UserApplyInfoBo;
import cn.caijiajia.customercenter.customer.po.*;
import cn.caijiajia.personas.common.resp.UserApplyInfoChangeLogResp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.math3.util.Pair;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Objects;

/**
 * 变更日志转换器
 *
 * @author 付晓飞
 * @date 2024/10/28 17:16
 */
@Slf4j
public class ChangeLogConvertUtil {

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
        Pair<CustomerTotalInfo, CustomerTotalInfo> pair = objectDiff(totalLast, totalCurr);
        UserApplyInfoBo userApplyInfoLast = convertToUserApplyInfo(pair.getKey());
        UserApplyInfoBo userApplyInfoCurr = convertToUserApplyInfo(pair.getValue());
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

    private static UserApplyInfoBo convertToUserApplyInfo(CustomerTotalInfo customer) {
        if (customer == null) {
            return null;
        }
        UserApplyInfoBo applyInfo = new UserApplyInfoBo();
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


    /**
     * 比较两个对象是否相等
     *
     * @param obj1  对象1
     * @param obj2  对象2
     * @return  对比结果
     */
    public static Pair<CustomerTotalInfo, CustomerTotalInfo> objectDiff(CustomerTotalInfo obj1, CustomerTotalInfo obj2) {
        CustomerTotalInfo diff1 = new CustomerTotalInfo();
        CustomerTotalInfo diff2 = new CustomerTotalInfo();
        if (obj1 == obj2) {
            return new Pair<>(diff1, diff2);
        }
        if (obj2 == null) {
            diff1 = obj1;
            return new Pair<>(diff1, diff2);
        }
        if (obj1 == null) {
            diff2 = obj2;
            return new Pair<>(diff1, diff2);
        }
        Pair<CustomerMainInfo, CustomerMainInfo> mainDiff = objectDiff(obj1.getCustomerMainInfo(), obj2.getCustomerMainInfo(), CustomerMainInfo.class);
        if (mainDiff != null) {
            diff1.setCustomerMainInfo(mainDiff.getKey());
            diff2.setCustomerMainInfo(mainDiff.getValue());
        }
        Pair<CustomerChannelInfo, CustomerChannelInfo> channelDiff = objectDiff(obj1.getCustomerChannelInfo(), obj2.getCustomerChannelInfo(), CustomerChannelInfo.class);
        if (channelDiff != null) {
            diff1.setCustomerChannelInfo(channelDiff.getKey());
            diff2.setCustomerChannelInfo(channelDiff.getValue());
        }
        Pair<CustomerEducationInfo, CustomerEducationInfo> educationDiff = objectDiff(obj1.getCustomerEducationInfo(), obj2.getCustomerEducationInfo(), CustomerEducationInfo.class);
        if (educationDiff != null) {
            diff1.setCustomerEducationInfo(educationDiff.getKey());
            diff2.setCustomerEducationInfo(educationDiff.getValue());
        }
        if (CollectionUtils.isNotEmpty(obj1.getContactList()) || CollectionUtils.isNotEmpty(obj2.getContactList())) {
            diff1.setContactList(obj1.getContactList());
            diff2.setContactList(obj2.getContactList());
        }
        if (CollectionUtils.isNotEmpty(obj1.getAddressList()) || CollectionUtils.isNotEmpty(obj2.getAddressList())) {
            diff1.setAddressList(obj1.getAddressList());
            diff2.setAddressList(obj2.getAddressList());
        }
        return new Pair<>(diff1, diff2);
    }

    private static <T> Pair<T, T> objectDiff(T obj1, T obj2, Class<T> cls) {
        if (obj1 == obj2) {
            return null;
        }
        if (obj2 == null) {
            return new Pair<>(obj1, null);
        }
        if (obj1 == null) {
            return new Pair<>(null, obj2);
        }
        Field[] fields = cls.getDeclaredFields();
        for (Field field : fields) {
            // 使得私有字段也可以访问
            field.setAccessible(true);
            Object value1;
            Object value2;
            try {
                value1 = field.get(obj1);
                value2 = field.get(obj2);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
            if (Objects.equals(value1, value2)) {
                try {
                    field.set(obj1, null);
                    field.set(obj2, null);
                } catch (IllegalAccessException e) {
                    log.warn("数据类型:{}，设置字段为null失败", obj1.getClass().getName(), e);
                }
            }
        }
        return new Pair<>(obj1, obj2);
    }
}
