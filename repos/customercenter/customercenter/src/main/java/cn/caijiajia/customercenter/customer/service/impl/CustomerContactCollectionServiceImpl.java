package cn.caijiajia.customercenter.customer.service.impl;

import cn.caijiajia.customercenter.base.bo.ContactInfoMsg;
import cn.caijiajia.customercenter.base.enums.PhoneTypeEnum;
import cn.caijiajia.customercenter.base.req.customer.contact.ContactCollectionSaveReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerCollectionLatestReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerCollectionQueryForm;
import cn.caijiajia.customercenter.base.resp.CustomerCollectionDto;
import cn.caijiajia.customercenter.base.util.*;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.enums.PhoneCategoryEnum;
import cn.caijiajia.customercenter.customer.enums.PhoneTypeLatestEnum;
import cn.caijiajia.customercenter.customer.enums.UseSceneEnum;
import cn.caijiajia.customercenter.customer.po.ContactPermission;
import cn.caijiajia.customercenter.customer.po.CustomerContactCollection;
import cn.caijiajia.customercenter.customer.producer.CustomerProducer;
import cn.caijiajia.customercenter.customer.repository.ContactPermissionRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerContactCollectionRepo;
import cn.caijiajia.customercenter.customer.service.ICustomerContactCollectionService;
import cn.caijiajia.customercenter.customer.service.datafix.ContactCollectionFixService;
import cn.caijiajia.framework.global.GlobalConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.utils.crypto.Base64Utils;
import cn.caijiajia.utils.crypto.TripleDesUtils;
import cn.hutool.crypto.SecureUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * @author 黄士民
 * @date 2024/5/8 16:51
 */
@Slf4j
@Service
public class CustomerContactCollectionServiceImpl implements ICustomerContactCollectionService {


    @Value("${spring.application.name}")
    private String systemName;

    @Resource
    private CustomerContactCollectionRepo customerContactCollectionRepo;

    @Resource
    private ContactPermissionRepo contactPermissionRepo;

    @Resource
    private CustomerConfigs configs;

    @Resource
    private CustomerProducer customerProducer;

    @Resource
    private ContactCollectionFixService contactCollectionFixService;

    /**
     * 保存上游传的号码信息
     *
     * @param contactCollectionBo 号码服务数据传输bo
     */
    @Transactional(transactionManager = "shardingTransaction-shardingDataSource1", rollbackFor = Exception.class)
    @Override
    public void addContactCollection(ContactCollectionSaveReq contactCollectionBo) {
        // 保存号码服务信息
        saveContactCollection(contactCollectionBo);
    }

    /**
     * 保存联系方式，后续可能会有其他地方会出现调用
     *
     * @param contactCollectionBo 号码服务数据传输bo
     */
    private void saveContactCollection(ContactCollectionSaveReq contactCollectionBo) {
        // 优先进行参数的非空校验
        AnnotationValidateUtils.validate(contactCollectionBo);

        // 需要保存的联系方式
        List<CustomerContactCollection> needSaveContactCollectionList = new ArrayList<>();

        // 进行联系方式的处理
        contactCollectionBo.getPhoneInfoList().forEach(phoneInfo ->
                processContact(contactCollectionBo, phoneInfo, needSaveContactCollectionList));

        // 新增的数据不为空，则添加进数据库
        if (!needSaveContactCollectionList.isEmpty()) {
            // 保存数据
            customerContactCollectionRepo.saveAllByHints(needSaveContactCollectionList, null);

            // 发送号码变更信息
            sendContactChangeMsg(needSaveContactCollectionList);
        }

    }

    /**
     * 开始处理号码服务
     *
     * @param contactCollectionBo
     * @param phoneInfo
     * @param needSaveContactCollectionList
     */
    private void processContact(ContactCollectionSaveReq contactCollectionBo,
                                ContactCollectionSaveReq.PhoneInfo phoneInfo, List<CustomerContactCollection> needSaveContactCollectionList) {
        // 根据uid、号码类型、渠道、查询最新有效的号码数据
        CustomerContactCollection contactCollection = customerContactCollectionRepo.findContactByUidAndPhoneTypeAndPhoneTypeLatestAndChannel(contactCollectionBo.getUid(), phoneInfo.getPhoneType().name(), PhoneTypeLatestEnum.EFFECTIVE.getNum(), contactCollectionBo.getChannel());
        // 如果为空，保存一份最新的记录
        if (contactCollection == null) {
            needSaveContactCollectionList.add(buildNewContactCollection(contactCollectionBo, phoneInfo));
        } else {
            if (checkDataHasChange(contactCollectionBo, phoneInfo, contactCollection)) {
                log.info("客户号码服务发生变更 = {}#{},", contactCollection.getId(), contactCollection.getUid());
                // 发生变更，将原先的记录变为失效
                customerContactCollectionRepo.updatePhoneTypeLatestByIdAndUid(contactCollection.getId(), contactCollection.getUid(), PhoneTypeLatestEnum.EXPIRE.getNum());
                // 需要新建一条有效记录
                needSaveContactCollectionList.add(buildNewContactCollection(contactCollectionBo, phoneInfo));
            }
        }
    }

    /**
     * 号码已经存在，判断是否有数据变动，
     * 有变动则需要新插入一条数据，历史数据变更为无效状态
     * 无变更则不处理逻辑
     *
     * @param contactCollectionBo 号码服务传输bo
     * @param phoneInfo           此次需要校验的号码info
     * @param contactCollection   数据库中的信息
     * @return 返回是否发生变更
     */
    private boolean checkDataHasChange(ContactCollectionSaveReq contactCollectionBo,
                                       ContactCollectionSaveReq.PhoneInfo phoneInfo, CustomerContactCollection contactCollection) {
        String phone = phoneInfo.getPhone();
        String originPhoneMd5 = SecureUtil.md5(phone);
        AtomicBoolean hasChange = new AtomicBoolean(false);
        // personas目前只有手机后md5、来源场景变更才发生变更，这边可增加一些场景
        checkData(originPhoneMd5, contactCollection.getMobileMd5(), hasChange);

        // 来源场景校验
        checkData(contactCollectionBo.getSourceScene() != null ? contactCollectionBo.getSourceScene().name() : null, contactCollection.getSourceScene(), hasChange);

        // 使用者姓名校验
        checkData(phoneInfo.getUseName(), contactCollection.getUseName(), hasChange);

        // 号码关系校验
        checkData(phoneInfo.getUseRelation() != null ? phoneInfo.getUseRelation().name() : null, contactCollection.getUseRelation(), hasChange);

        return hasChange.get();
    }

    /**
     * 检查原始值 和 期望值 是否相等
     *
     * @param originValue   原始值（本次传的数据）
     * @param expectedValue 期望值（数据库数据）
     * @param hasChange     布尔类型返回
     */
    private void checkData(String originValue, String expectedValue, AtomicBoolean hasChange) {
        ValidatorUtil.checkMatchOrUpdate(originValue, expectedValue, p -> hasChange.set(true));
    }


    /**
     * 保存新的号码数据
     *
     * @param phoneInfo 手机信息
     */
    private CustomerContactCollection buildNewContactCollection(ContactCollectionSaveReq contactCollectionBo, ContactCollectionSaveReq.PhoneInfo phoneInfo) {

        AnnotationValidateUtils.validate(phoneInfo);

        CustomerContactCollection targetCollection = new CustomerContactCollection();
        // 对手机号码进行校验，并去掉区号（086）
        String phone = ValidatorUtil.checkPhone(phoneInfo.getPhone());
        targetCollection.setMobile(phone);
        targetCollection.setUid(contactCollectionBo.getUid());
        targetCollection.setCustomerNo(contactCollectionBo.getCustomerNo());
        targetCollection.setChannel(contactCollectionBo.getChannel());

        targetCollection.setMobileMd5(MD5Util.md5Encode(phone, null));
        targetCollection.setMobileSha256(MD5Util.sha256(phone));
        targetCollection.setUseName(phoneInfo.getUseName());

        // 判断号码类别是手机号还是座机
        String phoneCategory = PhoneCategoryEnum.covertPhoneCategory(phoneInfo.getPhone());
        targetCollection.setPhoneCategory(phoneCategory);
        // 状态为有效
        targetCollection.setPhoneTypeLatest(PhoneTypeLatestEnum.EFFECTIVE.getNum());
        // 上游传的扩展信息
        targetCollection.setExtendInfo(phoneInfo.getExtendInfo());
        // 来源应用
        targetCollection.setSourceSystem(contactCollectionBo.getSourceSystem());
        // 来源场景
        targetCollection.setSourceScene(contactCollectionBo.getSourceScene() != null ? contactCollectionBo.getSourceScene().name() : null);

        // 设置其他需要判断的参数
        setOtherParam(phoneInfo, targetCollection);

        return targetCollection;
    }

    /**
     * 有些参数需要校验下是否存在，是否有匹配的枚举才可以设置
     * 创建时间、号码类型、号码关系、来源场景等
     *
     * @param phoneInfo        手机号信息
     * @param targetCollection 存储数据库对象
     */
    private void setOtherParam(ContactCollectionSaveReq.PhoneInfo phoneInfo, CustomerContactCollection targetCollection) {
        // 如果有传创建时间，就使用上游传的时间
        Optional.ofNullable(phoneInfo.getCreatedAt()).ifPresent(targetCollection::setCreatedAt);
        // 号码类型
        targetCollection.setPhoneType(phoneInfo.getPhoneType().name());

        // 号码关系
        targetCollection.setUseRelation(phoneInfo.getUseRelation() != null ? phoneInfo.getUseRelation().name() : null);

    }

    /**
     * 批量发送号码变更消息
     *
     * @param contactCollection 本次需要发送的号码信息集合
     */
    private void sendContactChangeMsg(List<CustomerContactCollection> contactCollection) {
        List<ContactInfoMsg> contactInfoMsgs = new ArrayList<>();
        for (CustomerContactCollection customerContactCollection : contactCollection) {
            ContactInfoMsg contactInfoMsg = new ContactInfoMsg();
            contactInfoMsg.setMsgType("SAVE");
            contactInfoMsg.setUploadTime(new Date());
            contactInfoMsg.setUid(customerContactCollection.getUid());
            contactInfoMsg.setMobileMd5(customerContactCollection.getMobileMd5());
            contactInfoMsg.setMobileSha256(customerContactCollection.getMobileSha256());
            contactInfoMsg.setSourceScene(customerContactCollection.getSourceScene());
            contactInfoMsg.setPhoneType(customerContactCollection.getPhoneType());
            contactInfoMsgs.add(contactInfoMsg);
        }
        // 发消息通知手机号变更
        customerProducer.sendContactInfo(contactInfoMsgs);
    }

    /**
     * 对手机号进行解密
     *
     * @param phone 明文手机号
     * @return 加密后手机号
     */
    private String decodePhone(String phone) {
        String phoneDecrypt = phone;
        try {
            // 号码已经是明文就不用解密
            if (!phoneDecrypt.matches(configs.getPhoneRegex()) && StringUtils.isNotBlank(configs.getContactDesKey())) {
                byte[] contactDesKey = Base64Utils.decodeBase64(configs.getContactDesKey());
                byte[] encryptByte = TripleDesUtils.decrypt(Base64Utils.decodeBase64(phone), contactDesKey);
                phoneDecrypt = new String(encryptByte, GlobalConstants.DEFAULT_CHARSET);

                //历史同步过来的数据全是加密后的，新的客户中心不加密，这边坐下兼容处理

                phoneDecrypt = judgePhone(phone, phoneDecrypt);
            }
        } catch (Exception e) {
            log.warn("手机号解密异常", e);
        }

        return phoneDecrypt;
    }

    /**
     * 判断哪个号码才是正确的手机号码。
     *
     * @param phone1
     * @param phone2
     * @return
     */
    private String judgePhone(String phone1, String phone2) {
        String phoneRegex = configs.getPhoneRegex();
        return !phone2.matches(phoneRegex) ? phone1.matches(phoneRegex) ? phone1 : phone2 : phone2;
    }

    @Override
    public void deleteContactCollection(String uid) {
        customerContactCollectionRepo.deleteByUid(uid);
        ContactInfoMsg contactInfoMsg = new ContactInfoMsg();
        contactInfoMsg.setMsgType("DELETE");
        contactInfoMsg.setUploadTime(new Date());
        contactInfoMsg.setUid(uid);
        customerProducer.sendContactInfo(Collections.singletonList(contactInfoMsg));
    }

    @Override
    public Map<String, List<CustomerCollectionDto>> queryCustomerCollectionLatest(CustomerCollectionLatestReq req) {
        if (!UseSceneEnum.checkIsExist(req.getUseScene())) {
            throw new CjjClientException(400, "使用场景不存在");
        }

        List<String> phoneTypes = getSystemPhoneTypes(req.getQuerySystem());

        if (phoneTypes.isEmpty()) {
            throw new CjjClientException(400, "权限不足！请去流程中心申请 ‘用户手机号查询授权’ 流程！");
        }
        // 修复号码服务开关判断
        if (1 == configs.getFixContactCollectionSwitch()) {
            // 号码服务修复
            contactCollectionFixService.fixContactCollection(req.getUidList(), phoneTypes);
        }
        List<CustomerContactCollection> customerContactCollections = customerContactCollectionRepo.selectByPhoneTypeLatestAndUidInAndPhoneTypeIn("1", req.getUidList(), phoneTypes);
        // 根据uid + phoneType + latest 分组
        Map<String, List<CustomerContactCollection>> uidPhoneTypeMap = customerContactCollections.stream().collect(Collectors.groupingBy(ci -> ci.getUid() + ci.getPhoneType() + ci.getPhoneTypeLatest()));

        List<CustomerContactCollection> inValidList = new ArrayList<>();
        List<CustomerContactCollection> collectionResult = new ArrayList<>();
        uidPhoneTypeMap.forEach((k, contactCollection) -> {
            // 如果号码存在多个，只保留最后一条，其他置为失效
            if (contactCollection.size() > 1) {
                contactCollection.sort(Comparator.comparing(CustomerContactCollection::getCreatedAt));
                collectionResult.add(contactCollection.remove(contactCollection.size() - 1));
                inValidList.addAll(contactCollection);
            } else {
                collectionResult.addAll(contactCollection);
            }
        });

        // 将多余记录至为失效
        inValidList.forEach(i -> customerContactCollectionRepo.updatePhoneTypeLatestByIdAndUid(i.getId(), i.getUid(), PhoneTypeLatestEnum.EXPIRE.getNum()));

        return buildCollectionResult(collectionResult);
    }

    @Override
    public Map<String, List<CustomerCollectionDto>> queryCustomerCollectionList(CustomerCollectionQueryForm queryForm) {
        List<String> phoneTypes = getSystemPhoneTypes(queryForm.getQuerySystem());

        if (phoneTypes.isEmpty() || !phoneTypes.contains(queryForm.getPhoneType())) {
            throw new CjjClientException(400, "权限不足！请去流程中心申请 ‘用户手机号查询授权’ 流程！");
        }

        customerCollectionQueryFormParamCheck(queryForm);

        Date startDate = DateUtil.parseDate(queryForm.getCreatedStart(), DateStyle.YYYY_MM_DD_HH_MM_SS);
        Date endDate = DateUtil.parseDate(queryForm.getCreatedEnd(), DateStyle.YYYY_MM_DD_HH_MM_SS);

        List<CustomerContactCollection> customerContactCollections = customerContactCollectionRepo.selectByUidInAndPhoneTypeAndCreatedAt(queryForm.getUids(),
                queryForm.getPhoneType(),
                startDate,
                endDate);
        return buildCollectionResult(customerContactCollections);
    }

    @Override
    public void batchSaveContactCollection(List<ContactCollectionSaveReq> contactCollectionForms) {
        contactCollectionForms.forEach(this::addContactCollection);
    }

    /**
     * 号码服务查询参数校验
     *
     * @param queryForm
     */
    private void customerCollectionQueryFormParamCheck(CustomerCollectionQueryForm queryForm) {
        if (!UseSceneEnum.checkIsExist(queryForm.getUseScene())) {
            throw new CjjClientException(400, "使用场景不存在");
        }

        if (!PhoneTypeEnum.checkIsExist(queryForm.getPhoneType())) {
            throw new CjjClientException(400, "号码类型不存在");
        }

        if (!Objects.equals(queryForm.getTimeType(), "ONE_YEAR")
                && !Objects.equals(queryForm.getTimeType(), "USER_DEFINED")) {
            throw new CjjClientException(400, "时间类型参数错误");
        }
        if ("ONE_YEAR".equals(queryForm.getTimeType())) {
            Date date = new Date();
            queryForm.setCreatedEnd(cn.hutool.core.date.DateUtil.formatDateTime(date));
            queryForm.setCreatedStart(cn.hutool.core.date.DateUtil.formatDateTime(DateUtils.addYears(date, -1)));
        } else {
            if (StringUtils.isBlank(queryForm.getCreatedStart())
                    || StringUtils.isBlank(queryForm.getCreatedEnd())) {
                throw new CjjClientException(400, "开始时间和结束时间不能为空");
            }
            try {
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Date start = simpleDateFormat.parse(queryForm.getCreatedStart());
                Date end = simpleDateFormat.parse(queryForm.getCreatedEnd());
                if (start.after(end)) {
                    throw new CjjClientException(400, "开始时间不能比结束时间大");
                }
            } catch (CjjClientException e1) {
                throw e1;
            } catch (Exception e) {
                throw new CjjClientException(400, "开始时间或结束时间格式不正确");
            }

        }
    }

    /**
     * 转换成具体的dto返回
     *
     * @param collectionResult
     * @return
     */
    private Map<String, List<CustomerCollectionDto>> buildCollectionResult(List<CustomerContactCollection> collectionResult) {
        List<CustomerCollectionDto> collectionDtos = collectionResult.stream().map(contact -> {
            CustomerCollectionDto customerCollectionDto = new CustomerCollectionDto();
            BeanUtils.copyProperties(contact, customerCollectionDto);

            customerCollectionDto.setPhone(decodePhone(contact.getMobile()));
            customerCollectionDto.setCreatedAt(DateUtil.dateFormat(contact.getCreatedAt(), DateStyle.YYYY_MM_DD_HH_MM_SS));
            return customerCollectionDto;

        }).collect(Collectors.toList());

        return collectionDtos.stream().collect(Collectors.groupingBy(CustomerCollectionDto::getUid));
    }

    private List<String> getSystemPhoneTypes(String querySystem) {
        return contactPermissionRepo.selectByAuthorizedSystemAndValid(querySystem, true)
                .stream()
                .map(ContactPermission::getPhoneType).collect(Collectors.toList());
    }
}
