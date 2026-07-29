package cn.caijiajia.customercenter.customer.service.impl;

import cn.caijiajia.customercenter.base.enums.*;
import cn.caijiajia.customercenter.base.req.CustomerMobileReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerCreateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.ContactCollectionSaveReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerAddressCreateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactCreateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactForm;
import cn.caijiajia.customercenter.base.resp.customer.CustomerAddressDto;
import cn.caijiajia.customercenter.base.util.*;
import cn.caijiajia.customercenter.customer.po.CustomerAddressInfo;
import cn.caijiajia.customercenter.customer.po.CustomerContactInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMobileInfo;
import cn.caijiajia.customercenter.customer.producer.CustomerProducer;
import cn.caijiajia.customercenter.customer.repository.CustomerAddressInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerContactInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerMobileInfoRepo;
import cn.caijiajia.customercenter.customer.service.*;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.AddressParserService;
import cn.caijiajia.customercenter.customer.util.ContactUtil;
import cn.caijiajia.customercenter.customer.util.RecognitionInfoUtil;
import cn.caijiajia.customercenter.customer.verify.CustomerContactVerify;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.customercenter.base.enums.ContactRelationEnum.USER_RELATION_OTHER;

@Slf4j
@Service
public class CustomerContactServiceImpl implements ICustomerContactService {

    @Resource
    private CustomerContactVerify customerContactVerify;

    @Resource
    private ICustomerMainService customerMainService;

    @Resource
    private ICustomerContactCollectionService customerContactCollectionService;

    @Resource
    private CustomerSnapshotService snapshotService;

    @Resource
    private CustomerContactInfoRepo customerContactInfoRepo;

    @Resource
    private CustomerMobileInfoRepo customerMobileInfoRepo;

    @Resource
    private CustomerAddressInfoRepo customerAddressInfoRepo;

    @Resource
    private ModelMapper modelMapper;

    @Resource(name = "mainThreadPoolTaskExecutor")
    private ThreadPoolTaskExecutor mainThreadPoolTaskExecutor;

    @Resource
    private CustomerFixService customerFixService;

    @Resource
    private CustomerProducer ccustomerProducer;

    @Resource
    private AddressParserService addressParserService;

    @Override
    public void createCustomerMobileHandle(CustomerCreateReq req) {
        CustomerMobileInfo destMobileInfo = modelMapper.map(req, CustomerMobileInfo.class);
        destMobileInfo.setCustomerNo(req.getCustomerNo());
        destMobileInfo.setMobileType(MobileTypeEnum.REIGSTER.getDesc());
        CustomerMobileInfo srcMobileInfo = customerMobileInfoRepo.findOne(req.getUid(), req.getChannel(), req.getMobile());
        if (srcMobileInfo == null) {
            // 新增联系方式
            customerMobileInfoRepo.save(destMobileInfo);
        } else {
            // 更新联系方式
            String mobileType = srcMobileInfo.getMobileType() == null ? "" : srcMobileInfo.getMobileType();
            List<String> mobileTypes = new ArrayList<>(Arrays.asList(mobileType.split(",")));
            if (mobileTypes.contains(MobileTypeEnum.REIGSTER.getDesc())) {
                return;
            }
            mobileTypes.add(MobileTypeEnum.REIGSTER.getDesc());
            destMobileInfo.setMobileType(String.join(",", mobileTypes));
            destMobileInfo.setId(srcMobileInfo.getId());
            destMobileInfo.setMobileType(MobileTypeEnum.REIGSTER.getDesc());
            customerMobileInfoRepo.updateByPrimaryKey(destMobileInfo);
        }
        // 新增联系服务信息
        ContactCollectionSaveReq contactCollectionBo = buildSelfCollectionBo(req.getUid(), req.getChannel(), req.getCustomerNo(), req.getName(), req.getMobile());
        ThreadUtil.execute(mainThreadPoolTaskExecutor, () -> customerContactCollectionService.addContactCollection(contactCollectionBo), "saveSelfCollection");

    }

    /**
     * 添加客户联系方式
     * 一个渠道内不允许有重复的联系方式，但多个渠道可以重复
     *
     * @param req 用户ID
     */
    @Override
    public void addCustomerMobile(CustomerMobileReq req) {
        CustomerMobileInfo srcMobileInfo = customerMobileInfoRepo.findOne(req.getUid(), req.getChannel(), req.getMobile());
        CustomerMainInfo customer = customerMainService.findCustomerByUid(req.getUid());
        if (srcMobileInfo != null && StringUtils.equals(srcMobileInfo.getMobileType(), req.getMobileType().getDesc())) {
            if (srcMobileInfo.getIsValid() == req.getIsValid()) {
                return;
            } else {
                srcMobileInfo.setIsValid(req.getIsValid());
                customerMobileInfoRepo.updateByPrimaryKey(srcMobileInfo);
            }
        } else {
            customerContactVerify.customerMobileAddVerify(req, customer);
            CustomerMobileInfo destMobileInfo = modelMapper.map(req, CustomerMobileInfo.class);
            destMobileInfo.setCustomerNo(customer.getCustomerNo());
            destMobileInfo.setMobileType(req.getMobileType().getDesc());
            customerMobileInfoRepo.save(destMobileInfo);
        }
        if (req.getIsValid()) {
            // 新增联系服务信息
            ContactCollectionSaveReq contactCollectionBo = buildSelfCollectionBo(req.getUid(), req.getChannel(), customer.getCustomerNo(), customer.getName(), req.getMobile());
            ThreadUtil.execute(mainThreadPoolTaskExecutor, () -> customerContactCollectionService.addContactCollection(contactCollectionBo), "saveSelfCollection");
        }
    }

    /**
     * 查找客户手机号信息
     *
     * @param uid     用户ID
     * @param channel 渠道（非必传）
     * @return 客户手机号信息
     */
    @Override
    public List<CustomerMobileInfo> findMoblieList(String uid, String channel) {
        return customerMobileInfoRepo.findAllByUid(uid, channel);
    }

    @Override
    public List<CustomerMobileInfo> lastMobileInfo(String customerNo, MobileTypeEnum mobileType) {
        return customerMobileInfoRepo.findLastMobile(customerNo, mobileType.getDesc());
    }

    /**
     * 构建用户个人的联系方式
     *
     * @param uid        用户id
     * @param channel    渠道
     * @param customerNo 客户号
     * @param name       姓名
     * @param mobile     手机号
     * @return 联系服务信息BO
     */
    private ContactCollectionSaveReq buildSelfCollectionBo(String uid, String channel, String customerNo, String name, String mobile) {
        ContactCollectionSaveReq.PhoneInfo phoneInfo = ContactCollectionSaveReq.PhoneInfo.builder()
                .phoneType(PhoneTypeEnum.PHONE_TYPE_REGISTER_PHONE)
                .phone(mobile)
                .useName(name)
                .useRelation(ContactRelationEnum.USER_RELATION_SELF)
                .build();
        return ContactCollectionSaveReq.builder()
                .channel(channel)
                .phoneInfoList(Collections.singletonList(phoneInfo))
                .sourceScene(ContactSourceSceneEnum.SOURCE_SCENE_HB_REGISTER)
                .sourceSystem(ParameterThreadLocal.getRequester())
                .uid(uid)
                .customerNo(customerNo)
                .build();
    }

    /**
     * 查找客户联系人(只查询有效的联系人)
     *
     * @param uid          用户ID
     * @param channel      渠道（非必传）
     * @param queryHistory 是否查询历史数据
     * @return 客户主要信息
     */
    @Override
    public List<CustomerContactInfo> findContactList(String uid, String channel, boolean queryHistory) {
        List<CustomerContactInfo> customerContactInfoList;
        if (queryHistory) {
            customerContactInfoList = customerContactInfoRepo.findAll(uid, channel);
        } else {
            customerContactInfoList = customerContactInfoRepo.findAllValid(uid, channel);
        }
        customerContactInfoList.forEach(contact -> contact.setContactName(ContactUtil.filterNameEmojiCharacter(contact.getContactName())));
        return customerContactInfoList;
    }

    /**
     * 处理客户联系人信息
     * 会先将现有的所有联系人状态置为历史，然后写入新的联系人
     *
     * @param req      客户信息请求
     * @param mainInfo 客户主要信息
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    @Override
    public void createCustomerContactInfo(CustomerCreateReq req, CustomerMainInfo mainInfo) {
        if (CollectionUtils.isEmpty(req.getContactList())) {
            return;
        }
        CustomerContactCreateReq customerCreateReq = modelMapper.map(req, CustomerContactCreateReq.class);
        // 数据校验
        customerContactVerify.customerContactCreateVerify(customerCreateReq, mainInfo);
        createContactList(customerCreateReq);
    }

    /**
     * 覆盖联系人信息
     *
     * @param req 新的联系人列表
     * @return 插入成功的联系人的数量
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    @Override
    public int overrideContactList(CustomerContactCreateReq req) {
        final String uid = req.getUid();
        CustomerMainInfo customer = customerMainService.findCustomerByUid(uid);
        //数据校验
        customerContactVerify.customerContactCreateVerify(req, customer);
        req.setCustomerNo(customer.getCustomerNo());
        return createContactList(req);
    }

    /**
     * 追加地址信息
     *
     * @param req 新的地址信息
     * @return 插入成功的地址的数量
     */
    @Override
    public Long addAddress(CustomerAddressCreateReq req) {
        CustomerMainInfo customer = customerMainService.findCustomerNotCache(req.getUid(), req.getCustomerNo());
        if (customer == null) {
            ExceptionUtil.throwException(CodeEnum.CUSTOMER_NOT_EXIST);
        }
        // 记录识别信息
        snapshotService.setRecognitionInfo(RecognitionInfoUtil.addressRecognitionJson(req.getAddressRecognitionType(), req.getAddressRecognitionSerial()));
        req.setCustomerNo(customer.getCustomerNo());
        CustomerAddressInfo customerAddressInfo = modelMapper.map(req, CustomerAddressInfo.class);
        customerAddressInfo.setAddressType(req.getAddressType().getDesc());
        parseAndSetAddresses(req.getAddress(), req.getProvince(), customerAddressInfo);
        return saveAddressIfChanged(customerAddressInfo);
    }

    /**
     * 保存地址信息，如果相同地址类型的最新地址数据一致则跳过保存
     *
     * @param addressInfo 待保存的地址信息（需包含customerNo和addressType）
     * @return 地址ID（已有记录ID或新插入记录ID）
     */
    private Long saveAddressIfChanged(CustomerAddressInfo addressInfo) {
        CustomerAddressInfo latestAddress = customerAddressInfoRepo.findByCustomerNoAndAddressTypeLast(
                addressInfo.getCustomerNo(), addressInfo.getAddressType());
        if (latestAddress != null && isSameAddress(latestAddress, addressInfo)) {
            log.info("地址数据未变更，跳过保存，复用已有地址ID={}，uid={}，addressType={}",
                    latestAddress.getId(), addressInfo.getUid(), addressInfo.getAddressType());
            return latestAddress.getId();
        }
        customerAddressInfoRepo.save(addressInfo);
        return addressInfo.getId();
    }

    /**
     * 比较两个地址对象的核心业务字段是否一致
     *
     * @param existing 数据库中已有的地址
     * @param current  当前待保存的地址
     * @return true-地址一致，false-地址不一致
     */
    private boolean isSameAddress(CustomerAddressInfo existing, CustomerAddressInfo current) {
        return StringUtils.equals(existing.getAddress(), current.getAddress())
                && StringUtils.equals(existing.getProvince(), current.getProvince())
                && StringUtils.equals(existing.getCity(), current.getCity())
                && StringUtils.equals(existing.getCountryTown(), current.getCountryTown())
                && StringUtils.equals(existing.getLongitude(), current.getLongitude())
                && StringUtils.equals(existing.getLatitude(), current.getLatitude());
    }

    @Override
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void createCustomerAddress(CustomerCreateReq req, CustomerMainInfo mainInfo) {
        // 申请地址构建
        CustomerAddressInfo applyAddress = getCustomerApplyAddress(req, mainInfo);
        if (applyAddress != null && !applyAddress.isEmpty()) {
            parseAndSetAddresses(req.getAddress(), applyAddress);
            Long applyAddressId = saveAddressIfChanged(applyAddress);
            log.info("创建地址信息完成，申请地址:{}", applyAddress);
            mainInfo.setApplyAddressId(applyAddressId);
        }
        if (StringUtils.isNotBlank(req.getContactAddress())) {
            // 联系地址
            CustomerAddressInfo contactAddress = CustomerAddressInfo.builder()
                    .customerNo(mainInfo.getCustomerNo())
                    .channel(req.getChannel())
                    .uid(req.getUid())
                    .addressType(CustomerAddressType.CONTACT_ADDRESS.getDesc())
                    .address(req.getContactAddress()).build();
            parseAndSetAddresses(req.getContactAddress(), contactAddress);
            saveAddressIfChanged(contactAddress);
        }
        if (StringUtils.isNotBlank(req.getIdentificationAddress())) {
            // 户籍地址
            CustomerAddressInfo householdAddress = CustomerAddressInfo.builder()
                    .customerNo(mainInfo.getCustomerNo())
                    .channel(req.getChannel())
                    .uid(req.getUid())
                    .addressType(CustomerAddressType.HOUSEHOLD_ADDRESS.getDesc())
                    .address(req.getIdentificationAddress()).build();
            parseAndSetAddresses(req.getIdentificationAddress(), householdAddress);
            saveAddressIfChanged(householdAddress);
        }
    }

    /**
     * 创建联系人信息
     *
     * @param req 新的联系人信息
     * @return 插入成功的联系人的数量
     */
    private CustomerAddressInfo getCustomerApplyAddress(CustomerCreateReq req, CustomerMainInfo mainInfo) {
        return CustomerAddressInfo.builder()
                .customerNo(mainInfo.getCustomerNo())
                .channel(req.getChannel())
                .uid(req.getUid())
                .addressType(CustomerAddressType.APPLY_LBS_ADDRESS.getDesc())
                .address(req.getAddress())
                .city(req.getCity())
                .countryTown(req.getCountryTown())
                .province(req.getProvince())
                .latitude(req.getLatitude())
                .longitude(req.getLongitude()).build();
    }

    /**
     * 查找地址信息
     *
     * @param uid         用户ID
     * @param channel     渠道（非必传）
     * @param addressType 地址类型
     * @return 地址信息
     */
    @Override
    public List<CustomerAddressDto> findAddressList(String uid, String channel, String addressType) {
        List<CustomerAddressInfo> addressInfos = customerAddressInfoRepo.findByAddressType(uid, channel, addressType);
        return ResponseUtil.mapAll(addressInfos, CustomerAddressDto.class);
    }

    /**
     * 查找最新的地址信息
     *
     * @param uid         用户ID
     * @return 地址信息
     */
    @Override
    public CustomerAddressDto findLastLBSAddress(String uid) {
        CustomerMainInfo customer = customerMainService.findCustomer(uid, null);
        if (customer == null) {
            ExceptionUtil.throwExceptionAndPrintLog(CodeEnum.CUSTOMER_NOT_EXIST, "addressQuery", uid);
        }
        customerFixService.fixCustomerApplyAddress(customer, null);
        if (customer.getApplyAddressId() == null) {
            return null;
        }
        CustomerAddressInfo addressInfo = customerAddressInfoRepo.findByPrimaryKey(customer.getApplyAddressId());
        if (addressInfo == null) {
            return null;
        }
        return modelMapper.map(addressInfo, CustomerAddressDto.class);
    }

    @Override
    public List<CustomerAddressDto> findCustomerAddress(CustomerMainInfo customerMainInfo) {
        if (customerMainInfo == null) {
            return new ArrayList<>(0);
        }
        Long applyAddressId = customerMainInfo.getApplyAddressId();
        Long residenceAddressId = customerMainInfo.getResidenceAddressId();
        List<CustomerAddressInfo> addressInfos = customerAddressInfoRepo.findByIds(asList(applyAddressId, residenceAddressId));
        CustomerAddressInfo lendResidenceAddress = customerAddressInfoRepo.findByCustomerNoAndAddressTypeLast(customerMainInfo.getCustomerNo(), CustomerAddressType.LEND_RESIDENCE_ADDRESS.getDesc());
        if (lendResidenceAddress != null) {
            addressInfos.add(lendResidenceAddress);
        }
        return ResponseUtil.mapAll(addressInfos, CustomerAddressDto.class);
    }

    @Override
    public void deleteByUid(String uid) {
        // 删除手机号码信息
        customerMobileInfoRepo.deleteAll(uid);
        // 删除地址信息
        customerAddressInfoRepo.deleteAll(uid);
        // 删除联系人信息
        customerContactInfoRepo.deleteAll(uid, null);
    }

    /**
     * 创建联系人信息
     *
     * @param req 联系人操作请求
     * @return 插入数据条数
     */
    private int createContactList(CustomerContactCreateReq req) {
        String uid = req.getUid();
        String channel = req.getChannel();
        List<CustomerContactForm> contactList = req.getContactList();
        List<CustomerContactInfo> beforeContactInfo = customerContactInfoRepo.findAllValid(uid, channel);
        snapshotService.setBeforeContactInfo(beforeContactInfo);
        int result = 0;
        // 补件手机号列表如果有两个相同手机号，只保留顺位最低的记录
        contactList = filterSameMobileContact(contactList);
        List<CustomerContactInfo> contactCollection = Lists.newArrayList();
        // 更新联系人信息
        for (CustomerContactForm dto : contactList) {
            CustomerContactInfo contactInfo = covertCustomerContactInfo(uid, channel, dto);
            contactCollection.add(contactInfo);
            // 填充扩展数据
            contactInfo.setCustomerNo(req.getCustomerNo());
            Map<String, String> map = MapUtil.of("source", req.getScene().name(), "bizSerial", req.getBizSerial());
            contactInfo.setContactInfoRemark(JSON.toJSONString(map));
            result = result + saveOrUpdateContactInfo(req, contactInfo);
        }
        List<CustomerContactInfo> afterContactInfos = customerContactInfoRepo.findAllValid(uid, channel);
        snapshotService.setAfterContactInfo(afterContactInfos);
        ThreadUtil.execute(mainThreadPoolTaskExecutor,
                () -> saveContactCollection(ContactSourceSceneEnum.SOURCE_SCENE_ADDITION_CONTACT, contactCollection), "saveContactCollection");
        return result;
    }

    /**
     * 保存或者更新联系人信息
     * <p>
     * 1、如果待保存的联系人手机号和现有的手机号没有重复的，直接将当前顺位的现有联系人置为失效，然后插入新的联系人信息
     * 2、如果待保存的联系人手机号和现有的手机号有重复的记录，继续如下判断
     * a、如果重复的记录顺位小于等于待保存的联系人顺位，继续判断
     * i、如果联系人姓名和关系都一致，则直接更新现有联系人的更新时间
     * ii、如果联系人姓名和关系不一致，将现有联系人置为失效，然后插入和重复联系人一样顺位的新的联系人信息
     * b、如果重复的记录顺位大于待保存的联系人顺位，直接将重复的记录置为失效，然后插入新的联系人信息
     *
     * @param req         请求参数
     * @param contactInfo 转化后的联系人信息
     * @return 插入数据条数
     */
    private int saveOrUpdateContactInfo(CustomerContactCreateReq req, CustomerContactInfo contactInfo) {
        String uid = req.getUid();
        String channel = req.getChannel();
        int result = 0;
        List<CustomerContactInfo> srcContacts = customerContactInfoRepo.findAllValid(uid, channel);
        List<CustomerContactInfo> sameMobileContactList = srcContacts.stream()
                .filter(contact -> StringUtils.equals(contact.getContactMobile(), contactInfo.getContactMobile()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(sameMobileContactList)) {
            // 如果为空，代表没有相同的手机号，判断是否有改顺位的记录，如果有则置为失效，然后插入新记录
            srcContacts.stream()
                    .filter(contact -> Objects.equals(contact.getContactOrder(), contactInfo.getContactOrder()))
                    .findFirst().ifPresent((o) -> customerContactInfoRepo.invalidContactList(Lists.newArrayList(o)));
            result = result + customerContactInfoRepo.saveAllByHints(Lists.newArrayList(contactInfo),
                    new Hints<CustomerContactInfo>().ignoreNullValue(true));
        } else {
            for (CustomerContactInfo sameMobileContact : sameMobileContactList) {
                // 防止 ID 回填
                contactInfo.setId(null);
                // 针对不同顺位的相同手机号记录做不通的处理
                if (sameMobileContact.getContactOrder() <= contactInfo.getContactOrder()) {
                    // 如果新增联系人和已有联系人姓名和关系都相同，则插入到只更新联系人列表中
                    if (StringUtils.equals(sameMobileContact.getContactName(), contactInfo.getContactName())
                            && StringUtils.equals(sameMobileContact.getContactRelation(), contactInfo.getContactRelation())) {
                        Map<String, String> remarkMap = MapUtil.of("source", req.getScene().name(), "bizSerial", req.getBizSerial());
                        sameMobileContact.setContactInfoRemark(JSON.toJSONString(remarkMap));
                        sameMobileContact.setUpdatedAt(new Date());
                        customerContactInfoRepo.updateByPrimaryKey(sameMobileContact);
                    } else {
                        // 如果新增联系人和已有联系人姓名和关系不相同，则把旧联系人插入到删除联系人列表中，新联系人插入到插入联系人列表中
                        contactInfo.setContactOrder(sameMobileContact.getContactOrder());
                        if (sameMobileContact.getContactOrder() == 1) {
                            contactInfo.setContactType("紧急联系人");
                        }
                        customerContactInfoRepo.invalidContactList(Lists.newArrayList(sameMobileContact));
                        result = result + customerContactInfoRepo.saveAllByHints(Lists.newArrayList(contactInfo),
                                new Hints<CustomerContactInfo>().ignoreNullValue(true));
                    }
                } else {
                    customerContactInfoRepo.invalidContactList(Lists.newArrayList(sameMobileContact));
                    // 如果相同的手机号是比更新的顺位大，则将新增的手机号更新到当前顺位
                    srcContacts.stream()
                            .filter(contact -> Objects.equals(contact.getContactOrder(), contactInfo.getContactOrder()))
                            .findFirst().ifPresent((o) -> customerContactInfoRepo.invalidContactList(Lists.newArrayList(o)));
                    result = result + customerContactInfoRepo.saveAllByHints(Lists.newArrayList(contactInfo),
                            new Hints<CustomerContactInfo>().ignoreNullValue(true));
                }
            }
        }
        return result;
    }

    /**
     * 该函数用于保存联系人信息集合。
     * 根据传入的场景枚举和联系人信息列表，
     * 构建一个联系人信息集合业务对象 {@link ContactCollectionSaveReq} ，
     * 并调用客户联系人集合服务 {@link ICustomerContactCollectionService} 添加联系人集合。
     *
     * @param sceneEnum    号码服务来源场景
     * @param contactInfos 联系人信息列表
     */
    private void saveContactCollection(ContactSourceSceneEnum sceneEnum,
                                       List<CustomerContactInfo> contactInfos) {
        if (CollectionUtils.isEmpty(contactInfos)) {
            return;
        }
        ContactCollectionSaveReq contactCollectionBo = ContactCollectionSaveReq.builder()
                .uid(contactInfos.get(0).getUid())
                .customerNo(contactInfos.get(0).getCustomerNo())
                .channel(contactInfos.get(0).getChannel())
                .sourceScene(sceneEnum)
                .sourceSystem(contactInfos.get(0).getChannel())
                .phoneInfoList(
                        contactInfos.stream()
                                .map(x -> ContactCollectionSaveReq.PhoneInfo.builder()
                                        .phone(x.getContactMobile())
                                        .useName(x.getContactName())
                                        .extendInfo(x.getContactInfoRemark())
                                        .useRelation(Enums.getIfPresent(ContactRelationEnum.class, x.getContactRelation()).or(USER_RELATION_OTHER))
                                        .phoneType(PhoneTypeEnum.valueByContactOrder(x.getContactOrder()))
                                        .build()).collect(Collectors.toList()))
                .build();
        Runnable runnable = () -> customerContactCollectionService.addContactCollection(contactCollectionBo);
        ThreadUtil.execute(mainThreadPoolTaskExecutor, runnable, "saveContactCollection");
    }

    /**
     * 联系人信息转换
     *
     * @param uid     用户ID
     * @param channel 渠道
     * @param dto     联系人请求信息
     * @return 客户联系人信息
     */
    private CustomerContactInfo covertCustomerContactInfo(String uid, String channel, CustomerContactForm dto) {
        String contactRelation = dto.getContactRelation() == null ? USER_RELATION_OTHER.name() : dto.getContactRelation().name();
        ContactSourceType contactSourceType = dto.getContactSourceType();
        return CustomerContactInfo.builder()
                .uid(uid)
                .channel(channel)
                .contactType(dto.getContactType())
                .contactName(dto.getContactName())
                .contactRelation(contactRelation)
                .contactSourceType(contactSourceType == null ? null : contactSourceType.name())
                .contactOrder(dto.getContactOrder())
                .contactMobile(dto.getContactMobile())
                .isValid(true)
                .contactInfoRemark(dto.getContactInfoRemark()).build();
    }

    /**
     * 过滤相同手机号联系人信息
     * <p>
     * 如果手机号相同，只保留顺位最小的数据
     *
     * @param targetContacts 待过滤的联系人列表
     */
    private List<CustomerContactForm> filterSameMobileContact(List<CustomerContactForm> targetContacts) {
        Map<String, List<CustomerContactForm>> sameMobileContactList = targetContacts.stream()
                .collect(Collectors.groupingBy(CustomerContactForm::getContactMobile));
        targetContacts.clear();
        sameMobileContactList.forEach((mobile, contactList) -> {
            CustomerContactForm minOrderContactInfo = contactList.stream()
                    .min(Comparator.comparingInt(CustomerContactForm::getContactOrder))
                    .orElse(null);
            if (Objects.nonNull(minOrderContactInfo)) {
                targetContacts.add(minOrderContactInfo);
            }
        });
        return targetContacts.stream().sorted(Comparator.comparingInt(CustomerContactForm::getContactOrder)).collect(Collectors.toList());
    }

    /**
     * 对需要保存的联系人列表进行数据过滤
     * 过滤逻辑：
     * 1. 若提交的联系人存在号码相同的联系人，只保留顺位最小的；
     * 2. 若提交的联系人存在顺位相同的，只保留的第一条；
     * 3. 若已存储的联系人存在和提交联系人存在相同的号码，只保留顺位最小的；
     *
     * @param targetContacts 提交的联系方式列表
     * @param srcContacts    现有的最新的联系方式列表
     * @return 需要保存的联系方式以及对应的顺位：key：联系方式，value：顺位
     */
    private Map<String, Byte> filterContactList(List<CustomerContactInfo> targetContacts, List<CustomerContactInfo> srcContacts) {
        Map<String, Byte> mobileOrderMap = new HashMap<>(targetContacts.size());
        // 提交的联系方式重复时只保留顺位最低的
        for (CustomerContactInfo targetContact : targetContacts) {
            String contactMobile = targetContact.getContactMobile();
            Byte contactOrder = targetContact.getContactOrder();
            if (mobileOrderMap.containsValue(contactOrder)) {
                LogUtil.warn("提交的联系人存在顺位相同", "filterContactList", contactOrder);
                continue;
            }
            mobileOrderMap.computeIfPresent(contactMobile, (k, ov) -> ov > contactOrder ? contactOrder : ov);
            mobileOrderMap.putIfAbsent(contactMobile, contactOrder);
        }
        Set<Byte> toSaveOrders = new HashSet<>(mobileOrderMap.values());
        // 如果存在有效的相同的联系方式，也只保留顺位最低的
        if (!CollectionUtils.isEmpty(srcContacts)) {
            srcContacts.forEach(oldContact -> {
                if (!toSaveOrders.contains(oldContact.getContactOrder())) {
                    mobileOrderMap.computeIfPresent(oldContact.getContactMobile(), (k, ov) -> ov >= oldContact.getContactOrder() ? null : ov);
                }
            });
        }
        return mobileOrderMap;
    }

    /**
     * 解析并设置客户地址信息。（兼容个人信息修改页面个人居住地址只传省的情况）
     * 该方法用于处理客户地址信息的解析和设置工作。如果传入的地址为空，则不进行任何操作。
     * 对于非空的地址信息，首先检查地址信息中城市和省份是否已存在。如果未设置或为空，
     * 则使用地址解析器解析传入的地址，并尝试更新地址信息中的省份、城市和城镇信息。
     *
     * @param address     待解析的地址字符串。
     * @param province    省
     * @param addressInfo 客户地址信息对象
     */
    private void parseAndSetAddresses(String address, String province, CustomerAddressInfo addressInfo) {
        parseAndSetAddresses(address, addressInfo);
        if (StringUtils.isEmpty(province)) {
            return;
        }
        try {
            // 只传省，且没有在地址中解析出省市区
            if (StringUtils.isBlank(addressInfo.getCity()) || StringUtils.isBlank(addressInfo.getProvince())) {
                AddressParserService.AddressParserResult component = addressParserService.parseAddress(province);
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
     * 解析并设置客户地址信息。
     * 该方法用于处理客户地址信息的解析和设置工作。如果传入的地址为空，则不进行任何操作。
     * 对于非空的地址信息，首先检查地址信息中城市和省份是否已存在。如果未设置或为空，
     * 则使用地址解析器解析传入的地址，并尝试更新地址信息中的省份、城市和城镇信息。
     *
     * @param address     待解析的地址字符串。
     * @param addressInfo 客户地址信息对象
     */
    private void parseAndSetAddresses(String address, CustomerAddressInfo addressInfo) {
        if (StringUtils.isEmpty(address)) {
            return;
        }
        try {
            if (StringUtils.isBlank(addressInfo.getCity()) || StringUtils.isBlank(addressInfo.getProvince())) {
                AddressParserService.AddressParserResult component = addressParserService.parseAddress(address);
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
     * 将两个地址ID列表合并为一个列表
     * @param applyAddressId        申请地址id
     * @param residenceAddressId    居住地址id
     * @return  列表
     */
    private List<Long> asList(Long applyAddressId, Long residenceAddressId) {
        List<Long> idList = new ArrayList<>();
        if (applyAddressId != null) {
            idList.add(applyAddressId);
        }
        if (residenceAddressId != null) {
            idList.add(residenceAddressId);
        }
        return idList;
    }

}
