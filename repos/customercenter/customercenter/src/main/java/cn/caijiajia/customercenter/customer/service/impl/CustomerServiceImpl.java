package cn.caijiajia.customercenter.customer.service.impl;

import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.*;
import cn.caijiajia.customercenter.base.msg.UserCloseMsg;
import cn.caijiajia.customercenter.base.req.BaseReq;
import cn.caijiajia.customercenter.base.req.CustomerMobileReq;
import cn.caijiajia.customercenter.base.req.customer.*;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerAddressCreateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerAddressForm;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactCreateReq;
import cn.caijiajia.customercenter.base.resp.CustomerEventDto;
import cn.caijiajia.customercenter.base.resp.customer.*;
import cn.caijiajia.customercenter.base.util.*;
import cn.caijiajia.customercenter.card.consumer.DeleteCardConsumer;
import cn.caijiajia.customercenter.card.service.CardService;
import cn.caijiajia.customercenter.customer.bo.CustomerInfoBaseBo;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.configuration.CustomerSwitchConfigs;
import cn.caijiajia.customercenter.customer.feignclient.LbsdataFeignClient;
import cn.caijiajia.customercenter.customer.feignclient.reps.LbsInfoBO;
import cn.caijiajia.customercenter.customer.po.*;
import cn.caijiajia.customercenter.customer.producer.CustomerEventBuilder;
import cn.caijiajia.customercenter.customer.producer.CustomerProducer;
import cn.caijiajia.customercenter.customer.service.*;
import cn.caijiajia.customercenter.customer.util.RecognitionInfoUtil;
import cn.caijiajia.customercenter.customer.verify.CustomerVerify;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * 客户信息核心操作服务
 *
 * @author 林选伟
 * @date 2024/4/29 17:20
 */
@Slf4j
@Service
public class CustomerServiceImpl implements ICustomerService {

    @Resource
    private ICustomerMainService customerMainService;

    @Resource
    private ICustomerChannelService customerChannelService;

    @Resource
    private ICustomerContactService customerContactService;

    @Resource
    private ICustomerWorkService customerWorkService;

    @Resource
    private ModelMapper modelMapper;

    @Resource
    private CustomerSnapshotService customerSnapshotService;

    @Autowired
    private CustomerVerify customerVerify;

    @Resource
    private ICustomerHashService customerHashService;

    @Resource
    private CardService cardService;

    @Resource
    private ICustomerEducationService customerEducationService;

    @Resource
    private CustomerProducer customerProducer;

    @Resource
    private LbsdataFeignClient lbsdataFeignClient;

    @Resource
    private CustomerFixService customerFixService;

    @Resource
    private ImagedataService imagedataService;

    @Resource
    private CharacterFilterService characterFilterService;

    @Resource
    private CommonConfigs commonConfigs;

    @Resource
    private DeleteCardConsumer deleteCardConsumer;

    @Resource
    private CustomerConfigs customerConfigs;

    @Resource
    private CustomerSwitchConfigs customerSwitchConfigs;

    /**
     * 创建交易客户
     *
     * @param req 客户信息
     * @return 客户号，若创建失败，为空
     */
    @Override
    public String preCreate(CustomerPreCreateReq req) {
        CustomerCreateReq customerCreateReq = new CustomerCreateReq();
        BeanUtil.copyProperties(req, customerCreateReq);
        // 查询客户信息
        final CustomerMainInfo customer = customerMainService.findCustomerNotCache(req.getUid(), req.getCustomerNo());
        if (customer != null) {
            // 存在则直接返回
            return customer.getCustomerNo();
        }
        // 不存在时创建用户主信息
        customerVerify.customerPreCreateVerify(req);
        // 创建客户
        final CustomerMainInfo mainInfo = customerMainService.createCustomer(customerCreateReq, CustomerRealnameStatus.INIT);
        customerCreateReq.setCustomerNo(mainInfo.getCustomerNo());
        customerSnapshotService.setAfterMainInfo(mainInfo);
        // 渠道信息处理
        customerChannelService.createCustomerChannelInfo(customerCreateReq);
        customerContactService.createCustomerMobileHandle(customerCreateReq);
        return mainInfo.getCustomerNo();
    }

    /**
     * 创建客户(只能由applycenter写入)
     * 进件：插入
     * 重申：覆盖更新
     *
     * @param req 客户信息
     * @return 是否成功
     */
    @Override
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public String create(CustomerCreateReq req) {
        // 数据预处理
        createReqPreProcess(req);
        // 1. 数据校验
        final CustomerMainInfo customer = customerMainService.findCustomer(req.getUid(), null);
        customerVerify.customerCreateVerify(req, customer);
        customerSnapshotService.setRecognitionInfo(RecognitionInfoUtil.allRecognitionJson(req.getCertificateRecognitionType(),
                req.getCertificateRecognitionSerial(), req.getAddressRecognitionType(), req.getAddressRecognitionSerial()));
        // 2. 创建用户主信息
        final CustomerMainInfo mainInfo = customerMainService.createCustomerMainInfo(req);
        final String customerNo = mainInfo.getCustomerNo();
        // 3. 插入渠道信息
        req.setCustomerNo(customerNo);
        customerChannelService.createCustomerChannelInfo(req);
        // 4. 处理联系信息
        customerContactService.createCustomerContactInfo(req, mainInfo);
        customerContactService.createCustomerAddress(req, mainInfo);
        customerContactService.createCustomerMobileHandle(req);
        // 审核手机号保存
        processAuditMobile(req);
        customerMainService.updateAddressId(customerNo, req.getUid(), mainInfo.getApplyAddressId(), null);
        // 5. 处理工作信息
        customerWorkService.createCustomerWorkInfo(req);
        // 6. 其他信息处理(Hash入库，调用卡实名，保存号码服务)
        createCustomerHash(req.getUid(), customerNo, req.getChannel(), req.getMobile(), req.getCertificateNo(), req.getName());
        // 7. 调用卡实名
        if (req.getRealnameTime() != null) {
            cardService.dealCardRealName(req.getUid(), req.getCustomerNo(), req.getCertificateNo());
        }
        // 8. 学历信息处理
        if (req.getAcademic() != null) {
            customerEducationService.saveCustomerEducation(modelMapper.map(req, CustomerEducationReq.class));
        }
        return customerNo;
    }

    @Override
    public String realName(CustomerRealNameReq realNameReq) {
        CustomerMainInfo customerMainInfo = customerMainService.findCustomerNotCache(realNameReq.getUid(), realNameReq.getCustomerNo());
        // 1. 数据校验
        customerVerify.realNameVerify(realNameReq, customerMainInfo);
        // 2. 更新客户实名状态
        if (realNameReq.getRealnameStatus().getCode() == customerMainInfo.getRealname()) {
            if (customerMainInfo.hasRealName()) {
                cardService.dealCardRealName(customerMainInfo.getUid(), customerMainInfo.getCustomerNo(), customerMainInfo.getCertificateNo());
            }
            return customerMainInfo.getCustomerNo();
        }
        customerMainService.updateCustomerRealnameStatus(customerMainInfo, realNameReq.getRealnameStatus(), realNameReq.getRealnameTime());
        // 3. 调用卡实名
        if (realNameReq.getRealnameStatus() == CustomerRealnameStatus.REALNAME) {
            cardService.dealCardRealName(customerMainInfo.getUid(), customerMainInfo.getCustomerNo(), customerMainInfo.getCertificateNo());
        }
        return customerMainInfo.getCustomerNo();
    }

    /**
     * 查询客户信息
     * 可以根据需要查询的信息类型查询不同的客户信息，可以查询多种类型
     *
     * @param customerQueryReq 客户信息查询请求
     * @return 客户信息
     */
    @Override
    public CustomerInfoDto findCustomer(CustomerQueryReq customerQueryReq) {
        CustomerInfoDto customerInfoDto = new CustomerInfoDto();
        String customerNo = customerQueryReq.getCustomerNo();
        String uid = customerQueryReq.getUid();
        Set<CustomerInfoType> typeSet = customerQueryReq.getCustomerInfoTypeSet();
        // 1. 查询主要信息
        CustomerMainInfo customerMainInfo = customerMainService.findCustomer(uid, customerNo,
                customerQueryReq.getCertificateType(), customerQueryReq.getCertificateNo());
        // 2. 数据校验
        customerVerify.customerQueryVerify(customerQueryReq, customerMainInfo);
        customerInfoDto.setCustomerNo(customerMainInfo.getCustomerNo());
        customerInfoDto.setUid(customerMainInfo.getUid());
        // 3. 主信息封装
        CustomerMainDto customerMainDto = modelMapper.map(customerMainInfo, CustomerMainDto.class);
        customerMainDto.setRealname(customerMainInfo.hasRealName());
        customerInfoDto.setCustomerMainDto(customerMainDto);
        uid = customerMainInfo.getUid();
        // 4. 构建其他信息
        String channel = customerQueryReq.getChannel();
        buildCustomerInfoDto(typeSet, channel, uid, customerInfoDto, customerMainInfo);
        // 数据处理
        characterFilterService.filterCustomerInfo(customerInfoDto);
        return customerInfoDto;
    }

    /**
     * 客户注销操作
     *
     * @param closeActionReq 客户信息注销请求
     * @return 注销结果
     */
    @Override
    public CustomerCloseActionResult customerCloseAction(CustomerCloseActionReq closeActionReq) {
        try {
            // 构造客户状态请求对象，设置用户ID和业务序列号
            CustomerStatusReq customerStatusReq = new CustomerStatusReq();
            customerStatusReq.setUid(closeActionReq.getUid());
            customerStatusReq.setBizSerial(closeActionReq.getBizSerial());
            customerStatusReq.setReason(closeActionReq.getReason());
            customerStatusReq.setScene(SceneEnum.MY_PAGE_MODIFY);
            customerStatusReq.setOperator("HB");
            // 调用客户服务接口，执行关闭操作
            close(customerStatusReq);

            // 执行注销卡操作
            UserCloseMsg userCloseMsg = UserCloseMsg.builder()
                    .uid(closeActionReq.getUid())
                    .bizSerial(closeActionReq.getBizSerial())
                    .reason(closeActionReq.getReason())
                    .scene(SceneEnum.CUSTOMER_OPERATE.name())
                    .closedTime(new Date()).build();
            deleteCardConsumer.receiveUserCloseMsg(JSON.toJSONString(Collections.singletonList(userCloseMsg)));

            // 发送注销消息
            customerProducer.sendCustomerCloseActionMsg(closeActionReq.getUid());
            return CustomerCloseActionResult.builder().result(true).build();
        } catch (Exception e) {
            log.error("customerCloseAction error", e);
        }
        return CustomerCloseActionResult.builder().result(false).build();
    }

    @Override
    public List<CustomerInfoDto> findCustomerBatch(CustomerBatchQueryReq batchQueryReq) {
        // 1. 数据校验
        customerVerify.customerQueryVerify(batchQueryReq);
        Set<CustomerInfoType> typeSet = batchQueryReq.getCustomerInfoTypeSet();
        // 2. 批量查询客户信息
        List<CustomerMainInfo> customerBatch = customerMainService.findCustomerBatch(batchQueryReq);
        if (CollectionUtils.isEmpty(customerBatch)) {
            return Collections.emptyList();
        }
        // 3. 批量信息封装
        return customerBatch.stream()
                .map(customerMainInfo -> {
                    CustomerInfoDto customerInfoDto = new CustomerInfoDto();
                    customerInfoDto.setCustomerNo(customerMainInfo.getCustomerNo());
                    customerInfoDto.setUid(customerMainInfo.getUid());
                    if (typeSet.contains(CustomerInfoType.MAIN_INFO)) {
                        // 主要信息处理
                        CustomerMainDto customerMainDto = modelMapper.map(customerMainInfo, CustomerMainDto.class);
                        customerMainDto.setRealname(customerMainInfo.hasRealName());
                        customerInfoDto.setCustomerMainDto(customerMainDto);
                    }
                    // 其他信息处理
                    buildCustomerInfoDto(typeSet, null, customerMainInfo.getUid(), customerInfoDto, customerMainInfo);
                    return customerInfoDto;
                })
                // 数据处理
                .peek(customerInfoDto -> characterFilterService.filterCustomerInfo(customerInfoDto))
                .collect(Collectors.toList());
    }

    /**
     * 构建客户信息Dto
     *
     * @param typeSet          客户信息类型
     * @param channel          渠道
     * @param uid              用户id
     * @param customerInfoDto  客户信息dto
     * @param customerMainInfo 客户主要信息
     */
    private void buildCustomerInfoDto(Set<CustomerInfoType> typeSet, String channel, String uid,
                                      CustomerInfoDto customerInfoDto, CustomerMainInfo customerMainInfo) {
        // 3. 查询渠道信息
        List<CustomerChannelInfo> channelList = null;
        if (typeSet.contains(CustomerInfoType.CHANNEL_INFO)) {
            if (StringUtils.isBlank(channel)) {
                if (customerSwitchConfigs.getQueryCustomerInfoSwitch() == 1) {
                    channelList = Collections.singletonList(customerChannelService.lastChannelInfo(customerMainInfo.getCustomerNo()));
                } else {
                    channelList = customerChannelService.channelInfoList(uid);
                }
            } else {
                CustomerChannelInfo channelInfo = customerChannelService.findChannelCustomer(uid, channel);
                if (channelInfo != null) {
                    channelList = Collections.singletonList(channelInfo);
                }
            }
            if (!CollectionUtils.isEmpty(channelList)) {
                customerInfoDto.setCustomerChannelDtoList(ResponseUtil.mapAll(channelList, CustomerChannelDto.class));
            }
        }
        // 4. 查询联系人信息
        if (typeSet.contains(CustomerInfoType.CONTACT_INFO)) {
            List<CustomerContactInfo> contactList = customerContactService.findContactList(uid, channel, false);
            customerInfoDto.setCustomerContactDtoList(ResponseUtil.mapAll(contactList, CustomerContactDto.class));
        }
        // 5. 查询客户工作信息
        if (typeSet.contains(CustomerInfoType.WORK_INFO)) {
            List<CustomerWorkInfo> workInfos = customerWorkService.findWorkInfo(uid, channel, false);
            if (!CollectionUtils.isEmpty(workInfos) && workInfos.get(0) != null) {
                customerInfoDto.setCustomerWorkDtoList(ResponseUtil.mapAll(workInfos, CustomerWorkDto.class));
            }
        }
        // 6. 查询客户学历信息
        if (typeSet.contains(CustomerInfoType.EDUCATION_INFO)) {
            List<CustomerEducationInfo> customerEducation = customerEducationService.findCustomerEducation(uid, channel);
            if (customerEducation != null) {
                customerInfoDto.setCustomerEducationDtoList(ResponseUtil.mapAll(customerEducation, CustomerEducationDto.class));
            }
        }
        // 7. 查询客户地址信息
        if (typeSet.contains(CustomerInfoType.ADDRESS_INFO)) {
            // 修复客户地址信息
            customerFixService.fixCustomerApplyAddress(customerMainInfo, channelList);
            List<CustomerAddressDto> addressInfos;
            if (customerSwitchConfigs.getQueryCustomerInfoSwitch() == 1) {
                addressInfos = customerContactService.findCustomerAddress(customerMainInfo);
            } else {
                addressInfos = customerContactService.findAddressList(uid, channel, null);
            }
            // 修复客户地址信息
            if (CollectionUtils.isNotEmpty(addressInfos)) {
                customerInfoDto.setCustomerAddressDtoList(addressInfos);
                CustomerMainDto mainDto = customerInfoDto.getCustomerMainDto();
                mainDto.setApplyAddress(addressInfos.stream().filter(x -> x.getId().equals(customerMainInfo.getApplyAddressId())).findFirst().orElse(null));
                mainDto.setResidenceAddress(addressInfos.stream().filter(x -> x.getId().equals(customerMainInfo.getResidenceAddressId())).findFirst().orElse(null));
            }
        }
        // 8. 查询客户号码信息
        if (typeSet.contains(CustomerInfoType.MOBILE_INFO)) {
            List<CustomerMobileInfo> mobileInfos;
            if (customerSwitchConfigs.getQueryCustomerInfoSwitch() == 1) {
                mobileInfos = customerContactService.lastMobileInfo(customerMainInfo.getCustomerNo(), MobileTypeEnum.AUDIT);
            } else {
                mobileInfos = customerContactService.findMoblieList(uid, null);
            }
            customerInfoDto.setCustomerMobileDtoList(ResponseUtil.mapAll(mobileInfos, CustomerMobileDto.class));
        }
        // 9. 查询影像信息
        if (typeSet.contains(CustomerInfoType.IMAGE_INFO) && !customerConfigs.getCustomerImageConfig().isQueryMainInfoSwitch()) {
            customerInfoDto.getCustomerMainDto().setCertificateBackImgId(customerInfoDto.getCustomerMainDto().getCertificateBackId());
            customerInfoDto.getCustomerMainDto().setCertificateFrontImgId(customerInfoDto.getCustomerMainDto().getCertificateFrontId());
            customerInfoDto.getCustomerMainDto().setCertificateFrontId(null);
            customerInfoDto.getCustomerMainDto().setCertificateBackId(null);
            imagedataService.handleIdCard(customerInfoDto.getCustomerMainDto());
        }
    }

    /**
     * 更新个人信息
     * 先写主表信息，再写渠道表信息
     *
     * @param req 新的个人信息
     * @return 是否成功
     */
    @Override
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public boolean updateInfo(CustomerUpdateReq req) {
        // 数据预处理
        // 1. 数据校验 & 预处理
        CustomerMainInfo srcMainInfo = customerMainService.findCustomerNotCache(req.getUid(), req.getCustomerNo());
        customerVerify.customerUpdateVerify(req, srcMainInfo);
        updateReqPreProcess(req);
        // 2. 主信息及渠道信息数据更新
        CustomerMainInfo mainInfo = customerMainService.updateCustomer(req);
        req.setCustomerNo(mainInfo.getCustomerNo());
        CustomerChannelInfo channelInfo = modelMapper.map(req, CustomerChannelInfo.class);
        // 3. 更新hash
        createCustomerHash(req.getUid(), srcMainInfo.getCustomerNo(), req.getChannel(), req.getMobile(), srcMainInfo.getCertificateNo(), srcMainInfo.getName());
        // 4. 追加联系地址信息
        AtomicReference<Long> applyAddressId = new AtomicReference<>();
        AtomicReference<Long> residenceAddressId = new AtomicReference<>();
        Optional.ofNullable(req.getAddressForms()).ifPresent(addressForms -> addressForms.forEach(addressForm -> {
            CustomerAddressCreateReq addressCreateReq = modelMapper.map(addressForm, CustomerAddressCreateReq.class);
            addressCreateReq.setUid(req.getUid());
            addressCreateReq.setChannel(req.getChannel());
            Long addressID = customerContactService.addAddress(addressCreateReq);
            if (addressForm.getAddressType() == CustomerAddressType.APPLY_LBS_ADDRESS
                    || addressForm.getAddressType() == CustomerAddressType.SUPPLEMENT_LBS_ADDRESS) {
                channelInfo.setLongitude(addressForm.getLongitude());
                channelInfo.setLatitude(addressForm.getLatitude());
                channelInfo.setCountryTown(addressForm.getCountryTown());
                channelInfo.setCity(addressForm.getCity());
                channelInfo.setProvince(addressForm.getProvince());
                channelInfo.setDetailAddress(addressForm.getAddress());
                applyAddressId.set(addressID);
            }
            if (addressForm.getAddressType() == CustomerAddressType.RESIDENCE_ADDRESS) {
                residenceAddressId.set(addressID);
            }
        }));
        customerChannelService.updateChannelCustomer(channelInfo);
        // 5. 追加联系手机号
        if (StringUtils.isNotBlank(req.getMobile()) && !StringUtils.equals(req.getMobile(), srcMainInfo.getLatestMobile())) {
            customerContactService.createCustomerMobileHandle(modelMapper.map(req, CustomerCreateReq.class));
        }
        if (StringUtils.isNotBlank(req.getMobile())) {
            CustomerMobileReq map = modelMapper.map(req, CustomerMobileReq.class);
            map.setMobile(req.getMobile());
            map.setMobileType(MobileTypeEnum.AUDIT);
            customerContactService.addCustomerMobile(map);
        }
        // 6. 学历信息处理
        if (req.getAcademic() != null) {
            customerEducationService.saveCustomerEducation(modelMapper.map(req, CustomerEducationReq.class));
        }
        if (applyAddressId.get() != null || residenceAddressId.get() != null) {
            customerMainService.updateAddressId(mainInfo.getCustomerNo(), mainInfo.getUid(), applyAddressId.get(), residenceAddressId.get());
        }
        return true;
    }

    /**
     * 发送客户变更消息
     *
     * @param req               客户变更信息
     * @param customerEventType 客户消息类型
     * @param customerMainInfo  客户信息，如果不需要，传null即可
     */
    public void sendCustomerMsg(BaseReq req, CustomerMainInfo customerMainInfo, CustomerEventType customerEventType) {
        // 除证件信息外其他个人信息变更
        if (customerEventType == CustomerEventType.CHANGE_INFO) {
            sendCustomerCommonInfoUpdateMsg((CustomerUpdateReq) req, customerMainInfo);
        }
        // 客户创建或者重新进件消息
        if (customerEventType == CustomerEventType.CREATE || customerEventType == CustomerEventType.REAPPLY) {
            customerProducer.customerEvent(CustomerEventBuilder.createCustomerEvent((CustomerCreateReq) req, customerMainInfo));
        }
        // 客户实名消息
        if (customerEventType == CustomerEventType.REALNAME || customerEventType == CustomerEventType.REALNAME_REJECTED) {
            customerProducer.customerEvent(CustomerEventBuilder.realNameEvent((CustomerRealNameReq) req));
        }
        // 客户注销
        if (customerEventType == CustomerEventType.CLOSE) {
            customerProducer.customerEvent(CustomerEventBuilder.statusUpdateEvent((CustomerStatusReq) req, CustomerStatusEnum.CLOSED));
        }
        // 客户管制
        if (customerEventType == CustomerEventType.BLOCKED) {
            customerProducer.customerEvent(CustomerEventBuilder.statusUpdateEvent((CustomerStatusReq) req, CustomerStatusEnum.BLOCKED));
        }
        // 客户管制
        if (customerEventType == CustomerEventType.ACTIVE) {
            customerProducer.customerEvent(CustomerEventBuilder.statusUpdateEvent((CustomerStatusReq) req, CustomerStatusEnum.ACTIVE));
        }
        // 手机号变更
        if (customerEventType == CustomerEventType.CHANGE_MOBILE) {
            customerProducer.customerEvent(CustomerEventBuilder.changeMobileEvent((CustomerUpdateReq) req));
        }
        // 证件影像变更
        if (customerEventType == CustomerEventType.CHANGE_CERTIFICATE) {
            customerProducer.customerEvent(CustomerEventBuilder.certificateUpdateEvent((CustomerCertificateUpdateReq) req));
        }
        // 联系人变更
        if (customerEventType == CustomerEventType.CHANGE_CONTACT) {
            customerProducer.customerEvent(CustomerEventBuilder.contactCreateEvent((CustomerContactCreateReq) req));
        }
    }

    /**
     * 发送客户个人信息更新消息
     *
     * @param req              客户变更信息
     * @param customerMainInfo 客户变更前信息
     */
    private void sendCustomerCommonInfoUpdateMsg(CustomerUpdateReq req, CustomerMainInfo customerMainInfo) {
        customerProducer.customerEvent(CustomerEventBuilder.updateCustomerEvent(req));
        boolean mobileModified = StringUtils.isNotBlank(req.getMobile()) &&
                !StringUtils.equals(customerMainInfo.getLatestMobile(), req.getMobile());
        if (mobileModified) {
            // 8. 发送手机号变更消息
            CustomerEventDto eventDto = CustomerEventDto.builder().uid(req.getUid()).mobile(req.getMobile()).eventTime(new Date())
                    .eventType(CustomerEventType.CHANGE_MOBILE).eventSerial(req.getBizSerial()).build();
            customerProducer.customerEvent(eventDto);
        }
    }

    @Override
    public boolean educationProcess(CustomerEducationReq req) {
        // 1. 数据校验
        CustomerMainInfo srcMainInfo = customerMainService.findCustomer(req.getUid(), req.getCustomerNo());
        customerVerify.customerEducationInfoVerify(req, srcMainInfo);
        // 2. 学历信息处理
        req.setCustomerNo(srcMainInfo.getCustomerNo());
        customerEducationService.saveCustomerEducation(req);
        // 3. 判断是否更新主表
        customerMainService.updateCustomerDegree(req.getDegree(), req.getAcademic(), srcMainInfo);
        return true;
    }

    /**
     * 更新客户证件信息
     * 更新内容包括：更新主表信息，更新渠道表
     *
     * @param req 客户证件信息
     * @return 是否成功
     * @throws CjjClientException 数据校验失败时异常
     */
    @Override
    public boolean updateCustomerCertificate(CustomerCertificateUpdateReq req) {
        certificateUpdateReqPreProcess(req);
        CustomerMainInfo customerMainInfo = customerMainService.findCustomerNotCache(req.getUid(), req.getCustomerNo());
        // 1. 数据校验
        customerVerify.customerCertificateUpdateVerify(req, customerMainInfo);
        req.setCustomerNo(customerMainInfo.getCustomerNo());
        customerSnapshotService.setRecognitionInfo(RecognitionInfoUtil.certificateRecognitionJson(req.getCertificateRecognitionType(),
                req.getCertificateRecognitionSerial()));
        // 2. 更新主表证件信息
        customerMainService.updateCustomerCertificate(req);
        // 3. 更新渠道信息
        CustomerChannelInfo channelInfo = modelMapper.map(req, CustomerChannelInfo.class);
        customerChannelService.updateChannelCustomer(channelInfo);
        // 4. 更新hash
        createCustomerHash(req.getUid(), customerMainInfo.getCustomerNo(), req.getChannel(), customerMainInfo.getLatestMobile(), req.getCertificateNo(), req.getName());
        // 5. 身份证地址保存
        if (StringUtils.isNotBlank(req.getIdentificationAddress())) {
            CustomerAddressCreateReq addressCreateReq = modelMapper.map(req, CustomerAddressCreateReq.class);
            addressCreateReq.setAddressType(CustomerAddressType.HOUSEHOLD_ADDRESS);
            addressCreateReq.setAddress(req.getIdentificationAddress());
            customerContactService.addAddress(addressCreateReq);
        }
        // 6. 删除缓存
        customerMainService.deleteCache(customerMainInfo.getCustomerNo(), customerMainInfo.getUid());
        return true;
    }

    /**
     * 注销客户
     *
     * @param req 注销请求
     * @return 是否成功
     */
    @Override
    public boolean close(CustomerStatusReq req) {
        CustomerMainInfo mainInfo = customerMainService.findCustomerNotCache(req.getUid(), req.getCustomerNo());
        // 如果客户数据为空，直接返回注销成功
        if (mainInfo == null) {
            return true;
        }
        Supplier<Boolean> supplier = () -> statusHandler(req, CustomerStatusEnum.CLOSED);
        customerSnapshotService.executeWithLockAndRecordLog(supplier, req, ActionEnum.CUSTOMER_CLOSE, req.getOperator());
        // 发送客户状态变更消息
        customerProducer.customerEvent(CustomerEventBuilder.statusUpdateEvent(req, CustomerStatusEnum.CLOSED));
        return true;
    }

    /**
     * 客户管制
     *
     * @param req 管制请求
     * @return 是否成功
     */
    @Override
    public boolean block(CustomerStatusReq req) {
        statusHandler(req, CustomerStatusEnum.BLOCKED);
        return true;
    }


    /**
     * 更换手机号
     *
     * @param bizSerial 流水号
     * @param newMobile 新手机号
     * @param uid       修改手机号的uid
     * @return 变更结果：true 变更成功，false 变更失败
     */
    @Override
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public boolean changeMobile(String bizSerial, String newMobile, String uid) {
        // 1. 注销原有手机号的uid
        closeOldCustomer(newMobile, bizSerial, uid);
        CustomerMainInfo customer = customerMainService.findCustomerNotCache(uid, null);
        if (customer == null) {
            LogUtil.info("手机号更新异常，客户不存在", "changeMobile", uid);
            return false;
        }
        if (StringUtils.equals(newMobile, customer.getLatestMobile())) {
            LogUtil.warn("手机号更新异常，手机号无变更", "changeMobile", uid);
            return false;
        }
        // 2. 手机号修改
        CustomerUpdateReq updateReq = CustomerUpdateReq.builder()
                .uid(uid).channel("HB")
                .mobile(newMobile)
                .bizSerial(bizSerial)
                .scene(SceneEnum.MY_PAGE_MODIFY)
                .reason("修改手机号")
                .build();
        Supplier<CustomerMainInfo> supplier = () -> customerMainService.updateCustomer(updateReq);
        customerSnapshotService.executeWithLockAndRecordLog(supplier, updateReq, ActionEnum.CUSTOMER_MOBILE_UPDATE, updateReq.getOperator());
        // 3. 添加手机号
        CustomerMobileReq mobileReq = CustomerMobileReq.builder()
                .uid(uid).channel("HB")
                .mobile(newMobile)
                .mobileType(MobileTypeEnum.REIGSTER)
                .bizSerial(bizSerial)
                .scene(SceneEnum.MY_PAGE_MODIFY)
                .reason("修改手机号")
                .isValid(true)
                .build();
        customerContactService.addCustomerMobile(mobileReq);
        return true;
    }

    @Override
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public String deleteAllInfoByUid(BaseReq req) {
        String uid = req.getUid();
        // 1. 查询客户信息
        CustomerMainInfo customer = customerMainService.findCustomerNotCache(uid, null);
        if (customer == null) {
            return null;
        }
        // 2. 删除校验
        customerVerify.customerDeleteVerify(customer, req);
        // 3. 删除主信息
        customerMainService.delete(customer);
        // 4. 删除渠道信息
        customerChannelService.deleteByUid(uid);
        // 5. 删除联系信息
        customerContactService.deleteByUid(uid);
        // 6. 删除教育信息
        customerEducationService.deleteByUid(uid);
        return customer.getCustomerNo();
    }

    /**
     * 查询客户影像信息
     *
     * @param uid             客户UID
     * @param customerNo      客户编号
     * @param certificateNo   证件号码
     * @param certificateType 证件类型
     * @param queryScore      是否查询评分信息
     * @param queryBase64     是否查询Base64编码数据
     * @return 客户影像信息列表
     */
    @Override
    public List<CustomerImageDto> queryCustomerImageInfo(String uid, String customerNo, String certificateNo, String certificateType, boolean queryScore, boolean queryBase64) {
        // 参数校验：UID、客户编号、证件号码不能同时为空
        if (StringUtils.isBlank(uid) && StringUtils.isBlank(customerNo) && StringUtils.isBlank(certificateNo)) {
            return Collections.emptyList();
        }
        // 根据条件查找客户主信息
        CustomerMainInfo customer = customerMainService.findCustomer(uid, customerNo, CertificateType.valueOf(certificateType), certificateNo);
        if (customer == null) {
            return Collections.emptyList();
        }
        // 获取影像相关信息
        return imagedataService.queryCustomerImageInfo(customer, queryScore, queryBase64);
    }


    /**
     * 客户解除管制
     *
     * @param req 管制请求
     * @return 是否成功
     */
    @Override
    public boolean unblock(CustomerStatusReq req) {
        statusHandler(req, CustomerStatusEnum.ACTIVE);
        return true;
    }

    /**
     * 更新客户状态
     *
     * @param req 客户信息请求
     */
    private boolean statusHandler(CustomerStatusReq req, CustomerStatusEnum targetStatus) {
        String uid = req.getUid();
        String customerNo = req.getCustomerNo();
        // 查询客户信息，进行校验
        CustomerMainInfo mainInfo = customerMainService.findCustomerNotCache(uid, customerNo);
        if (mainInfo != null && targetStatus.name().equals(mainInfo.getStatus())) {
            return true;
        }
        customerVerify.customerStatusUpdateVerify(req, mainInfo);
        customerSnapshotService.setBeforeMainInfo(mainInfo);
        CustomerMainInfo targetMainInfo = new CustomerMainInfo();
        BeanUtil.copyProperties(mainInfo, targetMainInfo);
        // 修改客户信息
        customerMainService.updateCustomerStatus(targetMainInfo, targetStatus);
        customerSnapshotService.setAfterMainInfo(targetMainInfo);
        return true;
    }

    /**
     * 创建客户hash
     *
     * @param uid           uid
     * @param customerNo    客户编号
     * @param channel       渠道
     * @param mobile        手机号
     * @param certificateNo 证件号
     * @param name          姓名
     */
    private void createCustomerHash(String uid, String customerNo, String channel, String mobile, String certificateNo, String name) {
        final CustomerInfoBaseBo customerHashBaseBo = new CustomerInfoBaseBo(uid, customerNo, mobile, name);
        customerHashBaseBo.setChannel(channel);
        customerHashBaseBo.setCertificateNo(certificateNo);
        // hash 入库异步保存
        customerHashService.saveOrUpdateCustomerHash(customerHashBaseBo);
    }

    /**
     * 客户创建前置处理
     * 日期格式转换(生日、身份证有效期)
     * 身份证有效期结束时间转换为长期
     * 进件地址填充
     *
     * @param req 客户创建请求
     */
    private void createReqPreProcess(CustomerCreateReq req) {
        if (StringUtils.isNotBlank(req.getCertificateValidFrom()) && !req.getCertificateValidFrom().contains("长期")) {
            String certificateValidFrom = req.getCertificateValidFrom();
            req.setCertificateValidFrom(dateStrConvert(certificateValidFrom, DateStyle.YYYY_MM_DD1));
        }
        if (StringUtils.isNotBlank(req.getCertificateValidTo()) && !req.getCertificateValidTo().contains("长期")) {
            String certificateValidTo = req.getCertificateValidTo();
            // 身份证有效期结束时间转换为长期
            certificateValidTo = dateStrConvert(certificateValidTo, DateStyle.YYYY_MM_DD1);
            if (customerConfigs.getCertificateValidToLongTermList().contains(certificateValidTo)) {
                certificateValidTo = "长期";
            }
            req.setCertificateValidTo(certificateValidTo);
        }
        // 生日处理：日期格式转换
        if (StringUtils.isNotBlank(req.getBirthday())) {
            req.setBirthday(dateStrConvertDefaultNull(req.getBirthday(), DateStyle.YYYY_MM_DD));
        }
        // 生日处理：如果生日为空，且证件号不为空，根据证件号获取生日
        if (StringUtils.isBlank(req.getBirthday()) && StringUtils.isNotBlank(req.getCertificateNo())) {
            req.setBirthday(dateStrConvert(IdCardUtil.getBirthByIdCardNo(req.getCertificateNo()), DateStyle.YYYY_MM_DD));
        }
        // 性别处理：根据身份证号码倒数第二位获取性别
        if (StringUtils.isNotBlank(req.getCertificateNo())) {
            req.setGender(IdCardUtil.getGenderByIdCardNo(req.getCertificateNo()));
        }
        // 婚姻状态处理：获取标准的名字code，进行赋值
        if (StringUtils.isNotBlank(req.getMarriage())) {
            MarriageEnum marriageEnum = MarriageEnum.getByCode(req.getMarriage());
            req.setMarriage(marriageEnum == null ? null : marriageEnum.getCode());
        }
        // 民族处理：获取标准的名字code，进行赋值
        if (StringUtils.isNotBlank(req.getNation())) {
            NationEnum nationEnum = NationEnum.getByName(req.getNation());
            req.setNation(nationEnum == null ? req.getNation() : nationEnum.getCode());
        }
        // 地址处理(非数禾不进行处理)
        if (StringUtils.isBlank(req.getAddress()) && commonConfigs.getIsCqxdOrZhx() == 0) {
            LbsInfoBO lbsInfoBO = lbsdataFeignClient.getLbsByUid(req.getUid());
            if (lbsInfoBO != null && lbsInfoBO.getAddress() != null && !"null".equals(lbsInfoBO.getAddress())) {
                String province = lbsInfoBO.getProvince() == null ? "" : lbsInfoBO.getProvince();
                String city = lbsInfoBO.getCity() == null ? "" : lbsInfoBO.getCity();
                String district = lbsInfoBO.getDistrict() == null ? "" : lbsInfoBO.getDistrict();
                String address = province + city + district + lbsInfoBO.getAddress();
                req.setAddress(address);
                req.setCity(city);
                req.setProvince(province);
                req.setCountryTown(district);
                if (StringUtils.isBlank(req.getLongitude()) || StringUtils.isBlank(req.getLatitude())) {
                    req.setLatitude(lbsInfoBO.getParallel());
                    req.setLongitude(lbsInfoBO.getMeridian());
                }
            }
        }
    }

    /**
     * 客户修改前置处理
     * 进件地址填充
     *
     * @param req 客户创建请求
     */
    private void updateReqPreProcess(CustomerUpdateReq req) {
        // 婚姻状态处理：获取标准的名字code，进行赋值
        if (StringUtils.isNotBlank(req.getMarriage())) {
            MarriageEnum marriageEnum = MarriageEnum.getByCode(req.getMarriage());
            req.setMarriage(marriageEnum == null ? null : marriageEnum.getCode());
        }
        List<CustomerAddressForm> addressForms = req.getAddressForms();
        // 地址处理
        if (CollectionUtils.isNotEmpty(addressForms) && commonConfigs.getIsCqxdOrZhx() == 0) {
            for (CustomerAddressForm addressForm : addressForms) {
                if (addressForm.getAddressType() == CustomerAddressType.APPLY_LBS_ADDRESS
                        && StringUtils.isBlank(addressForm.getAddress())) {
                    LbsInfoBO lbsInfoBO = lbsdataFeignClient.getLbsByUid(req.getUid());
                    if (lbsInfoBO != null && lbsInfoBO.getAddress() != null && !"null".equals(lbsInfoBO.getAddress())) {
                        String province = lbsInfoBO.getProvince() == null ? "" : lbsInfoBO.getProvince();
                        String city = lbsInfoBO.getCity() == null ? "" : lbsInfoBO.getCity();
                        String district = lbsInfoBO.getDistrict() == null ? "" : lbsInfoBO.getDistrict();
                        String address = province + city + district + lbsInfoBO.getAddress();
                        addressForm.setAddress(address);
                        addressForm.setCity(city);
                        addressForm.setProvince(province);
                        addressForm.setCountryTown(district);
                        if (StringUtils.isBlank(addressForm.getLongitude()) || StringUtils.isBlank(addressForm.getLatitude())) {
                            addressForm.setLatitude(lbsInfoBO.getParallel());
                            addressForm.setLongitude(lbsInfoBO.getMeridian());
                        }
                    }
                }
            }

        }
    }

    /**
     * 客户证件信息更新前置处理
     * 日期格式转换
     *
     * @param req 客户证件信息更新请求
     */
    private void certificateUpdateReqPreProcess(CustomerCertificateUpdateReq req) {
        String certificateValidFrom = req.getCertificateValidFrom();
        if (StringUtils.isNotBlank(certificateValidFrom) && !certificateValidFrom.contains("长期")) {
            req.setCertificateValidFrom(dateStrConvert(certificateValidFrom, DateStyle.YYYY_MM_DD1));
        }
        String certificateValidTo = req.getCertificateValidTo();
        if (StringUtils.isNotBlank(certificateValidTo) && !certificateValidTo.contains("长期")) {
            // 身份证有效期结束时间转换为长期
            certificateValidTo = dateStrConvert(certificateValidTo, DateStyle.YYYY_MM_DD1);
            if (customerConfigs.getCertificateValidToLongTermList().contains(certificateValidTo)) {
                certificateValidTo = "长期";
            }
            req.setCertificateValidTo(certificateValidTo);
        }
        // 生日处理：日期格式转换
        if (StringUtils.isNotBlank(req.getBirthday())) {
            req.setBirthday(dateStrConvertDefaultNull(req.getBirthday(), DateStyle.YYYY_MM_DD));
        }
        // 生日处理：如果生日为空，且证件号不为空，根据证件号获取生日
        if (StringUtils.isBlank(req.getBirthday()) && StringUtils.isNotBlank(req.getCertificateNo())) {
            req.setBirthday(dateStrConvert(IdCardUtil.getBirthByIdCardNo(req.getCertificateNo()), DateStyle.YYYY_MM_DD));
        }
        // 性别处理：根据身份证号码倒数第二位获取性别
        if (StringUtils.isNotBlank(req.getCertificateNo())) {
            req.setGender(IdCardUtil.getGenderByIdCardNo(req.getCertificateNo()));
        }
        // 民族处理：获取标准的名字code，进行赋值
        if (StringUtils.isNotBlank(req.getNation())) {
            NationEnum nationEnum = NationEnum.getByName(req.getNation());
            req.setNation(nationEnum == null ? req.getNation() : nationEnum.getCode());
        }
    }

    /**
     * 日期字符串转换
     *
     * @param dateStr 日期字符串
     * @param toStyle 目标格式
     * @return 转换后的日期字符串
     */
    private static String dateStrConvert(String dateStr, DateStyle toStyle) {
        String s = dateStrConvertDefaultNull(dateStr, toStyle);
        if (StringUtils.isNotBlank(s)) {
            return s;
        }
        return dateStr;
    }

    /**
     * 日期字符串转换
     *
     * @param dateStr 日期字符串
     * @param toStyle 目标格式
     * @return 转换后的日期字符串
     */
    private static String dateStrConvertDefaultNull(String dateStr, DateStyle toStyle) {
        try {
            Date date = DateUtil.parseDate(dateStr.trim(), DateStyle.YYYY_MM_DD1, DateStyle.YYYY_MM_DD, DateStyle.YYYYMMDD);
            return DateUtil.dateFormat(date, toStyle);
        } catch (UnsupportedOperationException | IllegalArgumentException ex) {
            log.info("日期字符串格式转换异常,日期字符串:{}，转换格式:{}", dateStr, toStyle.getValue());
        }
        return null;
    }

    /**
     * 审核手机号处理
     *
     * @param req 客户创建请求
     */
    private void processAuditMobile(CustomerCreateReq req) {
        CustomerMobileReq map = modelMapper.map(req, CustomerMobileReq.class);
        map.setMobile(req.getMobile());
        map.setMobileType(MobileTypeEnum.AUDIT);
        customerContactService.addCustomerMobile(map);
    }

    /**
     * 注销新手机号用户
     *
     * @param oldMobile 原手机号
     * @param bizSerial 业务流水号
     */
    private void closeOldCustomer(Object oldMobile, String bizSerial, String newUid) {
        List<CustomerMainInfo> customers = customerMainService.findCustomerByMobile(String.valueOf(oldMobile));
        if (CollectionUtils.isNotEmpty(customers)) {
            for (CustomerMainInfo customer : customers) {
                // 数据为空，新uid和老uid一致，状态为注销的，不进行操作
                if (customer == null || StringUtils.equals(newUid, customer.getUid())
                        || StringUtils.equals(customer.getStatus(), CustomerStatusEnum.CLOSED.name())) {
                    continue;
                }
                CustomerStatusReq req = CustomerStatusReq.builder()
                        .uid(customer.getUid())
                        .scene(SceneEnum.CHANGE_MOBILE_CLOSE)
                        .bizSerial(bizSerial)
                        .reason("修改手机号")
                        .channel("HB")
                        .build();

                Supplier<Boolean> supplier = () -> this.close(req);
                customerSnapshotService.executeWithLockAndRecordLog(supplier, req, ActionEnum.CUSTOMER_CLOSE, req.getOperator());
            }
        }
    }

}
