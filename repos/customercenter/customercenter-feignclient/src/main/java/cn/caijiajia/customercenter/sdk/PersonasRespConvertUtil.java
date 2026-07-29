package cn.caijiajia.customercenter.sdk;

import cn.caijiajia.card.common.resp.UserCertificateHashResp;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.customercenter.base.enums.CertificateType;
import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.enums.CustomerStatusEnum;
import cn.caijiajia.customercenter.base.enums.MobileTypeEnum;
import cn.caijiajia.customercenter.base.req.CustomerSupplementDto;
import cn.caijiajia.customercenter.base.req.address.CustomerParseAddressInfoReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerCollectionLatestReq;
import cn.caijiajia.customercenter.base.resp.CheckAddressInfoResp;
import cn.caijiajia.customercenter.base.resp.CustomerCollectionDto;
import cn.caijiajia.customercenter.base.resp.CustomerHashDto;
import cn.caijiajia.customercenter.base.resp.address.CustomerParseAddressInfoResp;
import cn.caijiajia.customercenter.base.resp.customer.*;
import cn.caijiajia.customercenter.base.resp.customer.property.CustomerCompanyDto;
import cn.caijiajia.personas.common.bo.SupplementInfoBo;
import cn.caijiajia.personas.common.enums.ParseTypeEnum;
import cn.caijiajia.personas.common.req.ParseAddressInfoReq;
import cn.caijiajia.personas.common.req.QueryLatestForm;
import cn.caijiajia.personas.common.resp.*;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.utils.DateUtils;
import org.springframework.beans.BeanUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 将customercenter接口返回的结果转换为personas的response结构
 *
 * @author 付晓飞
 * @date 2024/10/28 11:02
 */
@Slf4j
class PersonasRespConvertUtil {

    /**
     * 将CustomerMainDto对象转换为CustomerInfoRes对象。
     *
     * @param mainDto 客户主信息对象，包含客户基本信息。
     * @return CustomerInfoRes对象，包含从customerMainDto转换而来的客户信息。
     */
    static CustomerInfoRes convertToCustomerInfoRes(CustomerMainDto mainDto) {
        if (mainDto == null) {
            return null;
        }
        CustomerInfoRes customerInfoRes = CustomerInfoRes.builder()
                .uid(mainDto.getUid())
                .customerNo(mainDto.getCustomerNo())
                .mobile(mainDto.getLatestMobile())
                .name(mainDto.getName())
                .identificationNo(mainDto.getCertificateNo())
                .status(mainDto.getStatus())
                .createdAt(mainDto.getCreatedAt())
                .updatedAt(mainDto.getUpdatedAt())
                .build();
        if (!CustomerStatusEnum.CLOSED.name().equals(mainDto.getStatus())) {
            // 按照personas逻辑，如果状态不为注销，则不设置状态。
            customerInfoRes.setStatus(null);
        }
        return customerInfoRes;
    }

    /**
     * 将CustomerMainDto对象转换为UserRealInfo对象。
     *
     * @param mainDto 客户主信息对象，包含客户基本信息。
     * @return UserRealInfo对象，包含从customerMainDto转换而来的用户实名信息。
     */
    static UserRealInfo convertToUserRealInfo(CustomerMainDto mainDto) {
        if (mainDto == null || !mainDto.getRealname() || StringUtils.equals(mainDto.getStatus(), CustomerStatusEnum.CLOSED.name())) {
            return null;
        }
        return UserRealInfo.builder()
                .uid(mainDto.getUid())
                .uname(mainDto.getName())
                .certificateNo(mainDto.getCertificateNo())
                .certificateType(1)
                .build();
    }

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
            resp.setResidenceStatus(mainDto.getResidenceStatus());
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

    /**
     * 将客户信息转换为personas 的客户信息
     *
     * @param customer 客户信息
     * @return 客户信息
     */
    static CustomerInfoRes convertToCustomerInfoRes(CustomerInfoDto customer) {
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
    static UserRealInfo convertToUserRealInfo(CustomerInfoDto customer) {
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
     * idCardFront，和idCardBack去影像系统中拿最新的。
     * 以后要推动改造，不能用进件信息里面的idCardFront，和idCardBack
     */
//    private void handleIdCard(UserApplyInfoResp userApplyInfoResp) {
//        // 需要的时候再查询，减少对影像系统的压力。
//        if (Objects.equals(configs.getIdCardId(), 1)) {
//            IdcardImageResp lastIdCardPhoto = imagedataFeignClient.getLastIdCardPhoto(userApplyInfoResp.getUid());
//            if (lastIdCardPhoto != null) {
//                userApplyInfoResp.setIdCardFront(lastIdCardPhoto.getIdcardFront());
//                userApplyInfoResp.setIdCardBack(lastIdCardPhoto.getIdcardBack());
//            }
//        } else if (Objects.equals(configs.getIdCardId(), 2)) {
//            // 切2的时候，一定要是全量双写。
//            //要求使用方判断，如果为空就兜底去影像系统获取。
//            //这里清空，就让他始终走兜底逻辑。
//            userApplyInfoResp.setIdCardFront(null);
//            userApplyInfoResp.setIdCardBack(null);
//        } else if (Objects.equals(configs.getIdCardId(), 3)) {
//            // 超时重试优化
//            try {
//                log.info("开始异步访问imagedata");
//                Future<IdcardImageResp> submitResult = taskExecutorForQueryImage.submit(() -> imagedataFeignClient.getLastIdCardPhoto(userApplyInfoResp.getUid()));
//                IdcardImageResp idcardImageResp = submitResult.get(1, TimeUnit.SECONDS);
//                log.info("异步访问imagedata结束");
//                if(idcardImageResp != null){
//                    userApplyInfoResp.setIdCardFront(idcardImageResp.getIdcardFront());
//                    userApplyInfoResp.setIdCardBack(idcardImageResp.getIdcardBack());
//                }
//            }catch (Exception e){
//                log.info("查询imagedata失败", e);
//                IdcardImageResp lastIdCardPhoto = imagedataFeignClient.getLastIdCardPhoto(userApplyInfoResp.getUid());
//                if (lastIdCardPhoto != null) {
//                    userApplyInfoResp.setIdCardFront(lastIdCardPhoto.getIdcardFront());
//                    userApplyInfoResp.setIdCardBack(lastIdCardPhoto.getIdcardBack());
//                }
//                log.info("查询imagedata重试结束！");
//            }
//        }
//    }

    /**
     * 处理联系人列表，过滤出最新的联系人信息
     *
     * @param customerContactDtoList 联系人列表
     * @return 第一到第四联系人信息
     */
    public static UserContactInfoResp handleContactListAndConvert(List<CustomerContactDto> customerContactDtoList) {
        if (org.springframework.util.CollectionUtils.isEmpty(customerContactDtoList)) {
            return null;
        }
        // 按照联系人顺序分组
        Map<Byte, List<CustomerContactDto>> customerContactMap = customerContactDtoList.stream()
                .collect(Collectors.groupingBy(CustomerContactDto::getContactOrder));
        UserContactInfoResp userContactInfoResp = new UserContactInfoResp();
        userContactInfoResp.setUid(customerContactDtoList.get(0).getUid());
        List<CustomerContactDto> lastCustomerContactList = Lists.newArrayList();
        // 第一联系人
        List<CustomerContactDto> firstCustomerContactList = customerContactMap.get((byte) 1);
        CustomerContactDto lastFirstContact = filterLastContact(firstCustomerContactList);
        if (Objects.nonNull(lastFirstContact)) {
            userContactInfoResp.setContactNbrFst(lastFirstContact.getContactMobile());
            userContactInfoResp.setContactNameFst(lastFirstContact.getContactName());
            userContactInfoResp.setContactRelFst(lastFirstContact.getContactRelation().getDesc());
            userContactInfoResp.setInfoTypeFst(lastFirstContact.getContactSourceType());
            lastCustomerContactList.add(lastFirstContact);
        }
        // 第二联系人
        List<CustomerContactDto> secondCustomerContactList = customerContactMap.get((byte) 2);
        CustomerContactDto lastSecondContact = filterLastContact(secondCustomerContactList);
        if (Objects.nonNull(lastSecondContact)) {
            userContactInfoResp.setContactNbrSec(lastSecondContact.getContactMobile());
            userContactInfoResp.setContactNameSec(lastSecondContact.getContactName());
            userContactInfoResp.setContactRelSec(lastSecondContact.getContactRelation().getDesc());
            userContactInfoResp.setInfoTypeSec(lastSecondContact.getContactSourceType());
            lastCustomerContactList.add(lastSecondContact);
        }
        // 第三联系人
        List<CustomerContactDto> thirdCustomerContactList = customerContactMap.get((byte) 3);
        CustomerContactDto lastThirdContact = filterLastContact(thirdCustomerContactList);
        if (Objects.nonNull(lastThirdContact)) {
            userContactInfoResp.setContactNbrThd(lastThirdContact.getContactMobile());
            userContactInfoResp.setContactNameThd(lastThirdContact.getContactName());
            userContactInfoResp.setContactRelThd(lastThirdContact.getContactRelation().getDesc());
            userContactInfoResp.setInfoTypeThd(lastThirdContact.getContactSourceType());
            lastCustomerContactList.add(lastThirdContact);
        }
        // 第四联系人
        List<CustomerContactDto> fourthCustomerContactList = customerContactMap.get((byte) 4);
        CustomerContactDto lastFourthContact = filterLastContact(fourthCustomerContactList);
        if (Objects.nonNull(lastFourthContact)) {
            userContactInfoResp.setContactNbrFor(lastFourthContact.getContactMobile());
            userContactInfoResp.setContactNameFor(lastFourthContact.getContactName());
            userContactInfoResp.setContactRelFor(lastFourthContact.getContactRelation().getDesc());
            userContactInfoResp.setInfoTypeFor(lastFourthContact.getContactSourceType());
            lastCustomerContactList.add(lastFourthContact);
        }
        // 从最新的第一到第四联系人列表中获取创建和更新时间
        fillCreatedUpdatedTime(lastCustomerContactList, userContactInfoResp);
        return userContactInfoResp;
    }

    /**
     * 填充创建时间和更新时间
     *
     * @param lastCustomerContactList 最新第一到第四联系人列表
     * @param userContactInfoResp     返回的联系人信息
     */
    private static void fillCreatedUpdatedTime(List<CustomerContactDto> lastCustomerContactList, UserContactInfoResp userContactInfoResp) {
        CustomerContactDto oldCustomerContact = lastCustomerContactList.stream()
                .min(Comparator.comparing(CustomerContactDto::getCreatedAt))
                .orElse(null);
        if (Objects.nonNull(oldCustomerContact)) {
            userContactInfoResp.setCreatedAt(oldCustomerContact.getCreatedAt());
        }
        CustomerContactDto lastCustomerContact = lastCustomerContactList.stream()
                .max(Comparator.comparing(CustomerContactDto::getUpdatedAt))
                .orElse(null);
        if (Objects.nonNull(lastCustomerContact)) {
            userContactInfoResp.setUpdatedAt(lastCustomerContact.getUpdatedAt());
        }
    }

    /**
     * 筛选出最新的联系人
     *
     * @param customerContactDtos 联系人列表
     * @return 最新的联系人信息
     */
    private static CustomerContactDto filterLastContact(List<CustomerContactDto> customerContactDtos) {
        if (org.springframework.util.CollectionUtils.isEmpty(customerContactDtos)) {
            return null;
        }
        return customerContactDtos.stream()
                .max(Comparator.comparing(CustomerContactDto::getCreatedAt))
                .orElse(null);
    }


    /**
     * 转化客户补件信息列表
     *
     * @param customerSupplementDtoList cc返回的补件信息列表
     * @return 转化后的补件信息列表
     */
    public static List<SupplementInfoBo> convertSupplementInfoList(List<CustomerSupplementDto> customerSupplementDtoList) {
        List<SupplementInfoBo> supplementInfoBos = Lists.newArrayList();
        for (CustomerSupplementDto customerSupplementDto : customerSupplementDtoList) {
            SupplementInfoBo supplementInfoBo = new SupplementInfoBo();
            BeanUtils.copyProperties(customerSupplementDto, supplementInfoBo);
            supplementInfoBos.add(supplementInfoBo);
        }
        return supplementInfoBos;
    }


    /**
     * 用户企业信息转化
     *
     * @param customerCompanyDto 企业信息
     * @return 转化后的企业信息map
     */
    public static Map<String, Object> convertCustomerCompany(CustomerCompanyDto customerCompanyDto) {
        Map<String, Object> customerCompany = Maps.newHashMap();
        // 企业名称
        customerCompany.put("reqEntName", customerCompanyDto.getCompanyName());

        customerCompany.put("entName", customerCompanyDto.getCompanyName());
        customerCompany.put("entNameOcr", customerCompanyDto.getCompanyName());
        // 社会统一信用代码
        customerCompany.put("reqCreditCode", customerCompanyDto.getUnifiedSocialCreditCode());
        customerCompany.put("creditCode", customerCompanyDto.getUnifiedSocialCreditCode());
        customerCompany.put("creditCodeOcr", customerCompanyDto.getUnifiedSocialCreditCode());
        // 登记状态
        customerCompany.put("entStatus", customerCompanyDto.getRegisterStatus());

        // todo 开业日期和经营结束日期是从personas平迁过来的，这个包下面的DateUtils返回的时区是美国的，所以这块在后期专项治理的时候需要改造
        // 开业日期
        customerCompany.put("esDate", Objects.isNull(customerCompanyDto.getEstablishDate()) ?
                null : DateUtils.formatDate(customerCompanyDto.getEstablishDate(), "yyyy-MM-dd HH:mm:ss"));
        // 经营结束日期
        customerCompany.put("openTo", Objects.isNull(customerCompanyDto.getExpireDate()) ?
                null : DateUtils.formatDate(customerCompanyDto.getExpireDate(), "yyyy-MM-dd HH:mm:ss"));

        // 行业门类代码
        customerCompany.put("industryPhyCode", customerCompanyDto.getIndustryCode());
        // 国民经济行业代码
        customerCompany.put("industryCode", customerCompanyDto.getIndustry());
        // 法人姓名
        customerCompany.put("frName", customerCompanyDto.getLegalName());

        return customerCompany;
    }

    /**
     * 客户地址解析信息返回转换，源:CustomerParseAddressInfoResp 目标:ParseUserAddressInfoResp
     *
     * @param customerParseAddressInfoResp 客户地址解析信息
     * @return 老客户中心客户地址信息
     */
    static ParseUserAddressInfoResp convertParseAddressResp(CustomerParseAddressInfoResp customerParseAddressInfoResp) {
        ParseUserAddressInfoResp parseAddressInfoResp = new ParseUserAddressInfoResp();
        if (Objects.isNull(customerParseAddressInfoResp)) return parseAddressInfoResp;

        parseAddressInfoResp.setUid(customerParseAddressInfoResp.getUid());
        parseAddressInfoResp.setParseType(ParseTypeEnum.getByCode(customerParseAddressInfoResp.getParseType().getCode()));
        parseAddressInfoResp.setParseValue(customerParseAddressInfoResp.getParseValue());
        parseAddressInfoResp.setIdCardNo(customerParseAddressInfoResp.getIdCardNo());
        parseAddressInfoResp.setIdCardAddress(customerParseAddressInfoResp.getIdCardAddress());
        parseAddressInfoResp.setMobile(customerParseAddressInfoResp.getMobile());
        parseAddressInfoResp.setCompanyName(customerParseAddressInfoResp.getCompanyName());
        parseAddressInfoResp.setIp(customerParseAddressInfoResp.getIp());
        parseAddressInfoResp.setLbsAddress(customerParseAddressInfoResp.getLbsAddress());
        parseAddressInfoResp.setUserCheckAddress(customerParseAddressInfoResp.getUserCheckAddress());
        parseAddressInfoResp.setNetworkProxyAddress(customerParseAddressInfoResp.getNetworkProxyAddress());
        parseAddressInfoResp.setProvinceName(customerParseAddressInfoResp.getProvinceName());
        parseAddressInfoResp.setProvinceCode(customerParseAddressInfoResp.getProvinceCode());
        parseAddressInfoResp.setCityName(customerParseAddressInfoResp.getCityName());
        parseAddressInfoResp.setCityCode(customerParseAddressInfoResp.getCityCode());
        parseAddressInfoResp.setDistrictName(customerParseAddressInfoResp.getDistrictName());
        parseAddressInfoResp.setDistrictCode(customerParseAddressInfoResp.getDistrictCode());
        parseAddressInfoResp.setAddress(customerParseAddressInfoResp.getAddress());
        parseAddressInfoResp.setSuccess(customerParseAddressInfoResp.getSuccess());

        return parseAddressInfoResp;
    }

    /**
     * 地址解析信息请求转换，源:ParseAddressInfoReq 目标:CustomerParseAddressInfoReq
     *
     * @param parseAddressInfoReq 客户地址解析信息
     * @return 新客户中心地址解析请求
     */
    static CustomerParseAddressInfoReq convertParseAddressReq(ParseAddressInfoReq parseAddressInfoReq) {
        CustomerParseAddressInfoReq customerParseAddressInfoReq = new CustomerParseAddressInfoReq();
        if (Objects.isNull(parseAddressInfoReq)) return customerParseAddressInfoReq;

        customerParseAddressInfoReq.setParseType(parseAddressInfoReq.getParseType());
        customerParseAddressInfoReq.setParseValue(parseAddressInfoReq.getParseValue());

        return customerParseAddressInfoReq;
    }

    /**
     * 客户hash信息转换，源:CustomerHashDto 目标:UserHashResp
     *
     * @param customerHashDto 客户hash信息
     * @return 老客户中心hash信息
     */
    static UserHashResp convertUserHash(CustomerHashDto customerHashDto) {
        UserHashResp userHashResp = new UserHashResp();
        if (Objects.isNull(customerHashDto)) return userHashResp;

        userHashResp.setUid(customerHashDto.getUid());
        userHashResp.setCertificateNo(customerHashDto.getCertificateNo());
        userHashResp.setCertificateNoHash(customerHashDto.getCertificateNoMd5());
        userHashResp.setMobile(customerHashDto.getMobile());
        userHashResp.setMobileHash(customerHashDto.getMobileMd5());
        userHashResp.setName(customerHashDto.getName());
        userHashResp.setMobileCertificateNoHash(customerHashDto.getMobileCertificateNoMd5());
        userHashResp.setCertificateNoMobileHash(customerHashDto.getCertificateNoMobileMd5());
        userHashResp.setNameMobileHash(customerHashDto.getNameMobileMd5());
        userHashResp.setNameCertificateNoHash(customerHashDto.getNameCertificateNoMd5());
        userHashResp.setMobileCertificateNoNameHash(customerHashDto.getMobileCertificateNoNameMd5());
        userHashResp.setCertificateNoSha256(customerHashDto.getCertificateNoSha256());
        userHashResp.setUpdatedAt(customerHashDto.getUpdatedAt());
        userHashResp.setCreatedAt(customerHashDto.getCreatedAt());

        return userHashResp;
    }

    /**
     * 客户hash信息转换，源:CustomerHashDto 目标:UserCertificateHashResp
     *
     * @param customerHashDto 客户hash信息
     * @return 老客户中心hash信息
     */
    static UserCertificateHashResp convertUserCertificateHash(CustomerHashDto customerHashDto) {
        UserCertificateHashResp userHashResp = new UserCertificateHashResp();
        if (Objects.isNull(customerHashDto)) return userHashResp;

        userHashResp.setUid(customerHashDto.getUid());
        userHashResp.setCertificateNo(customerHashDto.getCertificateNo());
        userHashResp.setCertificateNoHash(customerHashDto.getCertificateNoMd5());
        userHashResp.setMobile(customerHashDto.getMobile());
        userHashResp.setMobileHash(customerHashDto.getMobileMd5());
        userHashResp.setMobileCertificateNoHash(customerHashDto.getMobileCertificateNoMd5());
        userHashResp.setUpdatedAt(customerHashDto.getUpdatedAt());
        userHashResp.setCreatedAt(customerHashDto.getCreatedAt());

        return userHashResp;
    }

    /**
     * 查找手机号请求转换，源:QueryLatestForm 目标:CustomerCollectionLatestReq
     *
     * @param queryLatestForm 客户查找手机号请求
     * @return 新客户中心请求
     */
    static CustomerCollectionLatestReq convertQueryLatestForm(QueryLatestForm queryLatestForm) {
        CustomerCollectionLatestReq customerCollectionLatestReq = new CustomerCollectionLatestReq();
        if (Objects.isNull(queryLatestForm)) return customerCollectionLatestReq;

        customerCollectionLatestReq.setUidList(queryLatestForm.getUids());
        customerCollectionLatestReq.setQuerySystem(queryLatestForm.getQuerySystem());
        customerCollectionLatestReq.setUseScene(queryLatestForm.getUseScene());

        return customerCollectionLatestReq;
    }

    /**
     * 查找手机号返回转换，源:CustomerCollectionDto 目标:ConstactResponse
     *
     * @param customerCollectionDto 客户查找手机号返回
     * @return 老客户中心返回
     */
    static ConstactResponse convertQueryLatestResp(CustomerCollectionDto customerCollectionDto) {
        ConstactResponse constactResponse = new ConstactResponse();
        if (Objects.isNull(customerCollectionDto)) return constactResponse;

        constactResponse.setId(customerCollectionDto.getId());
        constactResponse.setUid(customerCollectionDto.getUid());
        constactResponse.setPhone(customerCollectionDto.getPhone());
        constactResponse.setPhoneType(customerCollectionDto.getPhoneType());
        constactResponse.setSourceScene(customerCollectionDto.getSourceScene());
        constactResponse.setSourceSystem(customerCollectionDto.getSourceSystem());
        constactResponse.setUseRelation(customerCollectionDto.getUseRelation());
        constactResponse.setUseName(customerCollectionDto.getUseName());
        constactResponse.setExtendInfo(customerCollectionDto.getExtendInfo());
        constactResponse.setCreatedAt(customerCollectionDto.getCreatedAt());
        constactResponse.setUpdatedAt(customerCollectionDto.getUpdatedAt());

        return constactResponse;
    }

    /**
     * 地址校验是否包含乡村返回体转换，源:CheckAddressInfoResp 目标:UserAddressInfoResp
     *
     * @param checkAddressInfoResp 客户查找手机号返回
     * @return 老客户中心返回
     */
    static UserAddressInfoResp convertCheckAddressInfoResp(CheckAddressInfoResp checkAddressInfoResp) {
        UserAddressInfoResp userAddressInfoResp = new UserAddressInfoResp();
        if (Objects.isNull(checkAddressInfoResp)) return userAddressInfoResp;
        userAddressInfoResp.setIdAddIsVillage(checkAddressInfoResp.isIdCardIsVillage());
        userAddressInfoResp.setLbsIsVillage(checkAddressInfoResp.isLbsIsVillage());
        return userAddressInfoResp;
    }

    /**
     * 客户信息转换，源:CustomerMainDto 目标:UserRealInfo
     *
     * @param customerMainDto 客户信息
     * @return 老客户中心客户信息
     */
    static UserRealInfo convertUserRealInfo(CustomerMainDto customerMainDto) {
        UserRealInfo userRealInfo = new UserRealInfo();
        if (Objects.isNull(customerMainDto)) return userRealInfo;
        userRealInfo.setUid(customerMainDto.getUid());
        userRealInfo.setUname(customerMainDto.getName());
        userRealInfo.setCertificateNo(customerMainDto.getCertificateNo());
        //目前只有身份证,代码为1
        if (CertificateType.ID_CARD.getDesc().equals(customerMainDto.getCertificateType())) {
            userRealInfo.setCertificateType(1);
        }
        userRealInfo.setMobile(customerMainDto.getLatestMobile());
        return userRealInfo;
    }
}
