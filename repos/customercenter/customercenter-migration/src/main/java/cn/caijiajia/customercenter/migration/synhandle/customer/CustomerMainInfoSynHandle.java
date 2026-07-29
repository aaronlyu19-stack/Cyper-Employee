package cn.caijiajia.customercenter.migration.synhandle.customer;

import cn.caijiajia.customercenter.base.aspect.ChannelConvertAspect;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.CustomerStatusEnum;
import cn.caijiajia.customercenter.base.enums.MobileTypeEnum;
import cn.caijiajia.customercenter.base.util.DateStyle;
import cn.caijiajia.customercenter.base.util.DateUtil;
import cn.caijiajia.customercenter.customer.po.CustomerChannelInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMobileInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerChannelInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerContactInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerMobileInfoRepo;
import cn.caijiajia.customercenter.migration.card.mapper.CardUserMapper;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import cn.caijiajia.customercenter.migration.personas.mapper.UserApplyChannelInfoMapper;
import cn.caijiajia.customercenter.migration.personas.mapper.UserApplyInfoMapper;
import cn.caijiajia.customercenter.migration.personas.mapper.UserMapper;
import cn.caijiajia.customercenter.migration.personas.po.User;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyChannelInfo;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * 客户主数据修复
 *
 * @author 付晓飞
 * @date 2024/9/12 上午10:37
 */
@Slf4j
@Component
public class CustomerMainInfoSynHandle implements IDataSynHandle<CustomerMainInfoSynHandle.CustomerMainInfoSyn> {

    @Resource
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Resource
    private CustomerChannelInfoRepo customerChannelInfoRepo;

    @Resource
    private CustomerMobileInfoRepo customerMobileInfoRepo;

    @Resource
    private CustomerContactInfoRepo customerContactInfoRepo;

    @Resource
    private UserMapper userMapper;

    @Resource
    private CardUserMapper cardUserMapper;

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

    // 二十年
    private  final static long twenty_years = 20L * 366 * 24 * 60 * 60 * 1000;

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
        // 主数据修复
//        if (mainInfoFix(mainInfo)) {
//            customerMainInfoRepo.updateByPrimaryKey(mainInfo);
//        }
        // 号码数据修复
        mobileFix(mainInfo);
        // 主数据修复
        if (cardValidDateFix(mainInfo)) {
            customerMainInfoRepo.updateByPrimaryKey(mainInfo);
        }
        // 联系方式修复
        Condition<UserApplyInfo> condition = new Condition<>(UserApplyInfo.class);
        condition.and().andEqual(UserApplyInfo::getUid, mainInfo.getUid());
        UserApplyInfo userApplyInfo = userApplyInfoMapper.findOne(condition);
        Condition<UserApplyChannelInfo> condition2 = new Condition<>(UserApplyChannelInfo.class);
        condition2.and().andEqual(UserApplyChannelInfo::getUid, mainInfo.getUid());
        List<UserApplyChannelInfo> applyChannelInfos = userApplyChannelInfoMapper.findAllByCondition(condition2);
        processContact(mainInfo, userApplyInfo, applyChannelInfos);
        // 渠道信息修复
        processChannelInfo(mainInfo, userApplyInfo, applyChannelInfos);
        // 联系人修复
        String channel = ChannelConvertAspect.channelConvert(userApplyInfo.getChannel(), commonConfigs.getChannelConvertMapper());
        if (StringUtils.isBlank(channel)) {
            channel = "HB";
        }
        userApplyInfoSynHandle.processContactInfo(userApplyInfo, mainInfo.getCustomerNo(), channel);
        applyChannelInfos.forEach(applyChannelInfo -> {
            String channel2 = ChannelConvertAspect.channelConvert(applyChannelInfo.getChannel(), commonConfigs.getChannelConvertMapper());
            if (StringUtils.isBlank(channel2)) {
                channel2 = "HB";
            }
            userApplyChannelInfoSynHandle.processContactInfo(applyChannelInfo, mainInfo.getCustomerNo(), channel2);
        });
        return true;
    }

    private void processChannelInfo(CustomerMainInfo mainInfo, UserApplyInfo userApplyInfo, List<UserApplyChannelInfo> applyChannelInfos) {
        if (userApplyInfo == null || CollectionUtils.isEmpty(applyChannelInfos) || applyChannelInfos.size() == 1) {
            return;
        }
        List<CustomerChannelInfo> channelInfos = customerChannelInfoRepo.findByUid(mainInfo.getUid());
        // HB.province,HB.city,HB.countryTown,HB.meridian,HB.parallel,
        // HB.detailAddress,HB.marriage,HB.email,HB.incomeLowerLimit,HB.incomeUpperLimit
        boolean saveFlag = false;
        AtomicBoolean flag = new AtomicBoolean(true);
        if (StringUtils.isNotBlank(userApplyInfo.getMarriage())) {
            applyChannelInfos.forEach(item -> flag.set(flag.get() & StringUtils.isBlank(item.getMarriage())));
            if (flag.get()) {
                channelInfos.forEach(item -> item.setMarriage(userApplyInfo.getMarriage()));
                saveFlag = true;
            }
            flag.set(true);
        }
        if (StringUtils.isNotBlank(userApplyInfo.getEmail())) {
            applyChannelInfos.forEach(item -> flag.set(flag.get() & StringUtils.isBlank(item.getEmail())));
            if (flag.get()) {
                channelInfos.forEach(item -> item.setEmail(userApplyInfo.getEmail()));
                saveFlag = true;
            }
            flag.set(true);
        }
        if (StringUtils.isNotBlank(userApplyInfo.getAddress())) {
            applyChannelInfos.forEach(item -> flag.set(flag.get() & StringUtils.isBlank(item.getAddress())));
            if (flag.get()) {
                channelInfos.forEach(item -> {
                    item.setDetailAddress(userApplyInfo.getAddress());
                    item.setProvince(userApplyInfo.getProvince());
                    item.setCity(userApplyInfo.getCity());
                    item.setCountryTown(userApplyInfo.getCountryTown());
                    item.setLatitude(userApplyInfo.getParallel());
                    item.setLongitude(userApplyInfo.getMeridian());
                });
                saveFlag = true;
            }
            flag.set(true);
        }
        if (mainInfo.getIncomeLowerLimit() != null) {
            channelInfos.forEach(item -> flag.set(flag.get() & item.getIncomeLowerLimit() == null));
            if (flag.get()) {
                channelInfos.forEach(item -> {
                   item.setIncomeLowerLimit(mainInfo.getIncomeLowerLimit());
                   item.setIncomeUpperLimit(mainInfo.getIncomeUpperLimit());
                });
                saveFlag = true;
            }
            flag.set(true);
        }
        if (saveFlag) {
            customerChannelInfoRepo.updateBatchByPrimaryKeyHints(channelInfos, new Hints<CustomerChannelInfo>().ignoreNullValue(true));
        }
    }

    /**
     * 联系方式修复
     */
    private void processContact(CustomerMainInfo mainInfo, UserApplyInfo userApplyInfo, List<UserApplyChannelInfo> applyChannelInfos) {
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
     * 号码数据修复
     */
    private void mobileFix(CustomerMainInfo data) {
        Condition<CustomerMobileInfo> condition = new Condition<>(CustomerMobileInfo.class);
        condition.and().andEqual(CustomerMobileInfo::getUid, data.getUid())
                .andEqual(CustomerMobileInfo::getMobileType, MobileTypeEnum.APPLY.getDesc());
        List<CustomerMobileInfo> all = customerMobileInfoRepo.findAllByCondition(condition);
        if (CollectionUtils.isNotEmpty(all)) {
            all.forEach(item -> item.setMobileType(MobileTypeEnum.AUDIT.getDesc()));
        }
        customerMobileInfoRepo.updateBatchByPrimaryKeyHints(all, new Hints<CustomerMobileInfo>().ignoreNullValue(true));
    }

    /**
     * 客户主数据修复
     */
    private boolean mainInfoFix(CustomerMainInfo mainInfo) {
        String uid = mainInfo.getUid();
        String certificateNo = mainInfo.getCertificateNo();
        Date createdAt = cardUserMapper.findByUid(uid);
        // 是否修改
        boolean flag = false;

        Condition<User> condition = new Condition<>(User.class);
        condition.and().andEqual(User::getUid, uid);
        User user = userMapper.findOne(condition);
        // 注销状态修复
        if (StringUtils.equals(user.getStatus(), CustomerStatusEnum.CLOSED.name())
                && !StringUtils.equals(mainInfo.getStatus(), CustomerStatusEnum.CLOSED.name())) {
            flag = true;
            mainInfo.setStatus(CustomerStatusEnum.CLOSED.name());
        }
        // 实名修复
        if (BooleanUtils.isFalse(mainInfo.hasRealName()) && createdAt != null) {
            flag = true;
            mainInfo.setRealname((byte) 1);
            mainInfo.setRealnameTime(createdAt);
        }
        // 小写 x 转 X
        if (certificateNo.contains("x")) {
            flag = true;
            mainInfo.setCertificateNo(certificateNo.replace("x", "X"));
        }
        // 证件长期转换
        String validTo = mainInfo.getCertificateValidTo();
        if (StringUtils.isNotBlank(validTo)) {
            try {
                Date date = DateUtil.parseDate(validTo, DateStyle.YYYY_MM_DD1, DateStyle.YYYY_MM_DD, DateStyle.YYYYMMDD);
                if (date.getTime() > System.currentTimeMillis() + twenty_years) {
                    mainInfo.setCertificateValidTo("长期");
                    flag = true;
                }
            } catch (Exception e) {
                log.warn("客户证件有效期转换异常，customerNo:{},validTo:{}", mainInfo.getCustomerNo(), validTo, e);
            }
        }
        return flag;
    }

    /**
     * 证件有效期修复
     * @param mainInfo 客户主数据
     * @return 是否修改
     */
    private boolean cardValidDateFix(CustomerMainInfo mainInfo) {
        String validTo = mainInfo.getCertificateValidTo();
        String validFrom = mainInfo.getCertificateValidFrom();
        boolean flag = false;
        if (StringUtils.isNotBlank(validTo) && !validTo.contains("长期")) {
            try {
                DateUtil.parseDate(validTo, DateStyle.YYYY_MM_DD1);
            } catch (Exception e) {
                mainInfo.setCertificateValidTo(dateStrConvert(validTo, DateStyle.YYYY_MM_DD1));
                flag = true;
            }
        }
        if (StringUtils.isNotBlank(validFrom)) {
            try {
                DateUtil.parseDate(validFrom, DateStyle.YYYY_MM_DD1);
            } catch (Exception e) {
                mainInfo.setCertificateValidFrom(dateStrConvert(validFrom, DateStyle.YYYY_MM_DD1));
                flag = true;
            }
        }
        return flag;
    }

    /**
     * 日期字符串转换
     *
     * @param dateStr 日期字符串
     * @param toStyle              目标格式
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
