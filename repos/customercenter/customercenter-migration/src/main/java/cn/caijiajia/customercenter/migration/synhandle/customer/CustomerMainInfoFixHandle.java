package cn.caijiajia.customercenter.migration.synhandle.customer;

import cn.caijiajia.customercenter.base.aspect.ChannelConvertAspect;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.util.DateStyle;
import cn.caijiajia.customercenter.base.util.DateUtil;
import cn.caijiajia.customercenter.customer.po.CustomerAddressInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerAddressInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import cn.caijiajia.customercenter.migration.personas.mapper.UserApplyChannelInfoMapper;
import cn.caijiajia.customercenter.migration.personas.mapper.UserApplyInfoMapper;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyChannelInfo;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyInfo;
import cn.caijiajia.customercenter.migration.synservice.UserApplyInfoParse;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static cn.caijiajia.customercenter.migration.synhandle.customer.UserApplyInfoSynHandle.parseAndSetAddresses;

/**
 * 客户主数据修复
 *
 * @author 付晓飞
 * @date 2024/9/12 上午10:37
 */
@Slf4j
@Component
public class CustomerMainInfoFixHandle implements IDataSynHandle<CustomerMainInfoFixHandle.CustomerMainInfoSyn> {

    @Resource
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Resource
    private UserApplyInfoMapper userApplyInfoMapper;

    @Resource
    private UserApplyInfoSynHandle userApplyInfoSynHandle;

    @Resource
    private CommonConfigs commonConfigs;

    @Resource
    private UserApplyChannelInfoMapper userApplyChannelInfoMapper;

    @Resource
    private UserApplyChannelInfoSynHandle userApplyChannelInfoSynHandle;

    @Resource
    private CustomerAddressInfoRepo customerAddressInfoRepo;

    // 二十年
    private final static long twenty_years = 20L * 366 * 24 * 60 * 60 * 1000;

    @Override
    public List<CustomerMainInfoSyn> fetchData(Long minId, Long maxId) {
        Condition<CustomerMainInfo> condition = new Condition<>(CustomerMainInfo.class);
        condition.and().andLessThanEqual(CustomerMainInfo::getId, maxId);
        condition.and().andGreaterThanEqual(CustomerMainInfo::getId, minId);
        List<CustomerMainInfo> all = customerMainInfoRepo.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(all)) {
            return new ArrayList<>(0);
        }
        return all.stream().map(CustomerMainInfoSyn::new).collect(Collectors.toList());
    }

    @Override
    public boolean synData(CustomerMainInfoSyn data) throws SkipSynException {
        CustomerMainInfo mainInfo = data.getCustomerMainInfo();
        if (mainInfo == null) {
            return true;
        }
        UserApplyInfo userApplyInfo = getUserApplyInfo(mainInfo);
        List<UserApplyChannelInfo> applyChannelInfos = getUserApplyChannelInfos(mainInfo);
        // 亲密联系人、一般联系人修复
        userApplyInfoSynHandle.processContactInfo(userApplyInfo, mainInfo.getCustomerNo(), getChannel(userApplyInfo.getChannel()));
        // 最新进件地址信息、居住地址、婚姻、邮箱修复
        addressFix(userApplyInfo, applyChannelInfos, mainInfo);
        mainInfo.setMarriage(userApplyInfo.getMarriage());
        mainInfo.setEmail(userApplyInfo.getEmail());
        // 学历信息修复
        mainInfo.setHighestAcademic(UserApplyInfoParse.parseAcademic(userApplyInfo.getAcademic()));
        // 证件有效期修复
        cardValidDateFix(mainInfo, userApplyInfo);
        customerMainInfoRepo.updateByPrimaryKeyHints(mainInfo, new Hints<CustomerMainInfo>().ignoreNullValue(false));
        return true;
    }

    /**
     * 最新进件地址信息、居住地址修复
     *
     * @param applyInfo             申请信息
     * @param applyChannelInfos     渠道信息
     * @param mainInfo              客户主信息
     */
    private void addressFix(UserApplyInfo applyInfo, List<UserApplyChannelInfo> applyChannelInfos, CustomerMainInfo mainInfo) {
        String customerNo = mainInfo.getCustomerNo();
        String address = applyInfo.getAddress();
        if (address == null && StringUtils.isBlank(applyInfo.getResidentialDetailAddress())) {
            return;
        }
        String uid = applyInfo.getUid();
        Map<String, List<CustomerAddressInfo>> addressInfoMap = new HashMap<>();
        List<CustomerAddressInfo> addressInfos = customerAddressInfoRepo.findAll(uid, null);
        if (CollectionUtils.isNotEmpty(addressInfos)) {
            addressInfoMap = addressInfos.stream().collect(Collectors.groupingBy(CustomerAddressInfo::getAddressType));
        }
        String channel = getChannel(applyInfo.getChannel());
        CustomerAddressInfo applyAddress = null;
        List<CustomerAddressInfo> toSave = new ArrayList<>(2);
        if (address != null) {
            applyAddress = applyAddressSave(applyInfo, applyChannelInfos, customerNo, addressInfoMap, channel);
            if (applyAddress.getId() == null) {
                toSave.add(applyAddress);
            }
        }
        CustomerAddressInfo residenceAddress = null;
        if (StringUtils.isNotBlank(applyInfo.getResidentialDetailAddress())) {
            residenceAddress = residenceAddressSave(applyInfo, applyChannelInfos, customerNo, addressInfoMap, channel);
            if (residenceAddress.getId() == null) {
                toSave.add(residenceAddress);
            }
        }
        if (CollectionUtils.isNotEmpty(toSave)) {
            customerAddressInfoRepo.saveAllByHints(toSave, new Hints<CustomerAddressInfo>().ignoreNullValue(true));
        }
        if (applyAddress != null) {
            mainInfo.setApplyAddressId(applyAddress.getId());
        } else {
            mainInfo.setApplyAddressId(null);
        }
        if (residenceAddress != null) {
            mainInfo.setResidenceAddressId(residenceAddress.getId());
        } else {
            mainInfo.setResidenceAddressId(null);
        }
    }

    private CustomerAddressInfo residenceAddressSave(UserApplyInfo applyInfo,
                                                     List<UserApplyChannelInfo> applyChannelInfos,
                                                     String customerNo,
                                                     Map<String, List<CustomerAddressInfo>> addressInfoMap,
                                                     String channel) {
        String address = applyInfo.getResidentialDetailAddress();
        String uid = applyInfo.getUid();
        AtomicReference<String> channelAtomic = new AtomicReference<>(channel);
        // 进件地址
        String desc = CustomerAddressType.RESIDENCE_ADDRESS.getDesc();
        if (CollectionUtils.isNotEmpty(applyChannelInfos)) {
            Optional<UserApplyChannelInfo> applyChannelInfo = applyChannelInfos.stream()
                    .filter(channelInfo -> StringUtils.equals(channelInfo.getResidentialDetailAddress(), address)
                    && StringUtils.equals(channelInfo.getResidentialAddress(), applyInfo.getResidentialAddress())).findFirst();
            applyChannelInfo.ifPresent(item -> channelAtomic.set(getChannel(item.getChannel())));
        }
        CustomerAddressInfo residenceAddress = CustomerAddressInfo.builder()
                .customerNo(customerNo)
                .channel(channelAtomic.get())
                .uid(uid)
                .addressType(desc)
                .address(address)
                .createdAt(applyInfo.getCreatedAt())
                .updatedAt(applyInfo.getUpdatedAt())
                .build();
        if (StringUtils.isNotBlank(applyInfo.getResidentialAddress())) {
            parseAndSetAddresses(applyInfo.getResidentialAddress(), residenceAddress);
        }
        if (addressInfoMap.containsKey(desc)) {
            for (CustomerAddressInfo addressInfo : addressInfoMap.get(desc)) {
                if (StringUtils.equals(addressInfo.getAddress(), residenceAddress.getAddress())
                        && StringUtils.equals(addressInfo.getCity(), residenceAddress.getCity())
                        && StringUtils.equals(addressInfo.getProvince(), residenceAddress.getProvince())
                        && StringUtils.equals(addressInfo.getCountryTown(), residenceAddress.getCountryTown())
                        && StringUtils.equals(addressInfo.getChannel(), channelAtomic.get())) {
                    return addressInfo;
                }
            }
        }
        return residenceAddress;
    }

    private List<UserApplyChannelInfo> getUserApplyChannelInfos(CustomerMainInfo mainInfo) {
        Condition<UserApplyChannelInfo> condition2 = new Condition<>(UserApplyChannelInfo.class);
        condition2.and().andEqual(UserApplyChannelInfo::getUid, mainInfo.getUid());
        return userApplyChannelInfoMapper.findAllByCondition(condition2);
    }

    private UserApplyInfo getUserApplyInfo(CustomerMainInfo mainInfo) {
        Condition<UserApplyInfo> condition = new Condition<>(UserApplyInfo.class);
        condition.and().andEqual(UserApplyInfo::getUid, mainInfo.getUid());
        return userApplyInfoMapper.findOne(condition);
    }

    /**
     * 联系方式修复
     */
    private void processContactInfo(CustomerMainInfo mainInfo, UserApplyInfo userApplyInfo, List<UserApplyChannelInfo> applyChannelInfos) {
        if (userApplyInfo != null) {
            String channel = ChannelConvertAspect.channelConvert(userApplyInfo.getChannel(), commonConfigs.getChannelConvertMapper());
            if (StringUtils.isBlank(channel)) {
                channel = "HB";
            }
            userApplyInfoSynHandle.processContact(userApplyInfo, mainInfo.getCustomerNo(), channel);
        }
        if (CollectionUtils.isNotEmpty(applyChannelInfos)) {
            applyChannelInfos.forEach(item -> {
                String channel = ChannelConvertAspect.channelConvert(item.getChannel(), commonConfigs.getChannelConvertMapper());
                if (StringUtils.isBlank(channel)) {
                    channel = "HB";
                }
                userApplyChannelInfoSynHandle.processContact(item, mainInfo.getCustomerNo(), channel);
            });
        }
    }

    /**
     * 处理用户申请信息中的地址数据，将地址信息转换为CustomerAddressInfo对象并保存。
     *
     * @param applyInfo  用户申请信息，包含地址相关字段。
     * @param customerNo 客户编号，用于标识地址所属的客户。
     * @param channel
     */
    public CustomerAddressInfo applyAddressSave(UserApplyInfo applyInfo,
                                                List<UserApplyChannelInfo> applyChannelInfos,
                                                String customerNo,
                                                Map<String, List<CustomerAddressInfo>> addressInfoMap,
                                                String channel) {
        String address = applyInfo.getAddress();
        String uid = applyInfo.getUid();
        AtomicReference<String> channelAtomic = new AtomicReference<>(channel);
        // 进件地址
        String desc = CustomerAddressType.APPLY_LBS_ADDRESS.getDesc();
        if (CollectionUtils.isNotEmpty(applyChannelInfos)) {
            Optional<UserApplyChannelInfo> applyChannelInfo = applyChannelInfos.stream()
                    .filter(channelInfo -> StringUtils.equals(channelInfo.getAddress(), applyInfo.getAddress())
                        && StringUtils.equals(channelInfo.getCity(), applyInfo.getCity())
                        && StringUtils.equals(channelInfo.getProvince(), applyInfo.getProvince())
                        && StringUtils.equals(channelInfo.getCountryTown(), applyInfo.getCountryTown())
                        && StringUtils.equals(channelInfo.getParallel(), applyInfo.getParallel())
                        && StringUtils.equals(channelInfo.getMeridian(), applyInfo.getMeridian())).findFirst();
            applyChannelInfo.ifPresent(item -> channelAtomic.set(getChannel(item.getChannel())));
        }
        CustomerAddressInfo applyAddress = CustomerAddressInfo.builder()
                .customerNo(customerNo)
                .channel(channelAtomic.get())
                .uid(uid)
                .addressType(desc)
                .address(address)
                .city(applyInfo.getCity())
                .countryTown(applyInfo.getCountryTown())
                .province(applyInfo.getProvince())
                .latitude(applyInfo.getParallel())
                .longitude(applyInfo.getMeridian())
                .createdAt(applyInfo.getCreatedAt())
                .updatedAt(applyInfo.getUpdatedAt())
                .build();
        if (StringUtils.isBlank(applyInfo.getCity())) {
            parseAndSetAddresses(address, applyAddress);
        }
        if (addressInfoMap.containsKey(desc)) {
            for (CustomerAddressInfo addressInfo : addressInfoMap.get(desc)) {
                if (StringUtils.equals(addressInfo.getAddress(), applyAddress.getAddress())
                        && StringUtils.equals(addressInfo.getCity(), applyAddress.getCity())
                        && StringUtils.equals(addressInfo.getProvince(), applyAddress.getProvince())
                        && StringUtils.equals(addressInfo.getCountryTown(), applyAddress.getCountryTown())
                        && StringUtils.equals(addressInfo.getLatitude(), applyAddress.getLatitude())
                        && StringUtils.equals(addressInfo.getLongitude(), applyAddress.getLongitude())
                        && StringUtils.equals(addressInfo.getChannel(), channelAtomic.get())) {
                    return addressInfo;
                }
            }
        }
        return applyAddress;
    }


    /**
     * 证件有效期修复
     * @param mainInfo 客户主数据
     */
    protected void cardValidDateFix(CustomerMainInfo mainInfo, UserApplyInfo data) {
        if (StringUtils.isBlank(data.getCardValidDate())) {
            if (StringUtils.isNotBlank(data.getCardValidDateEnd())) {
                String validTo = data.getCardValidDateEnd();
                if (StringUtils.isNotBlank(validTo) && !validTo.contains("长期")) {
                    try {
                        Date date = DateUtil.parseDate(validTo, DateStyle.YYYY_MM_DD1);
                        mainInfo.setCertificateValidTo(DateUtil.dateFormat(date, DateStyle.YYYY_MM_DD1));
                    } catch (Exception e) {
                        mainInfo.setCertificateValidTo(dateStrConvert(validTo, DateStyle.YYYY_MM_DD1));
                    }
                } else if (StringUtils.contains(validTo, "长期")) {
                    mainInfo.setCertificateValidTo("长期");
                }
            }
            if (StringUtils.isNotBlank(data.getCardValidDateBegin())) {
                String validFrom = data.getCardValidDateBegin();
                try {
                    Date date = DateUtil.parseDate(validFrom, DateStyle.YYYY_MM_DD1);
                    mainInfo.setCertificateValidFrom(DateUtil.dateFormat(date, DateStyle.YYYY_MM_DD1));
                } catch (Exception e) {
                    mainInfo.setCertificateValidFrom(dateStrConvert(validFrom, DateStyle.YYYY_MM_DD1));
                }
            }
            return;
        }
        if (StringUtils.contains(data.getCardValidDate(), "-")) {
            String[] split = data.getCardValidDate().split("-");
            if (split.length == 2) {
                String validFrom = split[0];
                String validTo = split[1];
                if (StringUtils.isNotBlank(validTo) && !validTo.contains("长期")) {
                    try {
                        Date date = DateUtil.parseDate(validTo, DateStyle.YYYY_MM_DD1);
                        mainInfo.setCertificateValidTo(DateUtil.dateFormat(date, DateStyle.YYYY_MM_DD1));
                    } catch (Exception e) {
                        mainInfo.setCertificateValidTo(dateStrConvert(validTo, DateStyle.YYYY_MM_DD1));
                    }
                } else if (StringUtils.contains(validTo, "长期")) {
                    mainInfo.setCertificateValidTo("长期");
                }
                if (StringUtils.isNotBlank(validFrom)) {
                    try {
                        Date date = DateUtil.parseDate(validFrom, DateStyle.YYYY_MM_DD1);
                        mainInfo.setCertificateValidFrom(DateUtil.dateFormat(date, DateStyle.YYYY_MM_DD1));
                    } catch (Exception e) {
                        mainInfo.setCertificateValidFrom(dateStrConvert(validFrom, DateStyle.YYYY_MM_DD1));
                    }
                }
            } else if (split.length == 1) {
                log.warn("证件有效期日期格式不正确，uid为：{}, 数据为：{}", data.getUid(), data.getCardValidDate());
                if (data.getCardValidDate().endsWith("-")) {
                    String validFrom = split[0];
                    if (StringUtils.isNotBlank(validFrom)) {
                        try {
                            Date date = DateUtil.parseDate(validFrom, DateStyle.YYYY_MM_DD1);
                            mainInfo.setCertificateValidFrom(DateUtil.dateFormat(date, DateStyle.YYYY_MM_DD1));
                        } catch (Exception e) {
                            mainInfo.setCertificateValidFrom(dateStrConvert(validFrom, DateStyle.YYYY_MM_DD1));
                        }
                    }
                } else if (data.getCardValidDate().startsWith("-")) {
                    String validTo = split[0];
                    if (StringUtils.isNotBlank(validTo) && !validTo.contains("长期")) {
                        try {
                            Date date = DateUtil.parseDate(validTo, DateStyle.YYYY_MM_DD1);
                            mainInfo.setCertificateValidTo(DateUtil.dateFormat(date, DateStyle.YYYY_MM_DD1));
                        } catch (Exception e) {
                            mainInfo.setCertificateValidTo(dateStrConvert(validTo, DateStyle.YYYY_MM_DD1));
                        }
                    } else if (StringUtils.contains(validTo, "长期")) {
                        mainInfo.setCertificateValidTo("长期");
                    }
                }
            }
        }
        // 证件长期转换
        String validTo = mainInfo.getCertificateValidTo();
        if (StringUtils.isNotBlank(validTo)) {
            try {
                Date date = DateUtil.parseDate(validTo, DateStyle.YYYY_MM_DD1);
                if (date.getTime() > System.currentTimeMillis() + twenty_years) {
                    mainInfo.setCertificateValidTo("长期");
                }
            } catch (Exception e) {
                log.warn("客户证件有效期转换异常，customerNo:{},validTo:{}", mainInfo.getCustomerNo(), validTo, e);
            }

        }
    }

    /**
     * 日期字符串转换
     *
     * @param dateStr 日期字符串
     * @param toStyle 目标格式
     * @return 转换后的日期字符串
     */
    protected static String dateStrConvert(String dateStr, DateStyle toStyle) {
        try {
            Date date = DateUtil.parseDate(dateStr.trim(), DateStyle.YYYY_MM_DD, DateStyle.YYYYMMDD);
            return DateUtil.dateFormat(date, toStyle);
        } catch (UnsupportedOperationException | IllegalArgumentException ex) {
            log.info("日期字符串格式转换异常,日期字符串:{}，转换格式:{}", dateStr, toStyle.getValue());
            return dateStr;
        }
    }

    private String getChannel(String channel) {
        channel = ChannelConvertAspect.channelConvert(channel, commonConfigs.getChannelConvertMapper());
        if (StringUtils.isBlank(channel)) {
            channel = "HB";
        }
        return channel;
    }

    /**
     * 客户主数据
     */
    public static class CustomerMainInfoSyn implements ISynData {

        @Getter
        private final CustomerMainInfo customerMainInfo;

        public CustomerMainInfoSyn(CustomerMainInfo customerMainInfo) {
            this.customerMainInfo = customerMainInfo;
        }

        @Override
        public Object getId() {
            return customerMainInfo.getId();
        }

        @Override
        public String getUid() {
            return customerMainInfo.getUid();
        }
    }

}
