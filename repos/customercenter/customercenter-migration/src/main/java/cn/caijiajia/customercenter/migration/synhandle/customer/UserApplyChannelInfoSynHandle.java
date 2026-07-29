package cn.caijiajia.customercenter.migration.synhandle.customer;

import cn.caijiajia.customercenter.base.aspect.ChannelConvertAspect;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.enums.MobileTypeEnum;
import cn.caijiajia.customercenter.base.util.LockUtil;
import cn.caijiajia.customercenter.customer.po.*;
import cn.caijiajia.customercenter.customer.repository.*;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.mapper.UserApplyChannelInfoMapper;
import cn.caijiajia.customercenter.migration.personas.mapper.UserApplyInfoMapper;
import cn.caijiajia.customercenter.migration.personas.mapper.UserMapper;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyChannelInfo;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyInfo;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import cn.caijiajia.customercenter.migration.synservice.CustomerChannelInfoCompareService;
import cn.caijiajia.customercenter.migration.synservice.UserApplyInfoParse;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.caijiajia.customercenter.migration.synhandle.customer.UserApplyInfoSynHandle.parseAndSetAddresses;

/**
 * 进件数据同步
 *
 * @author 付晓飞
 * @date 2024/7/16 下午3:17
 */
@Slf4j
@Component
public class UserApplyChannelInfoSynHandle implements IDataSynHandle<UserApplyChannelInfo> {

    @Resource
    private UserApplyChannelInfoMapper userApplyChannelInfoMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private CustomerChannelInfoRepo customerChannelInfoRepo;

    @Resource
    private CustomerAddressInfoRepo customerAddressInfoRepo;

    @Resource
    private CommonConfigs commonConfigs;

    @Resource
    private CustomerContactInfoRepo customerContactInfoRepo;

    @Resource
    private CustomerMobileInfoRepo customerMobileInfoRepo;

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private CustomerEducationInfoRepo customerEducationInfoRepo;

    @Resource
    private CustomerChannelInfoCompareService customerChannelInfoCompareService;

    @Resource
    private UserApplyInfoMapper userApplyInfoMapper;

    @Override
    public List<UserApplyChannelInfo> fetchData(Long minId, Long maxId) {
        Condition<UserApplyChannelInfo> condition = new Condition<>(UserApplyChannelInfo.class);
        condition.and().andLessThanEqual(UserApplyChannelInfo::getId, maxId);
        condition.and().andGreaterThanEqual(UserApplyChannelInfo::getId, minId);
        return userApplyChannelInfoMapper.findAllByCondition(condition);
    }

    @Override
    public List<UserApplyChannelInfo> fetchDataByPk(IncrementDataSynTask task) {
        String dataPkType = task.getDataPkType();
        String dataPk = task.getDataPk();
        if ("id".equalsIgnoreCase(dataPkType)) {
            Long id = Long.valueOf(dataPk);
            return fetchData(id, id);
        }
        Condition<UserApplyChannelInfo> condition = new Condition<>(UserApplyChannelInfo.class);
        condition.and().andEqual(UserApplyChannelInfo::getUid, dataPk);
        return userApplyChannelInfoMapper.findAllByCondition(condition);
    }

    @Override
    @Transactional(transactionManager = "transactionManager0", rollbackFor = RuntimeException.class, propagation = Propagation.REQUIRES_NEW)
    public boolean synData(UserApplyChannelInfo data) throws SkipSynException {
        return LockUtil.createCustomerLock(() -> channelInfoSynProcess(data), data.getUid());
    }

    private boolean channelInfoSynProcess(UserApplyChannelInfo data) {
        String uid = data.getUid();
        String customerNo = userMapper.selectCustomerNoByUid(uid);
        if (StringUtils.isBlank(customerNo)) {
            throw new RuntimeException("客户或客户号不存在");
        }
        String channel = ChannelConvertAspect.channelConvert(data.getChannel(), commonConfigs.getChannelConvertMapper());
        if (StringUtils.isBlank(channel)) {
            channel = "HB";
        }
        String finalChannel = channel;
        CustomerChannelInfo one = customerChannelInfoRepo.findOne(uid, finalChannel);
        if (one != null) {
            throw SkipSynException.of("客户已同步");
        }
        CustomerChannelInfo channelInfo = buildChannelInfo(data, uid, customerNo, finalChannel);
        // 地址处理
        processAdress(data, customerNo, finalChannel);
        // 联系人处理
        processContactInfo(data, customerNo, finalChannel);
        // 手机号码处理
        processContact(data, customerNo, finalChannel);
        // 学历信息处理
        processEducation(data, customerNo, finalChannel);
        customerChannelInfoRepo.saveByHints(channelInfo, new Hints<CustomerChannelInfo>().ignoreNullValue(true));
        return true;
    }

    @Override
    @Transactional(transactionManager = "transactionManager0", rollbackFor = RuntimeException.class, propagation = Propagation.REQUIRES_NEW)
    public boolean synIncrementData(UserApplyChannelInfo data, String operationType) {
        String channel = ChannelConvertAspect.channelConvert(data.getChannel(), commonConfigs.getChannelConvertMapper());
        if (StringUtils.isBlank(channel)) {
            channel = "HB";
        }
        String uid = data.getUid();
        String finalChannel = channel;
        return LockUtil.createCustomerLock(() -> {
            CustomerChannelInfo one = customerChannelInfoRepo.findOne(uid, finalChannel);
            if (StringUtils.equalsIgnoreCase(operationType, "INSERT") && one == null) {
                return channelInfoSynProcess(data);
            } else {
                if (one == null) {
                    return channelInfoSynProcess(data);
                }
                String customerNo = userMapper.selectCustomerNoByUid(uid);
                CustomerChannelInfo channelInfo = buildChannelInfo(data, uid, customerNo, finalChannel);
                channelInfo.setId(one.getId());
                customerChannelInfoRepo.updateByPrimaryKey(channelInfo);
                // 地址处理
                processAdress(data, customerNo, finalChannel);
                // 手机号码处理
                processContact(data, customerNo, finalChannel);
                // 联系人处理
                processContactInfo(data, customerNo, finalChannel);
                // 学历信息处理
                processEducation(data, customerNo, finalChannel);
                return true;
            }
        }, data.getUid());
    }

    /**
     * 构建渠道客户信息对象
     * 此方法用于根据用户申请渠道信息实体构建渠道客户信息对象
     * 它主要通过ModelMapper进行对象之间的映射，但同时也会对一些特殊字段进行处理
     *
     * @param data       用户申请渠道信息实体，包含从用户申请中获取的渠道相关信息
     * @param uid        用户唯一标识，用于标识用户的身份
     * @param customerNo 客户编号，用于在渠道客户信息中标识客户
     * @param channel    渠道标识，用于标识用户是通过哪个渠道申请
     * @return 返回构建的CustomerChannelInfo对象，该对象包含了完整的渠道客户信息
     */
    protected CustomerChannelInfo buildChannelInfo(UserApplyChannelInfo data, String uid, String customerNo, String channel) {
        CustomerChannelInfo channelInfo = new CustomerChannelInfo();
        modelMapper.map(data, channelInfo);
        channelInfo.setId(null);
        channelInfo.setUid(uid);
        channelInfo.setCustomerNo(customerNo);
        channelInfo.setChannel(channel);
        channelInfo.setCertificateFrontId(data.getIdCardFront());
        channelInfo.setCertificateBackId(data.getIdCardBack());
        channelInfo.setLongitude(data.getMeridian());
        channelInfo.setLatitude(data.getParallel());
        channelInfo.setDetailAddress(data.getAddress());
        if (data.getIncome() != null) {
            if (data.getIncome() > Integer.MAX_VALUE) {
                channelInfo.setIncomeLowerLimit(Integer.MAX_VALUE);
                channelInfo.setIncomeUpperLimit(Integer.MAX_VALUE);
            } else {
                channelInfo.setIncomeLowerLimit(data.getIncome().intValue());
                channelInfo.setIncomeUpperLimit(data.getIncome().intValue());
            }
        }
        UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo = UserApplyInfoParse.parseThirdApplyInfo(data.getThirdApplyInfo());
        processThirdApplyInfo(thirdApplyInfo, channelInfo);
        return channelInfo;
    }

    /**
     * 处理第三方申请信息
     * 该方法负责将第三方申请信息（如收入范围、住房信息、公司名称等）更新到客户渠道信息中
     *
     * @param thirdApplyInfo 第三方申请信息对象，包含第三方申请的相关数据
     * @param channelInfo    客户渠道信息对象，用于存储处理后的申请信息
     */
    private void processThirdApplyInfo(UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo, CustomerChannelInfo channelInfo) {
        if (thirdApplyInfo.getIncomeMinLimit() != null) {
            channelInfo.setIncomeLowerLimit(thirdApplyInfo.getIncomeMinLimit());
            channelInfo.setIncomeUpperLimit(thirdApplyInfo.getIncomeMaxLimit());
        }
        if (StringUtils.isNotBlank(thirdApplyInfo.getMarriage())) {
            channelInfo.setMarriage(thirdApplyInfo.getMarriage());
        }
        if (StringUtils.isNotBlank(thirdApplyInfo.getEmail())) {
            channelInfo.setEmail(thirdApplyInfo.getEmail());
        }
    }

    /**
     * 处理用户申请信息中的联系方式。
     * 根据用户申请信息，创建或更新用户的手机号码记录。
     * 如果存在注册手机号和审核手机号，两者将分别被记录。
     *
     * @param data       用户申请信息，包含手机号码等相关信息。
     * @param customerNo 用户编号，用于关联到用户手机号码记录。
     * @param channel    信息来源渠道，用于记录手机号码的来源渠道。
     */
    protected void processContact(UserApplyChannelInfo data, String customerNo, String channel) {
        List<CustomerMobileInfo> list = new ArrayList<>(2);
        List<CustomerMobileInfo> mobileInfos = customerMobileInfoRepo.findAllByUid(data.getUid(), channel);
        String mobile = data.getMobile();
        if (StringUtils.isNotBlank(mobile)) {
            CustomerMobileInfo mobileInfo = new CustomerMobileInfo();
            mobileInfo.setCustomerNo(customerNo);
            mobileInfo.setMobile(mobile);
            mobileInfo.setChannel(channel);
            mobileInfo.setCreatedAt(data.getCreatedAt());
            mobileInfo.setUpdatedAt(data.getUpdatedAt());
            mobileInfo.setIsValid(true);
            mobileInfo.setUid(data.getUid());
            mobileInfo.setMobileType(MobileTypeEnum.REIGSTER.getDesc());
            if (CollectionUtils.isEmpty(mobileInfos) || mobileInfos.stream().noneMatch(m ->
                    StringUtils.equals(m.getMobile(), mobile) && StringUtils.equals(m.getMobileType(), MobileTypeEnum.REIGSTER.getDesc()))) {
                list.add(mobileInfo);
            }
        }
        String auditMobile = data.getAuditMobile();
        if (StringUtils.isNotBlank(auditMobile)) {
            CustomerMobileInfo mobileInfo = new CustomerMobileInfo();
            mobileInfo.setCustomerNo(customerNo);
            mobileInfo.setMobile(auditMobile);
            mobileInfo.setChannel(channel);
            mobileInfo.setCreatedAt(data.getCreatedAt());
            mobileInfo.setUpdatedAt(data.getUpdatedAt());
            mobileInfo.setMobileType(MobileTypeEnum.AUDIT.getDesc());
            mobileInfo.setIsValid(true);
            mobileInfo.setUid(data.getUid());
            if (CollectionUtils.isEmpty(mobileInfos) || mobileInfos.stream().noneMatch(m ->
                    StringUtils.equals(m.getMobile(), auditMobile) && StringUtils.equals(m.getMobileType(), MobileTypeEnum.AUDIT.getDesc()))) {
                list.add(mobileInfo);
            }
        }
        if (!list.isEmpty()) {
            customerMobileInfoRepo.saveAllByHints(list, new Hints<CustomerMobileInfo>().ignoreNullValue(true));
        }
    }

    /**
     * 处理用户申请信息中的地址数据，将地址信息转换为CustomerAddressInfo对象并保存。
     *
     * @param channelInfo 用户申请渠道信息，包含地址相关字段。
     * @param customerNo  客户编号，用于标识地址所属的客户。
     */
    private void processAdress(UserApplyChannelInfo channelInfo, String customerNo, String channel) {
        // 进件地址
        String address = channelInfo.getAddress();
        List<CustomerAddressInfo> addressInfoList = new ArrayList<>(4);
        String uid = channelInfo.getUid();
        Map<String, List<CustomerAddressInfo>> addressInfoMap = null;
        List<CustomerAddressInfo> addressInfos = customerAddressInfoRepo.findAll(uid, channel);
        if (CollectionUtils.isNotEmpty(addressInfos)) {
            addressInfoMap = addressInfos.stream().collect(Collectors.groupingBy(CustomerAddressInfo::getAddressType));
        }
        if (StringUtils.isNotBlank(address)) {
            // 进件地址
            String desc = CustomerAddressType.APPLY_LBS_ADDRESS.getDesc();
            CustomerAddressInfo applyAddress = CustomerAddressInfo.builder()
                    .customerNo(customerNo)
                    .channel(channel)
                    .uid(uid)
                    .addressType(desc)
                    .address(address)
                    .city(channelInfo.getCity())
                    .countryTown(channelInfo.getCountryTown())
                    .province(channelInfo.getProvince())
                    .latitude(channelInfo.getParallel())
                    .longitude(channelInfo.getMeridian())
                    .createdAt(channelInfo.getCreatedAt())
                    .updatedAt(channelInfo.getUpdatedAt())
                    .build();
            if (StringUtils.isBlank(applyAddress.getCity())
                    && StringUtils.isBlank(applyAddress.getProvince())
                    && StringUtils.isBlank(applyAddress.getCountryTown())) {
                parseAndSetAddresses(address, applyAddress);
            }
            // 进件地址不在现有数据中，则添加
            if (addressInfoMap == null || !addressInfoMap.containsKey(desc)) {
                addressInfoList.add(applyAddress);
            } else {
                boolean b = addressInfoMap.get(desc).stream().anyMatch(addressInfo ->
                        StringUtils.equals(address, addressInfo.getAddress())
                );
                if (!b) {
                    addressInfoList.add(applyAddress);
                }
            }
        }
        // 户籍地址
        String identAddress = channelInfo.getIdentAddress();
        if (StringUtils.isNotBlank(identAddress)) {
            String desc = CustomerAddressType.HOUSEHOLD_ADDRESS.getDesc();
            CustomerAddressInfo addressInfo = CustomerAddressInfo.builder()
                    .customerNo(customerNo)
                    .channel(channel)
                    .uid(uid)
                    .addressType(desc)
                    .address(identAddress)
                    .createdAt(channelInfo.getCreatedAt())
                    .updatedAt(channelInfo.getUpdatedAt())
                    .build();
            // 户籍地址不在现有数据中，则添加
            if (addressInfoMap == null || !addressInfoMap.containsKey(desc)) {
                parseAndSetAddresses(identAddress, addressInfo);
                addressInfoList.add(addressInfo);
            } else {
                boolean b = addressInfoMap.get(desc).stream().anyMatch(x ->
                        StringUtils.equals(identAddress, x.getAddress())
                );
                if (!b) {
                    parseAndSetAddresses(identAddress, addressInfo);
                    addressInfoList.add(addressInfo);
                }
            }
        }

        // 工作地址
        String residence = channelInfo.getResidence();
        if (StringUtils.isNotBlank(residence)) {
            String desc = CustomerAddressType.LEND_RESIDENCE_ADDRESS.getDesc();
            CustomerAddressInfo householdAddress = CustomerAddressInfo.builder()
                    .customerNo(customerNo)
                    .channel(channel)
                    .uid(uid)
                    .addressType(desc)
                    .address(residence)
                    .createdAt(channelInfo.getCreatedAt())
                    .updatedAt(channelInfo.getUpdatedAt())
                    .build();
            // 工作地址不在现有数据中，则添加
            if (addressInfoMap == null || !addressInfoMap.containsKey(desc)) {
                parseAndSetAddresses(residence, householdAddress);
                addressInfoList.add(householdAddress);
            } else {
                boolean b = addressInfoMap.get(desc).stream().anyMatch(x ->
                        StringUtils.equals(residence, x.getAddress())
                );
                if (!b) {
                    parseAndSetAddresses(residence, householdAddress);
                    addressInfoList.add(householdAddress);
                }
            }
        }

        // 居住地址
        String residentialAddress = channelInfo.getResidentialAddress();
        String residentialDetailAddress = channelInfo.getResidentialDetailAddress();
        if (StringUtils.isNotBlank(residentialDetailAddress)) {
            String desc = CustomerAddressType.RESIDENCE_ADDRESS.getDesc();
            String addressResidential = StringUtils.isNotBlank(residentialDetailAddress) ? residentialDetailAddress : residentialAddress;
            CustomerAddressInfo householdAddress = CustomerAddressInfo.builder()
                    .customerNo(customerNo)
                    .channel(channel)
                    .uid(uid)
                    .addressType(desc)
                    .address(addressResidential)
                    .createdAt(channelInfo.getCreatedAt())
                    .updatedAt(channelInfo.getCreatedAt())
                    .build();
            // 居住地址不在现有数据中，则添加
            if (addressInfoMap == null || !addressInfoMap.containsKey(desc)) {
                parseAndSetAddresses(StringUtils.isNotBlank(residentialAddress) ? residentialAddress : residentialDetailAddress, householdAddress);
                addressInfoList.add(householdAddress);
            } else {
                boolean b = addressInfoMap.get(desc).stream().anyMatch(x ->
                        StringUtils.equals(residentialDetailAddress, x.getAddress())
                );
                if (!b) {
                    parseAndSetAddresses(StringUtils.isNotBlank(residentialAddress) ? residentialAddress : residentialDetailAddress, householdAddress);
                    addressInfoList.add(householdAddress);
                }
            }
        }
        // 居住地址
        UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo = UserApplyInfoParse.parseThirdApplyInfo(channelInfo.getThirdApplyInfo());
        String thirdAddress = thirdApplyInfo.getAddress();
        String thirdDetailAddress = thirdApplyInfo.getDetailAddress();
        if (StringUtils.isNotBlank(thirdAddress) || StringUtils.isNotBlank(thirdDetailAddress)) {
            if (!StringUtils.equals(thirdDetailAddress, residentialDetailAddress)) {
                String desc = CustomerAddressType.RESIDENCE_ADDRESS.getDesc();
                String addressThird = StringUtils.isNotBlank(thirdDetailAddress) ? thirdDetailAddress : thirdAddress;
                CustomerAddressInfo householdAddress = CustomerAddressInfo.builder()
                        .customerNo(customerNo)
                        .channel(channel)
                        .uid(channelInfo.getUid())
                        .addressType(CustomerAddressType.RESIDENCE_ADDRESS.getDesc())
                        .address(addressThird)
                        .createdAt(channelInfo.getUpdatedAt())
                        .updatedAt(channelInfo.getUpdatedAt()).build();
                // 居住地址不在现有数据中，则添加
                if (addressInfoMap == null || !addressInfoMap.containsKey(desc)) {
                    parseAndSetAddresses(StringUtils.isNotBlank(thirdAddress) ? thirdAddress : thirdDetailAddress, householdAddress);
                    addressInfoList.add(householdAddress);
                } else {
                    boolean b = addressInfoMap.get(desc).stream().anyMatch(x ->
                            StringUtils.equals(residentialDetailAddress, x.getAddress())
                    );
                    if (!b) {
                        parseAndSetAddresses(StringUtils.isNotBlank(thirdAddress) ? thirdAddress : thirdDetailAddress, householdAddress);
                        addressInfoList.add(householdAddress);
                    }
                }
            }
        }
        if (!addressInfoList.isEmpty()) {
            customerAddressInfoRepo.saveAllByHints(addressInfoList, new Hints<CustomerAddressInfo>().ignoreNullValue(true));
        }
    }

    /**
     * 处理用户申请信息中的联系人信息，将联系人信息转换为CustomerContactInfo对象并保存。
     *
     * @param data 用户申请信息
     */
    protected void processContactInfo(UserApplyChannelInfo data, String customerNo, String channel) {
        List<CustomerContactInfo> contactList = new ArrayList<>(2);
        String uid = data.getUid();
        List<CustomerContactInfo> contactInfoList = customerContactInfoRepo.findAll(uid, channel);
        String closeMobile = data.getCloseMobile();
        if (StringUtils.isNotBlank(closeMobile)) {
            // 第一联系人
            String closeName = data.getCloseName();
            if (StringUtils.isBlank(closeName)) {
                closeName = "未知";
            }
            CustomerContactInfo closeContact = CustomerContactInfo.builder()
                    .contactMobile(closeMobile)
                    .customerNo(customerNo)
                    .contactName(closeName)
                    .contactType("亲密联系人")
                    .contactRelation(ContactRelationEnum.USER_RELATION_OTHER.name())
                    .contactOrder((byte) 1)
                    .isValid(CollectionUtils.isEmpty(contactInfoList) || contactInfoList.stream().noneMatch(c -> c.getContactOrder() == 1))
                    .channel(channel)
                    .uid(uid)
                    .createdAt(data.getCreatedAt())
                    .updatedAt(data.getCreatedAt())
                    .contactInfoRemark("{\"source\":\"进件渠道信息表迁移\"}")
                    .build();
            String finalCloseName = closeName;
            if (closeContact.getIsValid() ||
                    contactInfoList.stream().noneMatch(c ->
                            StringUtils.equals(closeMobile, c.getContactMobile()) && StringUtils.equals(finalCloseName, c.getContactName()))) {
                contactList.add(closeContact);
            }
        }
        String commonMobile = data.getCommonMobile();
        if (StringUtils.isNotBlank(commonMobile)) {
            // 第二联系人
            String commonName = data.getCommonName();
            if (StringUtils.isBlank(commonName)) {
                commonName = "未知";
            }
            CustomerContactInfo commonContact = CustomerContactInfo.builder()
                    .contactMobile(commonMobile)
                    .customerNo(customerNo)
                    .contactName(commonName)
                    .contactType("一般联系人")
                    .contactRelation(ContactRelationEnum.USER_RELATION_OTHER.name())
                    .contactOrder((byte) 2)
                    .isValid(CollectionUtils.isEmpty(contactInfoList) || contactInfoList.stream().noneMatch(c -> c.getContactOrder() == 1))
                    .uid(uid)
                    .channel(channel)
                    .createdAt(data.getCreatedAt())
                    .updatedAt(data.getCreatedAt())
                    .contactInfoRemark("{\"source\":\"进件渠道信息表迁移\"}")
                    .build();
            String finalCommonName = commonName;
            if (commonContact.getIsValid() ||
                    contactInfoList.stream().noneMatch(c ->
                            StringUtils.equals(commonMobile, c.getContactMobile()) && StringUtils.equals(finalCommonName, c.getContactName()))) {
                contactList.add(commonContact);
            }
        }
        if (!contactList.isEmpty()) {
            // 历史联系人删除
            Condition<CustomerContactInfo> condition = new Condition<>(CustomerContactInfo.class);
            condition.and()
                    .andEqual(CustomerContactInfo::getUid, uid)
                    .andEqual(CustomerContactInfo::getChannel, channel)
                    .andEqual(CustomerContactInfo::getIsValid, false)
                    .andIn(CustomerContactInfo::getContactMobile, contactList.stream().map(CustomerContactInfo::getContactMobile).collect(Collectors.toList()));
            customerContactInfoRepo.saveAllByHints(contactList, new Hints<CustomerContactInfo>().ignoreNullValue(true));
        }

    }

    /**
     * 学历信息处理
     *
     * @param data       渠道信息
     * @param customerNo 客户号
     * @param channel    渠道
     */
    private void processEducation(UserApplyChannelInfo data, String customerNo, String channel) {
        Condition<CustomerEducationInfo> condition = new Condition<>(CustomerEducationInfo.class);
        condition.and().andEqual("uid", data.getUid());
        condition.and().andEqual("channel", channel);
        List<CustomerEducationInfo> infos = customerEducationInfoRepo.findAllByCondition(condition);
        String academic = UserApplyInfoParse.parseAcademic(data.getAcademic());
        if (CollectionUtils.isEmpty(infos)) {
            CustomerEducationInfo educationInfo = new CustomerEducationInfo();
            educationInfo.setChannel(channel);
            educationInfo.setAcademic(academic);
            educationInfo.setUid(data.getUid());
            educationInfo.setCustomerNo(customerNo);
            educationInfo.setUpdatedAt(data.getUpdatedAt());
            educationInfo.setCreatedAt(data.getCreatedAt());
            customerEducationInfoRepo.save(educationInfo);
            return;
        }
        CustomerEducationInfo educationInfo = infos.get(0);
        if (!StringUtils.equals(educationInfo.getAcademic(), academic)) {
            educationInfo.setAcademic(academic);
            educationInfo.setUpdatedAt(data.getUpdatedAt());
            customerEducationInfoRepo.updateByPrimaryKey(educationInfo);
        }
    }

    @Override
    public boolean compareData(UserApplyChannelInfo data, String pkType, Object pk) {
        // 接口层面对数（不需要）
        // 数据字段对数
        String uid = data.getUid();
        String channel = ChannelConvertAspect.channelConvert(data.getChannel(), commonConfigs.getChannelConvertMapper());
        if (StringUtils.isBlank(channel)) {
            channel = "HB";
        }
        data.setChannel(channel);
        // 1. 渠道信息比对
        UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo = UserApplyInfoParse.parseThirdApplyInfo(data.getThirdApplyInfo());
        CustomerChannelInfo channelInfo = customerChannelInfoRepo.findOne(uid, channel);
        Condition<UserApplyChannelInfo> condition = new Condition<>(UserApplyChannelInfo.class);
        condition.and().andEqual(UserApplyChannelInfo::getUid, uid);
        if (needChannelVerify(uid)) {
            customerChannelInfoCompareService.compareChannelInfo(data, thirdApplyInfo, channelInfo);
        } else {
            log.info("渠道信息唯一，使用主信息比对，uid:{}", uid);
        }
        // 2. 地址信息比对
        List<CustomerAddressInfo> addressInfos = customerAddressInfoRepo.findAll(uid, channel);
        customerChannelInfoCompareService.compareAddressInfo(data, thirdApplyInfo, addressInfos);
        // 3. 学历比对
        List<CustomerEducationInfo> educationInfos = customerEducationInfoRepo.findAll(uid, channel);
        customerChannelInfoCompareService.compareEducationInfo(data, educationInfos);
        // 4. 号码比对
        List<CustomerMobileInfo> mobileInfos = customerMobileInfoRepo.findAllByUid(uid, channel);
        customerChannelInfoCompareService.compareMobileInfo(data, mobileInfos);
        // 5. 联系人比对
        List<CustomerContactInfo> contactInfos = customerContactInfoRepo.findAll(uid, channel);
        customerChannelInfoCompareService.compareContactInfo(data, contactInfos);
        return true;
    }

    /**
     * 检查是否需要进行渠道用户
     *
     * @param uid 用户编号
     * @return true：是渠道审核通过用户，false：不是渠道审核通过用户
     */
    private boolean needChannelVerify(String uid) {
        Condition<UserApplyChannelInfo> condition = new Condition<>(UserApplyChannelInfo.class);
        condition.and().andEqual(UserApplyChannelInfo::getUid, uid);
        List<UserApplyChannelInfo> applyChannelInfos = userApplyChannelInfoMapper.findAllByCondition(condition);
        Condition<UserApplyInfo> condition2 = new Condition<>(UserApplyInfo.class);
        condition2.and().andEqual(UserApplyInfo::getUid, uid);
        UserApplyInfo applyInfo = userApplyInfoMapper.findOne(condition2);
        if (CollectionUtils.isNotEmpty(applyChannelInfos) && applyChannelInfos.size() == 1
                && StringUtils.equals(applyInfo.getChannel(), applyChannelInfos.get(0).getChannel())) {
            return !StringUtils.isBlank(applyChannelInfos.get(0).getName()) && !StringUtils.isBlank(applyChannelInfos.get(0).getIdentificationNo());
        }
        return true;
    }

}