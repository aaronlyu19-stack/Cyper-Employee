package cn.caijiajia.customercenter.migration.synhandle.customer;

import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.customercenter.base.aspect.ChannelConvertAspect;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.*;
import cn.caijiajia.customercenter.base.req.customer.CustomerQueryReq;
import cn.caijiajia.customercenter.base.resp.customer.CustomerInfoDto;
import cn.caijiajia.customercenter.base.service.RedisOperationHelper;
import cn.caijiajia.customercenter.base.util.*;
import cn.caijiajia.customercenter.customer.po.*;
import cn.caijiajia.customercenter.customer.repository.*;
import cn.caijiajia.customercenter.customer.service.CustomerNoService;
import cn.caijiajia.customercenter.customer.service.ICustomerService;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.AddressParserService;
import cn.caijiajia.customercenter.migration.card.mapper.CardUserMapper;
import cn.caijiajia.customercenter.migration.compareservice.CardUserService;
import cn.caijiajia.customercenter.migration.compareservice.PersonasUserApplyInfoService;
import cn.caijiajia.customercenter.migration.compareservice.PersonasUserService;
import cn.caijiajia.customercenter.migration.configuration.MigrationConfigs;
import cn.caijiajia.customercenter.migration.enums.DataType;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.mapper.UserApplyChannelInfoMapper;
import cn.caijiajia.customercenter.migration.personas.mapper.UserApplyInfoMapper;
import cn.caijiajia.customercenter.migration.personas.mapper.UserMapper;
import cn.caijiajia.customercenter.migration.personas.po.User;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyChannelInfo;
import cn.caijiajia.customercenter.migration.personas.po.UserApplyInfo;
import cn.caijiajia.customercenter.migration.personas.po.UserOccupationInfoBo;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import cn.caijiajia.customercenter.migration.synservice.CustomerInfoCompareService;
import cn.caijiajia.customercenter.migration.synservice.UserApplyInfoParse;
import cn.caijiajia.customercenter.migration.util.CustomerConvertUtil;
import cn.caijiajia.customercenter.migration.util.ObjectCompareUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * 进件数据同步
 *
 * @author 付晓飞
 * @date 2024/7/16 下午3:17
 */
@Slf4j
@Component
public class UserApplyInfoSynHandle implements IDataSynHandle<UserApplyInfo> {

    private static final String CUSTOMER_MAIN_INFO_UID_KEY = "CC:MAIN:UID:";
    private static final String CUSTOMER_MAIN_INFO_CUSTOMER_KEY = "CC:MAIN:CUSTOMER:";

    @Resource
    private UserApplyInfoMapper userApplyInfoMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private CardUserMapper cardUserMapper;

    @Resource
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Resource
    private CustomerAddressInfoRepo customerAddressInfoRepo;

    @Resource
    private CommonConfigs commonConfigs;

    @Resource
    private UserJobSynHandle userJobSynHandle;

    @Resource
    private CustomerMobileInfoRepo customerMobileInfoRepo;

    @Resource
    private CustomerContactInfoRepo customerContactInfoRepo;

    @Resource
    private CustomerChannelInfoRepo customerChannelInfoRepo;

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private CustomerEducationInfoRepo customerEducationInfoRepo;

    @Resource
    private PersonasUserApplyInfoService personasUserApplyInfoService;

    @Resource
    private ICustomerService customerService;

    @Resource
    private PersonasUserService personasUserService;

    @Resource
    private CardUserService cardUserService;

    @Resource
    private CustomerInfoCompareService customerInfoCompareService;

    @Resource
    private UserApplyChannelInfoMapper userApplyChannelInfoMapper;

    @Resource
    private MigrationConfigs migrationConfigs;

    @Resource
    private UserApplyChannelInfoSynHandle userApplyChannelInfoSynHandle;

    @Resource
    private RedisOperationHelper redisOperationHelper;

    @Resource
    private CustomerNoService customerNoService;

    @Resource
    private UserApplyInfoSynHandle proxy;

    private static AddressParserService addressParserService = SpringBeanUtil.getBean(AddressParserService.class);

    @Override
    public List<UserApplyInfo> fetchData(Long minId, Long maxId) {
        Condition<UserApplyInfo> condition = new Condition<>(UserApplyInfo.class);
        condition.and().andLessThanEqual(UserApplyInfo::getId, maxId);
        condition.and().andGreaterThanEqual(UserApplyInfo::getId, minId);
        return userApplyInfoMapper.findAllByCondition(condition);
    }

    @Override
    public List<UserApplyInfo> fetchDataByPk(IncrementDataSynTask task) {
        String dataPkType = task.getDataPkType();
        String dataPk = task.getDataPk();
        if ("id".equalsIgnoreCase(dataPkType)) {
            Long id = Long.valueOf(dataPk);
            return Collections.singletonList(userApplyInfoMapper.findByPrimaryKey(id));
        }
        Condition<UserApplyInfo> condition = new Condition<>(UserApplyInfo.class);
        condition.and().andEqual(UserApplyInfo::getUid, dataPk);
        return userApplyInfoMapper.findAllByCondition(condition);
    }

    @Override
    @Transactional(transactionManager = "transactionManager0", rollbackFor = RuntimeException.class, propagation = Propagation.REQUIRES_NEW)
    public boolean synData(UserApplyInfo data) throws SkipSynException {
        return LockUtil.createCustomerLock(() -> synDataProcess(data), data.getUid());
    }

    /**
     * 同步进件数据
     *
     * @param data 进件数据
     * @return 是否成功
     */
    private boolean synDataProcess(UserApplyInfo data) {
        String uid = data.getUid();
        Date createdAt = cardUserMapper.findByUid(uid);
        Condition<User> condition = new Condition<>(User.class);
        condition.and().andEqual(User::getUid, uid);
        User user = userMapper.findOne(condition);
        String customerNo;
        if (user == null || StringUtils.isBlank(user.getCustomerNo())) {
            customerNo = customerNoService.generateCustomerNo(uid, "P");
            user = new User();
        } else {
            customerNo = user.getCustomerNo();
        }
        CustomerMainInfo customerInfo = customerMainInfoRepo.findOneByCustomerNo(customerNo);
        if (customerInfo != null) {
            throw SkipSynException.of("客户已同步");
        }
        String channel = ChannelConvertAspect.channelConvert(data.getChannel(), commonConfigs.getChannelConvertMapper());
        if (StringUtils.isBlank(channel)) {
            channel = "HB";
        }
        UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo = UserApplyInfoParse.parseThirdApplyInfo(data.getThirdApplyInfo());
        CustomerMainInfo mainInfo = buildCustomerMainInfo(data, thirdApplyInfo, uid, customerNo, createdAt);
        if (StringUtils.equals(user.getStatus(), CustomerStatusEnum.CLOSED.name())) {
            mainInfo.setStatus(CustomerStatusEnum.CLOSED.name());
        }
        // 地址信息处理
        processAdress(data, thirdApplyInfo, customerNo, channel, mainInfo);
        // 联系人信息处理
        processContactInfo(data, customerNo, channel);
        // 职业信息处理
        UserOccupationInfoBo occupationInfo = userJobSynHandle.getOccupationInfo(uid);
        if (occupationInfo != null) {
            mainInfo.setProfessionCode(occupationInfo.getOccupationDesc());
        } else {
            mainInfo.setProfessionCode(null);
        }
        // 手机号信息处理
        processContact(data, customerNo, channel);
        // channel 信息表数据更新
        processChannelInfo(data, thirdApplyInfo, uid, customerNo, channel);
        // 学历信息处理
        processEducation(data, customerNo, channel);
        contactFix(user, customerNo, channel);
        customerMainInfoRepo.save(mainInfo);
        redisOperationHelper.delete(CUSTOMER_MAIN_INFO_UID_KEY + mainInfo.getUid(), CUSTOMER_MAIN_INFO_CUSTOMER_KEY + mainInfo.getCustomerNo());
        return true;
    }

    /**
     * 同步channelInfo数据
     * 先同步 user_apply_channel_info 到 customer_channel_info 表
     *       再同步 user_apply_info
     * by uid 查 customer_channel_info
     *         1. 如果只有一条数据并且渠道和user_apply_info渠道一致，此时用 user_apply_info 数据覆盖 customer_channel_info;
     *         2. 如果没有数据, 此时用 user_apply_info 数据插入 customer_channel_info;
     *         3. 如果有多条数据，不做处理
     * @param data      用户申请信息
     * @param uid          用户id
     * @param customerNo    客户号
     * @param channel       渠道
     */
    private void processChannelInfo(UserApplyInfo data, UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo, String uid, String customerNo, String channel) {
        List<CustomerChannelInfo> channelInfos = customerChannelInfoRepo.findByUid(uid);
        if (CollectionUtils.isEmpty(channelInfos)) {
            // 如果没有数据, 此时用 user_apply_info 数据插入 customer_channel_info;
            CustomerChannelInfo channelInfo = buildChannelInfo(data, thirdApplyInfo, uid, customerNo, channel);
            customerChannelInfoRepo.saveByHints(channelInfo, new Hints<CustomerChannelInfo>().ignoreNullValue(true));
        } else if (channelInfos.size() == 1 && StringUtils.equals(channelInfos.get(0).getChannel(), channel)) {
            // 如果只有一条数据并且渠道和user_apply_info渠道一致，此时用 user_apply_info 数据覆盖 customer_channel_info;
            CustomerChannelInfo channelInfo = buildChannelInfo(data, thirdApplyInfo, uid, customerNo, channel);
            channelInfo.setId(channelInfos.get(0).getId());
            customerChannelInfoRepo.updateByPrimaryKey(channelInfo);
        }
    }

    @Override
    @Transactional(transactionManager = "transactionManager0", rollbackFor = RuntimeException.class, propagation = Propagation.REQUIRES_NEW)
    public boolean synIncrementData(UserApplyInfo data, String operationType) {
        if (StringUtils.equalsIgnoreCase(operationType, "INSERT")) {
            return LockUtil.createCustomerLock(() -> {
                String uid = data.getUid();
                CustomerMainInfo customerInfo = customerMainInfoRepo.findOneByUid(uid);
                if (customerInfo != null) {
                    return true;
                }
                return synDataProcess(data);
            }, data.getUid());
        } else {
            String uid = data.getUid();
            AtomicReference<CustomerMainInfo> customerInfo = new AtomicReference<>();
            return LockUtil.createCustomerLock(() -> {
                        customerInfo.set(customerMainInfoRepo.findOneByUid(uid));
                        if (customerInfo.get() != null) {
                            CustomerMainInfo mainInfo = buildCustomerMainInfo(data, UserApplyInfoParse.parseThirdApplyInfo(data.getThirdApplyInfo()),
                                    uid, customerInfo.get().getCustomerNo(), cardUserMapper.findByUid(uid));
                            mainInfo.setId(customerInfo.get().getId());
                            customerMainInfoRepo.updateByPrimaryKey(mainInfo);
                            redisOperationHelper.delete(CUSTOMER_MAIN_INFO_UID_KEY + mainInfo.getUid(), CUSTOMER_MAIN_INFO_CUSTOMER_KEY + mainInfo.getCustomerNo());
                            return true;
                        }
                        return synDataProcess(data);
                    }, data.getUid());
        }
    }

    /**
     * 根据用户申请信息和其它参数构建客户主信息。
     *
     * @param data         用户申请信息，包含身份证号、姓名等详细信息。
     * @param uid          用户唯一标识。
     * @param customerNo   客户编号。
     * @param realnameTime 实名时间。
     * @return 构建后的客户主信息对象。
     */
    protected CustomerMainInfo buildCustomerMainInfo(UserApplyInfo data, UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo,
                                                     String uid, String customerNo, Date realnameTime) {
        CustomerMainInfo mainInfo = new CustomerMainInfo();
        mainInfo.setUid(uid);
        mainInfo.setCustomerNo(customerNo);
        mainInfo.setCertificateNo(StringUtils.replace(data.getIdentificationNo(), "x", "X"));
        mainInfo.setCertificateFrontId(data.getIdCardFront());
        mainInfo.setCertificateBackId(data.getIdCardBack());
        mainInfo.setName(data.getName());
        mainInfo.setLatestMobile(data.getMobile());
        mainInfo.setUpdatedAt(new Date());
        mainInfo.setCreatedAt(data.getCreatedAt());
        mainInfo.setGender(data.getSex());
        mainInfo.setNation(data.getNation());
        mainInfo.setHighestAcademic(UserApplyInfoParse.parseAcademic(data.getAcademic()));
        mainInfo.setWorkCompanyName(data.getCompanyName());
        mainInfo.setStatus(CustomerStatusEnum.ACTIVE.name());
        if (realnameTime != null) {
            mainInfo.setRealname((byte) 1);
            mainInfo.setRealnameTime(realnameTime);
        } else {
            mainInfo.setRealname((byte) 0);
        }
        if (data.getIncome() != null) {
            if (data.getIncome() > (long) Integer.MAX_VALUE) {
                mainInfo.setIncomeLowerLimit(Integer.MAX_VALUE);
                mainInfo.setIncomeUpperLimit(Integer.MAX_VALUE);
            } else {
                mainInfo.setIncomeLowerLimit(data.getIncome().intValue());
                mainInfo.setIncomeUpperLimit(data.getIncome().intValue());
            }
        }
        // 居住状况解析
        processThirdApplyInfo(thirdApplyInfo, mainInfo);
        // 证件有效期处理
        customerMainInfoFixHandle.cardValidDateFix(mainInfo, data);
        mainInfo.setIssueGroup(data.getIssueGroup());
        mainInfo.setIdentificationAddress(data.getIdentAddress());
        mainInfo.setBirthday(data.getBirthday() == null ? null : DateUtil.dateFormat(data.getBirthday(), DateStyle.YYYY_MM_DD));
        mainInfo.setLatestDetailAddress(getLastAddress(data, thirdApplyInfo));
        mainInfo.setEmail(data.getEmail());
        mainInfo.setMarriage(data.getMarriage());
        return mainInfo;
    }

    /**
     * 处理第三方申请信息
     * 该方法负责将第三方申请信息（如收入范围、住房信息、公司名称等）更新到客户主要信息中
     *
     * @param thirdApplyInfo 第三方申请信息对象，包含第三方申请的相关数据
     * @param mainInfo       客户主要信息对象，用于存储处理后的申请信息
     */
    private void processThirdApplyInfo(UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo, CustomerMainInfo mainInfo) {
        if (thirdApplyInfo.getIncomeMinLimit() != null) {
            mainInfo.setIncomeLowerLimit(thirdApplyInfo.getIncomeMinLimit());
            mainInfo.setIncomeUpperLimit(thirdApplyInfo.getIncomeMaxLimit());
        }
        if (StringUtils.isNotBlank(thirdApplyInfo.getHouseInfo())) {
            mainInfo.setResidenceStatus(thirdApplyInfo.getHouseInfo());
        }
        if (StringUtils.isNotBlank(thirdApplyInfo.getCompanyName())) {
            mainInfo.setWorkCompanyName(thirdApplyInfo.getCompanyName());
        }
    }

    /**
     * 最新地址逻辑：居住地址 > 户籍地址
     *
     * @param data           申请数据
     * @param thirdApplyInfo 申请json信息
     * @return 最新联系地址
     */
    private String getLastAddress(UserApplyInfo data, UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo) {
        if (StringUtils.isNotBlank(thirdApplyInfo.getAddress()) || StringUtils.isNotBlank(thirdApplyInfo.getDetailAddress())) {
            return StringUtils.join(thirdApplyInfo.getAddress(), thirdApplyInfo.getDetailAddress());
        }
        if (StringUtils.isNotBlank(data.getResidentialAddress()) || StringUtils.isNotBlank(data.getResidentialDetailAddress())) {
            return StringUtils.join(data.getResidentialAddress(), data.getResidentialDetailAddress());
        }
        return data.getIdentAddress();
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
    protected void processContact(UserApplyInfo data, String customerNo, String channel) {
        List<CustomerMobileInfo> list = new ArrayList<>(2);
        List<CustomerMobileInfo> mobileInfos = customerMobileInfoRepo.findAllByUid(data.getUid(), channel);
        String mobile = data.getMobile();
        if (StringUtils.isNotBlank(mobile)) {
            CustomerMobileInfo mobileInfo = new CustomerMobileInfo();
            mobileInfo.setCustomerNo(customerNo);
            mobileInfo.setMobile(mobile);
            mobileInfo.setChannel(channel);
            mobileInfo.setCreatedAt(data.getCreatedAt());
            mobileInfo.setUpdatedAt(new Date());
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
            mobileInfo.setUpdatedAt(new Date());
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
     * @param applyInfo  用户申请信息，包含地址相关字段。
     * @param customerNo 客户编号，用于标识地址所属的客户。
     * @param mainInfo  客户主信息
     */
    public void processAdress(UserApplyInfo applyInfo, UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo,
                              String customerNo, String channel, CustomerMainInfo mainInfo) {
        List<CustomerAddressInfo> addressInfoList = new ArrayList<>(4);
        String uid = applyInfo.getUid();
        Map<String, List<CustomerAddressInfo>> addressInfoMap = null;
        List<CustomerAddressInfo> addressInfos = customerAddressInfoRepo.findAll(uid, channel);
        if (CollectionUtils.isNotEmpty(addressInfos)) {
            addressInfoMap = addressInfos.stream().collect(Collectors.groupingBy(CustomerAddressInfo::getAddressType));
        }
        // 进件地址
        String address = applyInfo.getAddress();
        if (StringUtils.isNotBlank(address) || StringUtils.isNotBlank(applyInfo.getProvince())
                || StringUtils.isNotBlank(applyInfo.getCity()) || StringUtils.isNotBlank(applyInfo.getCountryTown())
                || StringUtils.isNotBlank(applyInfo.getParallel()) || StringUtils.isNotBlank(applyInfo.getMeridian())) {
            // 进件地址
            String desc = CustomerAddressType.APPLY_LBS_ADDRESS.getDesc();
            CustomerAddressInfo applyAddress = CustomerAddressInfo.builder()
                    .customerNo(customerNo)
                    .channel(channel)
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
            if (StringUtils.isBlank(applyInfo.getCity())
                    && StringUtils.isBlank(applyInfo.getProvince())
                    && StringUtils.isBlank(applyInfo.getCountryTown())) {
                parseAndSetAddresses(address, applyAddress);
            }
            // 进件地址不在现有数据中，则添加
            if (addressInfoMap == null || !addressInfoMap.containsKey(desc)) {
                customerAddressInfoRepo.save(applyAddress);
                mainInfo.setApplyAddressId(applyAddress.getId());
            } else {
                boolean b = addressInfoMap.get(desc).stream().anyMatch(addressInfo ->
                        StringUtils.equals(address, addressInfo.getAddress())
                );
                if (!b) {
                    customerAddressInfoRepo.save(applyAddress);
                    mainInfo.setApplyAddressId(applyAddress.getId());
                }
            }
        }
        // 户籍地址
        String identAddress = applyInfo.getIdentAddress();
        if (StringUtils.isNotBlank(identAddress)) {
            String desc = CustomerAddressType.HOUSEHOLD_ADDRESS.getDesc();
            CustomerAddressInfo addressInfo = CustomerAddressInfo.builder()
                    .customerNo(customerNo)
                    .channel(channel)
                    .uid(uid)
                    .addressType(desc)
                    .address(identAddress)
                    .createdAt(applyInfo.getCreatedAt())
                    .updatedAt(applyInfo.getUpdatedAt())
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
        String residence = applyInfo.getResidence();
        if (StringUtils.isNotBlank(residence)) {
            String desc = CustomerAddressType.LEND_RESIDENCE_ADDRESS.getDesc();
            CustomerAddressInfo residenceAddress = CustomerAddressInfo.builder()
                    .customerNo(customerNo)
                    .channel(channel)
                    .uid(uid)
                    .addressType(desc)
                    .address(residence)
                    .createdAt(applyInfo.getCreatedAt())
                    .updatedAt(applyInfo.getUpdatedAt()).build();
            // 工作地址不在现有数据中，则添加
            if (addressInfoMap == null || !addressInfoMap.containsKey(desc)) {
                parseAndSetAddresses(residence, residenceAddress);
                addressInfoList.add(residenceAddress);
            } else {
                boolean b = addressInfoMap.get(desc).stream().anyMatch(x ->
                        StringUtils.equals(residence, x.getAddress())
                );
                if (!b) {
                    parseAndSetAddresses(residence, residenceAddress);
                    addressInfoList.add(residenceAddress);
                }
            }
        }
        // 居住地址
        String residentialAddress = applyInfo.getResidentialAddress();
        String residentialDetailAddress = applyInfo.getResidentialDetailAddress();
        if (StringUtils.isNotBlank(residentialAddress) || StringUtils.isNotBlank(residentialDetailAddress)) {
            String desc = CustomerAddressType.RESIDENCE_ADDRESS.getDesc();
            String addressResidential = StringUtils.isNotBlank(residentialDetailAddress) ? residentialDetailAddress : residentialAddress;
            CustomerAddressInfo householdAddress = CustomerAddressInfo.builder()
                    .customerNo(customerNo)
                    .channel(channel)
                    .uid(uid)
                    .addressType(desc)
                    .address(addressResidential)
                    .createdAt(applyInfo.getCreatedAt())
                    .updatedAt(applyInfo.getCreatedAt()).build();
            // 居住地址不在现有数据中，则添加
            if (addressInfoMap == null || !addressInfoMap.containsKey(desc)) {
                parseAndSetAddresses(StringUtils.isNotBlank(residentialAddress) ? residentialAddress : residentialDetailAddress, householdAddress);
                customerAddressInfoRepo.save(householdAddress);
                mainInfo.setResidenceAddressId(householdAddress.getId());
            } else {
                boolean b = addressInfoMap.get(desc).stream().anyMatch(x ->
                        StringUtils.equals(residentialDetailAddress, x.getAddress())
                );
                if (!b) {
                    parseAndSetAddresses(StringUtils.isNotBlank(residentialAddress) ? residentialAddress : residentialDetailAddress, householdAddress);
                    customerAddressInfoRepo.save(householdAddress);
                    mainInfo.setResidenceAddressId(householdAddress.getId());
                }
            }
        }
        // 居住地址
        String thirdAddress = thirdApplyInfo.getAddress();
        String thirdDetailAddress = thirdApplyInfo.getDetailAddress();
        if (StringUtils.isNotBlank(thirdAddress) || StringUtils.isNotBlank(thirdDetailAddress)) {
            if (!StringUtils.equals(thirdDetailAddress, residentialDetailAddress)) {
                String desc = CustomerAddressType.RESIDENCE_ADDRESS.getDesc();
                String addressThird = StringUtils.isNotBlank(thirdDetailAddress) ? thirdDetailAddress : thirdAddress;
                CustomerAddressInfo householdAddress = CustomerAddressInfo.builder()
                        .customerNo(customerNo)
                        .channel(channel)
                        .uid(uid)
                        .addressType(desc)
                        .address(addressThird)
                        .createdAt(applyInfo.getUpdatedAt())
                        .updatedAt(applyInfo.getUpdatedAt()).build();
                parseAndSetAddresses(thirdAddress, householdAddress);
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
     * 解析并设置客户地址信息。
     * 该方法通过解析居住地字符串，提取并设置客户地址信息中的省份、城市和乡镇（国家）。
     * 使用AddressParseUtil工具类来解析地址，如果解析成功，则更新客户地址信息对象。
     *
     * @param residence        客户的居住地字符串，用于解析地址信息。
     * @param addressInfo 客户地址信息对象，用于存储解析后的地址信息。
     */
    public static void parseAndSetAddresses(String residence, CustomerAddressInfo addressInfo) {
        if (StringUtils.isBlank(residence)) {
            return;
        }
        try {
            if (StringUtils.isBlank(addressInfo.getCity()) || StringUtils.isBlank(addressInfo.getProvince())) {
                AddressParserService.AddressParserResult component = addressParserService.parseAddress(residence);
                if (component != null) {
                    addressInfo.setProvince(component.getProvinceName());
                    addressInfo.setCity(component.getCityName());
                    addressInfo.setCountryTown(component.getDistrictName());
                }
            }
        } catch (Exception e) {
            LogUtil.warn("地址解析失败", "parseAndSetAddresses", e);
        }
    }

    /**
     * 处理用户申请信息中的联系人信息，将联系人信息转换为CustomerContactInfo对象并保存。
     *
     * @param data 用户申请信息
     */
    protected void processContactInfo(UserApplyInfo data, String customerNo, String channel) {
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
                    .contactInfoRemark("{\"source\":\"进件信息表迁移\"}")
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
                    .contactName(commonName)
                    .contactType("一般联系人")
                    .contactRelation(ContactRelationEnum.USER_RELATION_OTHER.name())
                    .contactOrder((byte) 2)
                    .isValid(CollectionUtils.isEmpty(contactInfoList) || contactInfoList.stream().noneMatch(c -> c.getContactOrder() == 1))
                    .uid(uid)
                    .customerNo(customerNo)
                    .channel(channel)
                    .createdAt(data.getCreatedAt())
                    .updatedAt(data.getCreatedAt())
                    .contactInfoRemark("{\"source\":\"进件信息表迁移\"}")
                    .build();
            String finalCommonName = commonName;
            if (commonContact.getIsValid() || contactInfoList.stream()
                    .noneMatch(c -> StringUtils.equals(commonMobile, c.getContactMobile()) && StringUtils.equals(finalCommonName, c.getContactName()))) {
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
     * @param data      渠道信息
     * @param customerNo        客户号
     * @param channel       渠道
     */
    private void processEducation(UserApplyInfo data, String customerNo, String channel) {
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
            educationInfo.setUpdatedAt(new Date());
            educationInfo.setCreatedAt(data.getCreatedAt());
            customerEducationInfoRepo.save(educationInfo);
            return;
        }
        CustomerEducationInfo educationInfo = infos.get(0);
        if (!StringUtils.equals(educationInfo.getAcademic(), academic)) {
            educationInfo.setAcademic(academic);
            educationInfo.setUpdatedAt(new Date());
            customerEducationInfoRepo.updateByPrimaryKey(educationInfo);
        }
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
    protected CustomerChannelInfo buildChannelInfo(UserApplyInfo data, UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo,
                                                   String uid, String customerNo, String channel) {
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

    @Override
    public boolean compareData(UserApplyInfo data, String pkType, Object pk) {
        StringBuilder warnMsg = new StringBuilder();
        // 进件信息比对
        // 1. personas查询进件信息接口逻辑执行
        UserApplyInfoResp applyInfo = personasUserApplyInfoService.getLatestUserApplyInfo(data);
        // 2. 新客户中心查询客户信息逻辑执行
        String uid = data.getUid();
        CustomerInfoDto customer = customerService.findCustomer(CustomerQueryReq.builder().uid(uid)
                .customerInfoTypeSet(new HashSet<>(Arrays.asList(CustomerInfoType.values()))).build());
        UserApplyInfoResp customerInfo = CustomerConvertUtil.convertToApplyInfoResp(customer);
        // 3. 数据比对
        String fieldsEquals = ObjectCompareUtil.fieldsEquals(applyInfo, customerInfo,
                migrationConfigs.getCompareExcludeFields().get(DataType.CUSTOMER_INFO.name()));
        StringBuilder fieldsEqualsBuilder = new StringBuilder(fieldsEquals == null ? "" : fieldsEquals);
        customerInfoCompareService.otherFieldsCompare(applyInfo, customerInfo, fieldsEqualsBuilder);
        customerInfoCompareService.otherFieldsCompareWarn(applyInfo, customerInfo, warnMsg);

        if (StringUtils.isNotBlank(fieldsEqualsBuilder)) {
            throw CompareException.of("进件信息比对异常:" + fieldsEqualsBuilder);
        }
        // 客户信息比对
        // 1. personas查询客户信息接口逻辑执行
        CustomerInfoRes customerInfoRes1 = personasUserService.queryCustomerInfo(data);
        // 2. 新客户中心客户信息转换逻辑执行
        CustomerInfoRes customerInfoRes2 = CustomerConvertUtil.convertToCustomerInfoRes(customer);
        // 3. 数据比对
        fieldsEquals = ObjectCompareUtil.fieldsEquals(customerInfoRes1, customerInfoRes2,
                migrationConfigs.getCompareExcludeFields().get(DataType.CUSTOMER_INFO.name()));
        if (StringUtils.isNotBlank(fieldsEquals)) {
            warnMsg.append("客户信息比对异常:").append(fieldsEquals).append(";");
        }
        // 实名信息比对
        UserRealInfo userRealInfo1 = cardUserService.queryUserRealInfo(uid);
        UserRealInfo userRealInfo2 = CustomerConvertUtil.convertToUserRealInfo(customer);
        // 只比对未注销的用户实名信息
        if (!StringUtils.equals(customer.getCustomerMainDto().getStatus(), CustomerStatusEnum.CLOSED.name())
                && (userRealInfo1 != null || BooleanUtils.isTrue(customer.getCustomerMainDto().getRealname()))) {
            fieldsEquals = ObjectCompareUtil.fieldsEquals(userRealInfo1, userRealInfo2);
            if (StringUtils.isNotBlank(fieldsEquals)) {
                warnMsg.append("实名信息比对异常:").append(fieldsEquals).append(";");
            }
        }
        String channel = ChannelConvertAspect.channelConvert(data.getChannel(), commonConfigs.getChannelConvertMapper());
        if (StringUtils.isBlank(channel)) {
            channel = "HB";
        }
        data.setChannel(channel);
        // 数据库字段比对
        UserApplyInfoParse.ThirdApplyInfoBo thirdApplyInfo = UserApplyInfoParse.parseThirdApplyInfo(data.getThirdApplyInfo());
        // 1. 主数据比对
        CustomerMainInfo mainInfo = customerMainInfoRepo.findOneByUid(uid);
        customerInfoCompareService.compareMainInfo(data, thirdApplyInfo, mainInfo);
        // 2. 地址信息比对
        List<CustomerAddressInfo> addressInfos = customerAddressInfoRepo.findAll(uid, null);
        customerInfoCompareService.compareAddressInfo(data, thirdApplyInfo, addressInfos);
        // 3. 学历比对
        List<CustomerEducationInfo> educationInfos = customerEducationInfoRepo.findAll(uid, null);
        customerInfoCompareService.compareEducationInfo(data, educationInfos);
        // 4. 号码比对
        List<CustomerMobileInfo> mobileInfos = customerMobileInfoRepo.findAllByUid(uid, null);
        customerInfoCompareService.compareMobileInfo(data, mobileInfos);
        // 5. 联系人比对
        List<CustomerContactInfo> contactInfos = customerContactInfoRepo.findAll(uid, null);
        customerInfoCompareService.compareContactInfo(data, contactInfos);
        // 6. 实名信息比对
        UserRealInfo realInfo = cardUserService.queryUserRealInfo(uid);
        try {
            customerInfoCompareService.compareRealInfo(realInfo, mainInfo);
        } catch (IDataSynHandle.CompareException e) {
            warnMsg.append(e.getMessage()).append(";");
        }
        // 7. 渠道信息比对
        List<CustomerChannelInfo> channelInfos = customerChannelInfoRepo.findByUid(uid);
        Condition<UserApplyChannelInfo> condition = new Condition<>(UserApplyChannelInfo.class);
        condition.and().andEqual(UserApplyChannelInfo::getUid, uid);
        List<UserApplyChannelInfo> applyChannelInfos = userApplyChannelInfoMapper.findAllByCondition(condition);
        customerInfoCompareService.compareChannelInfo(data, thirdApplyInfo, applyChannelInfos, channelInfos, warnMsg);
        customerInfoCompareService.compareChannelInfoWarn(data, thirdApplyInfo, applyChannelInfos, channelInfos, warnMsg);
        // 8. 对比工作信息
        UserOccupationInfoBo occupationInfo = userJobSynHandle.getOccupationInfo(uid);
        customerInfoCompareService.compareJobInfo(occupationInfo, mainInfo);
        if (warnMsg.length() > 0) {
            String warnMsgStr = warnMsg.toString();
            if (StringUtils.contains(warnMsgStr, "客户信息比对异常:mobile")) {
                Condition<User> conditionUser = new Condition<>(User.class);
                conditionUser.and().andEqual(User::getUid, data.getUid());
                List<User> list = userMapper.findAllByCondition(condition);
                contactFix(list.get(0), mainInfo.getCustomerNo(), channel);
            }
            throw SkipSynException.of(warnMsgStr);
        }
        return true;
    }

    @Resource
    private CustomerMainInfoFixHandle customerMainInfoFixHandle;

    @Override
    public boolean dataRepair(UserApplyInfo data, String dataPkType, String dataPk, String errorMsg) {
        if (data == null) {
            return true;
        }
        if (StringUtils.equals(errorMsg, "客户不存在")) {
            if (StringUtils.isBlank(data.getIdentificationNo()) && StringUtils.isBlank(data.getName())) {
                return true;
            }
        }
        String uid = data.getUid();
        if (StringUtils.contains(errorMsg, "渠道比对失败")
                || StringUtils.contains(errorMsg, "Duplicate key cn.caijiajia.customercenter.customer.po.CustomerChannelInfo")) {
            Condition<CustomerChannelInfo> condition = new Condition<>(CustomerChannelInfo.class);
            condition.and().andEqual(CustomerChannelInfo::getUid, uid);
            customerChannelInfoRepo.delete(condition);
            Condition<UserApplyChannelInfo> condition2 = new Condition<>(CustomerChannelInfo.class);
            condition2.and().andEqual(UserApplyChannelInfo::getUid, uid);
            List<UserApplyChannelInfo> applyChannelInfos = userApplyChannelInfoMapper.findAllByCondition(condition2);
            for (UserApplyChannelInfo applyChannelInfo : applyChannelInfos) {
                userApplyChannelInfoSynHandle.synData(applyChannelInfo);
            }
        }
        LockUtil.createCustomerLock(() -> proxy.userReSyn(data, uid), data.getUid());
        return compareData(data, dataPkType, dataPk);
    }

    @Transactional(transactionManager = "transactionManager0", rollbackFor = RuntimeException.class, propagation = Propagation.REQUIRES_NEW)
    public boolean userReSyn(UserApplyInfo data, String uid) {
        CustomerMainInfo mainInfo = customerMainInfoRepo.findOneByUid(uid);
        if (mainInfo != null) {
            customerMainInfoRepo.deleteByPrimaryKey(mainInfo.getId());
            Condition<CustomerAddressInfo> condition = new Condition<>(CustomerAddressInfo.class);
            condition.and().andEqual(CustomerAddressInfo::getUid, uid);
            customerAddressInfoRepo.delete(condition);
        }
        return synDataProcess(data);
    }

    /**
     * 联系方式修复
     * @param user 用户申请数据
     * @param customerNo 客户编号
     * @param channel 渠道
     */
    protected void contactFix(User user, String customerNo, String channel) {
        List<CustomerMobileInfo> mobileInfos = customerMobileInfoRepo.findAllByUid(user.getUid(), channel);
        String mobile = user.getMobile();
        if (StringUtils.isNotBlank(mobile)) {
            CustomerMobileInfo mobileInfo = new CustomerMobileInfo();
            mobileInfo.setCustomerNo(customerNo);
            mobileInfo.setMobile(mobile);
            mobileInfo.setChannel(channel);
            mobileInfo.setCreatedAt(user.getUpdatedAt());
            mobileInfo.setUpdatedAt(new Date());
            mobileInfo.setIsValid(true);
            mobileInfo.setUid(user.getUid());
            mobileInfo.setMobileType(MobileTypeEnum.REIGSTER.getDesc());
            if (CollectionUtils.isEmpty(mobileInfos) || mobileInfos.stream().noneMatch(m ->
                    StringUtils.equals(m.getMobile(), mobile) && StringUtils.equals(m.getMobileType(), MobileTypeEnum.REIGSTER.getDesc()))) {
                customerMobileInfoRepo.save(mobileInfo);
            }
        }
    }

}