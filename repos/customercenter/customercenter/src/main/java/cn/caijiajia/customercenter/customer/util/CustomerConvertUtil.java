package cn.caijiajia.customercenter.customer.util;

import cn.caijiajia.customercenter.base.enums.CertificateType;
import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.enums.MobileTypeEnum;
import cn.caijiajia.customercenter.base.resp.customer.*;
import cn.caijiajia.customercenter.base.util.DateStyle;
import cn.caijiajia.customercenter.base.util.DateUtil;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.List;


/**
 * 客户信息转换工具类
 *
 * @author 陈敬轩
 * @date 2024/12/4 下午7:45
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
            resp.setNameFiltered(mainDto.getNameFiltered());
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
            resp.setIdentAddressFiltered(mainDto.getIdentificationAddress());
            resp.setCreatedAt(mainDto.getCreatedAt());
            resp.setUpdatedAt(mainDto.getUpdatedAt());
            resp.setCompanyName(mainDto.getWorkCompanyName());
            resp.setCompanyNameFiltered(mainDto.getWorkCompanyName());
            resp.setSex(mainDto.getGender());
            resp.setNation(mainDto.getNation());
            resp.setCardValidDateBegin(mainDto.getCertificateValidFrom());
            resp.setCardValidDateEnd(mainDto.getCertificateValidTo());
            if (mainDto.getIncomeLowerLimit() != null && mainDto.getIncomeUpperLimit() != null) {
                resp.setIncome((long) ((mainDto.getIncomeLowerLimit() + mainDto.getIncomeUpperLimit()) / 2));
            } else if (mainDto.getIncomeLowerLimit() != null) {
                resp.setIncome(Long.valueOf(mainDto.getIncomeLowerLimit()));
            } else if (mainDto.getIncomeUpperLimit() != null) {
                resp.setIncome(Long.valueOf(mainDto.getIncomeUpperLimit()));
            }
            resp.setIncomeLowerLimit(mainDto.getIncomeLowerLimit());
            resp.setIncomeUpperLimit(mainDto.getIncomeUpperLimit());
            if (StringUtils.isNotBlank(mainDto.getCertificateNo()) && StringUtils.equals(mainDto.getCertificateType(), CertificateType.ID_CARD.getDesc())) {
                int val = mainDto.getCertificateNo().charAt(mainDto.getCertificateNo().length() - 2) - '0';
                resp.setSex(val % 2 == 0 ? "女" : "男");
            }
            CustomerAddressDto applyAddress = mainDto.getApplyAddress();
            if (applyAddress != null) {
                resp.setAddress(applyAddress.getAddress());
                resp.setAddressFiltered(applyAddress.getAddress());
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
                    resp.setCloseNameFiltered(customerContactDto.getContactName());
                    resp.setCloseMobile(customerContactDto.getContactMobile());
                    resp.setCloseRelation(customerContactDto.getContactRelation().getDesc());
                }
                if (customerContactDto.getContactOrder() == 2 && StringUtils.isBlank(resp.getCommonMobile())) {
                    resp.setCommonName(customerContactDto.getContactName());
                    resp.setCommonNameFiltered(customerContactDto.getContactName());
                    resp.setCommonMobile(customerContactDto.getContactMobile());
                    resp.setCommonRelation(customerContactDto.getContactRelation().getDesc());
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
     *
     * @param userApplyInfo 进件信息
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

    /**
     * 解析日期
     *
     * @param validDateStr 日期字符串
     * @return 解析后的字符串
     */
    private static String parseDate(String validDateStr) {
        SimpleDateFormat sf1 = new SimpleDateFormat("yyyy.MM.dd");
        Date validDate = null;
        try {
            if (!validDateStr.contains("长期")) {
                validDate = sf1.parse(validDateStr);
                //可能原来的格式是2008.5.5,下面一句格式化成标准的2008.05.05
                validDateStr = sf1.format(validDate);
            }
        } catch (ParseException e) {
            SimpleDateFormat sf2 = new SimpleDateFormat("yyyyMMdd");
            try {
                if (!validDateStr.contains("长期")) {
                    validDate = sf2.parse(validDateStr);
                    validDateStr = sf1.format(validDate);
                }
            } catch (Exception e1) {
                log.info("saveUserApplyInfo validDate:{}", validDate);
            }
        }
        return validDateStr;
    }
}
