package cn.caijiajia.customercenter.migration.synhandle.customer;

import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.customercenter.customer.po.CustomerContactInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerContactInfoRepo;
import cn.caijiajia.customercenter.customer.service.ICustomerContactService;
import cn.caijiajia.customercenter.migration.configuration.MigrationConfigs;
import cn.caijiajia.customercenter.migration.enums.DataType;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.mapper.UserContactChannelInfoMapper;
import cn.caijiajia.customercenter.migration.personas.mapper.UserContactInfoMapper;
import cn.caijiajia.customercenter.migration.personas.mapper.UserMapper;
import cn.caijiajia.customercenter.migration.personas.po.UserContactChannelInfo;
import cn.caijiajia.customercenter.migration.personas.po.UserContactInfo;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import cn.caijiajia.customercenter.migration.synservice.CustomerContactCompareService;
import cn.caijiajia.customercenter.migration.synservice.UserContactService;
import cn.caijiajia.customercenter.migration.util.CustomerConvertUtil;
import cn.caijiajia.customercenter.migration.util.ObjectCompareUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.personas.common.resp.UserContactInfoResp;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 客户联系人数据迁移
 *
 * @author 付晓飞
 * @date 2024/7/6 下午3:14
 */
@Slf4j
@Component
public class UserContactSynHandle implements IDataSynHandle<UserContactInfo> {

    @Resource
    private UserContactInfoMapper userContactInfoMapper;

    @Resource
    private UserContactChannelInfoMapper userContactChannelInfoMapper;

    @Resource
    private CustomerContactInfoRepo customerContactInfoRepo;

    @Resource
    private UserMapper userMapper;

    @Resource
    private UserContactService userContactService;

    @Resource
    private ICustomerContactService customerContactService;

    @Resource
    private CustomerContactCompareService customerContactCompareService;

    @Resource
    private MigrationConfigs migrationConfigs;

    /**
     * 数据迁移默认渠道
     */
    private final static String defaultChannel = "HB";

    @Override
    public List<UserContactInfo> fetchData(Long minId, Long maxId) {
        Condition<UserContactInfo> condition = new Condition<>(UserContactInfo.class);
        condition.and().andLessThanEqual(UserContactInfo::getId, maxId);
        condition.and().andGreaterThanEqual(UserContactInfo::getId, minId);
        return userContactInfoMapper.findAllByCondition(condition);
    }

    @Override
    public List<UserContactInfo> fetchDataByPk(IncrementDataSynTask task) {
        // 不同步增量，增量只同步 user_contact_channel_info 表
        if (StringUtils.equalsIgnoreCase("id", task.getDataPkType())) {
            return Collections.singletonList(userContactInfoMapper.findByPrimaryKey(Long.valueOf(task.getDataPk())));
        }
        return null;
    }

    @Override
    public boolean synData(UserContactInfo data) throws SkipSynException {
        // 判断是否存在渠道联系人，存在时不进行同步
        Condition<Object> condition = new Condition<>(UserContactChannelInfo.class);
        String uid = data.getUid();
        condition.and().andEqual("uid", uid);
        List<UserContactChannelInfo> channelContacts = userContactChannelInfoMapper.findAllByCondition(condition);
        if (CollectionUtil.isNotEmpty(channelContacts)) {
            // 若渠道联系人所有数据都和主表数据一致，则以渠道联系人为主数据
            boolean b = channelContacts.stream().anyMatch(contactChannelInfo ->
                    StringUtils.isNotBlank(data.getContactNbrFst()) == StringUtils.isNotBlank(contactChannelInfo.getContactNbrFst())
                            && StringUtils.isNotBlank(data.getContactNbrSec()) == StringUtils.isNotBlank(contactChannelInfo.getContactNbrSec())
                            && StringUtils.isNotBlank(data.getContactNbrThd()) == StringUtils.isNotBlank(contactChannelInfo.getContactNbrThd())
                            && StringUtils.isNotBlank(data.getContactNbrFor()) == StringUtils.isNotBlank(contactChannelInfo.getContactNbrFor()));
            if (b) {
                throw SkipSynException.of("uid在渠道联系人表中已存在");
            }
        }
        String customerNo = userMapper.selectCustomerNoByUid(uid);
        if (StringUtils.isBlank(customerNo)) {
            throw new RuntimeException("客户或客户号不存在");
        }
        // 1. 构建客户联系人信息
        List<CustomerContactInfo> infos = buildCustomerContactInfo(data, channelContacts);
        if (infos.isEmpty()) {
            throw SkipSynException.of("渠道联系人表中已存在所有顺位数据");
        }
        // 2. 已经存在的数据置为失效
        List<CustomerContactInfo> toSave = infos.stream()
                .peek(x -> x.setCustomerNo(customerNo))
                .collect(Collectors.toList());
        // 3. 保存数据
        if (toSave.isEmpty()) {
            return true;
        }
        customerContactInfoRepo.saveAllByHints(toSave, new Hints<CustomerContactInfo>().ignoreNullValue(true));
        return true;
    }

    @Override
    public boolean synIncrementData(UserContactInfo data, String operationType) {
        if (StringUtils.equalsIgnoreCase("INSERT", operationType)) {
            return synData(data);
        }
        return true;
    }

    /**
     * 构建客户联系人信息
     *
     * @param data            历史的联系人数据
     * @param channelContacts 渠道联系人数据
     * @return 迁移后的联系人数据
     */
    private List<CustomerContactInfo> buildCustomerContactInfo(UserContactInfo data, List<UserContactChannelInfo> channelContacts) {
        Map<Integer, CustomerContactInfo> result = new HashMap<>(4);
        CustomerContactInfo info;
        Date updatedAt = data.getUpdatedAt();
        Date createdAt = data.getCreatedAt();
        if (StringUtils.isNotBlank(data.getContactNbrFst())) {
            info = UserContactChannelSynHandle.buildCustomerContactInfo(data.getUid(), defaultChannel, data.getContactNbrFst(), data.getContactNameFst(),
                    data.getContactRelFst(), data.getInfoTypeFst(), createdAt, updatedAt);
            info.setContactOrder((byte) 1);
            info.setContactType("亲密联系人");
            info.setContactInfoRemark("{\"source\":\"联系人信息表迁移\"}");
            result.put(1, info);
        }
        if (StringUtils.isNotBlank(data.getContactNbrSec())) {
            info = UserContactChannelSynHandle.buildCustomerContactInfo(data.getUid(), defaultChannel, data.getContactNbrSec(), data.getContactNameSec(),
                    data.getContactRelSec(), data.getInfoTypeSec(), createdAt, updatedAt);
            info.setContactOrder((byte) 2);
            info.setContactType("一般联系人");
            info.setContactInfoRemark("{\"source\":\"联系人信息表迁移\"}");
            result.put(2, info);
        }
        if (StringUtils.isNotBlank(data.getContactNbrThd())) {
            info = UserContactChannelSynHandle.buildCustomerContactInfo(data.getUid(), defaultChannel, data.getContactNbrThd(), data.getContactNameThd(),
                    data.getContactRelThd(), data.getInfoTypeThd(), createdAt, updatedAt);
            info.setContactOrder((byte) 3);
            info.setContactType("一般联系人");
            info.setContactInfoRemark("{\"source\":\"联系人信息表迁移\"}");
            result.put(3, info);
        }
        if (StringUtils.isNotBlank(data.getContactNbrFor())) {
            info = UserContactChannelSynHandle.buildCustomerContactInfo(data.getUid(), defaultChannel, data.getContactNbrFor(), data.getContactNameFor(),
                    data.getContactRelFor(), data.getInfoTypeFor(), createdAt, updatedAt);
            info.setContactOrder((byte) 4);
            info.setContactType("一般联系人");
            info.setContactInfoRemark("{\"source\":\"联系人信息表迁移\"}");
            result.put(4, info);
        }
        // 过滤渠道信息表中有的顺位数据
        channelContacts.forEach(x -> {
            if (StringUtils.isNotBlank(x.getContactNbrFst())) {
                result.remove(1);
            }
            if (StringUtils.isNotBlank(x.getContactNbrSec())) {
                result.remove(2);
            }
            if (StringUtils.isNotBlank(x.getContactNbrThd())) {
                result.remove(3);
            }
            if (StringUtils.isNotBlank(x.getContactNbrFor())) {
                result.remove(4);
            }

        });
        return new ArrayList<>(result.values());
    }

    @Override
    public boolean compareData(UserContactInfo data, String pkType, Object pk) {
        // 接口层面比对
        UserContactInfoResp contactInfoPersonas = userContactService.getLatestUserContactInfo(data);
        String uid = data.getUid();
        List<CustomerContactInfo> contactList = customerContactService.findContactList(uid, null, false);
        UserContactInfoResp contactInfoCustomer = CustomerConvertUtil.convertToUserContactInfoResp(contactList);
        String fields = ObjectCompareUtil.fieldsEquals(contactInfoPersonas, contactInfoCustomer,
                migrationConfigs.getCompareExcludeFields().get(DataType.CUSTOMER_CONTACT_INFO.name()));
        if (StringUtils.isNotBlank(fields)) {
            fields = fields.substring(0, fields.length() - 1);
            log.warn("客户联系人信息比对异常，异常字段:{}，personas数据：{}，customer数据：{}", fields,
                    JSON.toJSONString(contactInfoPersonas), JSON.toJSONString(contactInfoCustomer));
            throw CompareException.of("客户联系人信息接口返回比对异常:" + fields);
        }
        // 数据库字段层面比对
        Condition<CustomerContactInfo> condition = new Condition<>(CustomerContactInfo.class);
        condition.and()
                .andEqual(CustomerContactInfo::getUid, uid)
                .andIn(CustomerContactInfo::getContactMobile,
                        Arrays.asList(data.getContactNbrFst(), data.getContactNbrSec(), data.getContactNbrThd(), data.getContactNbrFor()));
        List<CustomerContactInfo> contactInfos = customerContactInfoRepo.findAllByCondition(condition);
        customerContactCompareService.compareContactInfo(data, contactInfos);
        return true;
    }

    @Override
    public boolean dataRepair(UserContactInfo data, String dataPkType, String dataPk, String errMsg) {
        if (Objects.isNull(data)) {
            log.warn("未找到数据，无需修数，dataPk：{}", dataPk);
            return true;
        }
        //同步数据前先进行数据比对，如果比对成功，则直接返回，失败则重新同步数据
        boolean compareResult = false;
        try {
            compareResult = compareData(data, null, null);
        } catch (Exception e) {
            log.info("数据对比异常，uid:{}", data.getUid(), e);
        }
        if (compareResult) {
            log.info("数据对比通过，无需修复，uid:{}", data.getUid());
            throw SkipSynException.of("数据对比通过，无需修复");
        } else {
            // 重新同步数据
            syncCompareFailData(data);
        }
        return true;
    }

    private void syncCompareFailData(UserContactInfo data) {
        /*
         1、判断customer_contact_info表中是否有该联系人信息
         2、如果有，则更新该联系人信息
         3、如果没有，判断渠道联系人信息表是否有，如果没有则新增，如果有则跳过
         */
        String uid = data.getUid();
        String customerNo = userMapper.selectCustomerNoByUid(uid);
        if (StringUtils.isBlank(customerNo)) {
            throw new RuntimeException("客户或客户号不存在");
        }
        // 第一联系人数据修复
        fixFirstContactInfo(data, uid, customerNo);

        // 第二联系人数据修复
        fixSecondContactInfo(data, uid, customerNo);

        // 第三联系人数据修复
        fixThirdContactInfo(data, uid, customerNo);

        // 第四联系人数据修复
        fixForthContactInfo(data, uid, customerNo);
    }

    /**
     * 修复第一联系人数据异常
     *
     * @param data       personas联系人信息
     * @param uid        用户uid
     * @param customerNo 用户客户号
     */
    private void fixFirstContactInfo(UserContactInfo data, String uid, String customerNo) {
        String contactNbrFst = data.getContactNbrFst();
        String contactNameFst = data.getContactNameFst();
        if (StringUtils.isNotBlank(contactNbrFst) && StringUtils.isNotBlank(contactNameFst)) {
            Condition<CustomerContactInfo> condition = new Condition<>(CustomerContactInfo.class);
            condition.and().andEqual(CustomerContactInfo::getUid, uid)
                    .andEqual(CustomerContactInfo::getContactMobile, contactNbrFst)
                    .andEqual(CustomerContactInfo::getContactName, contactNameFst)
                    .andEqual(CustomerContactInfo::getContactOrder, 1)
                    .andEqual(CustomerContactInfo::getIsValid, true);
            // customer_contact_info表有数据则更新
            List<CustomerContactInfo> customerContactInfoList = customerContactInfoRepo.findAllByCondition(condition);
            if (CollectionUtils.isEmpty(customerContactInfoList)) {
                Condition<UserContactChannelInfo> channelInfoCondition = new Condition<>(UserContactChannelInfo.class);
                channelInfoCondition.and().andEqual(UserContactChannelInfo::getUid, uid)
                        .andEqual(UserContactChannelInfo::getContactNbrFst, contactNbrFst)
                        .andEqual(UserContactChannelInfo::getContactNameFst, contactNameFst);
                List<UserContactChannelInfo> channelInfoList = userContactChannelInfoMapper.findAllByCondition(channelInfoCondition);
                // 渠道联系人表数据为空则直接插入一条数据，否则直接跳过
                if (CollectionUtils.isEmpty(channelInfoList)) {
                    CustomerContactInfo customerContactInfo = UserContactChannelSynHandle
                            .buildCustomerContactInfo(data.getUid(), defaultChannel, data.getContactNbrFst(), data.getContactNameFst(),
                                    data.getContactRelFst(), data.getInfoTypeFst(), data.getCreatedAt(), data.getUpdatedAt());
                    customerContactInfo.setCustomerNo(customerNo);
                    customerContactInfo.setContactOrder((byte) 1);
                    customerContactInfo.setContactType("紧急联系人");
                    customerContactInfoRepo.save(customerContactInfo);
                } else {
                    throw SkipSynException.of("渠道联系人信息表数据已存在，无需同步");
                }
            } else {
                boolean contactInfoMatch = customerContactInfoList.stream().anyMatch(customerContactInfo ->
                        StringUtils.equals(customerContactInfo.getContactMobile(), data.getContactNbrFst()) &&
                                StringUtils.equals(customerContactInfo.getContactName(), data.getContactNameFst()) &&
                                StringUtils.equals(customerContactInfo.getContactSourceType(), data.getInfoTypeFst()) &&
                                StringUtils.equals(customerContactInfo.getContactRelation(), ContactRelationEnum.covertUserRelationDefaultOther(data.getContactRelFst()).name()));
                if (contactInfoMatch) {
                    return;
                }
                for (CustomerContactInfo customerContactInfo : customerContactInfoList) {
                    customerContactInfo.setContactRelation(ContactRelationEnum.covertUserRelationDefaultOther(data.getContactRelFst()).name());
                    customerContactInfo.setContactSourceType(data.getInfoTypeFst());
                    customerContactInfoRepo.updateByPrimaryKey(customerContactInfo);
                }
            }
        }
    }

    /**
     * 修复第二联系人数据异常
     *
     * @param data       personas联系人信息
     * @param uid        用户uid
     * @param customerNo 用户客户号
     */
    private void fixSecondContactInfo(UserContactInfo data, String uid, String customerNo) {
        String contactNbrSec = data.getContactNbrSec();
        String contactNameSec = data.getContactNameSec();
        if (StringUtils.isNotBlank(contactNbrSec) && StringUtils.isNotBlank(contactNameSec)) {
            Condition<CustomerContactInfo> condition = new Condition<>(CustomerContactInfo.class);
            condition.and().andEqual(CustomerContactInfo::getUid, uid)
                    .andEqual(CustomerContactInfo::getContactMobile, contactNbrSec)
                    .andEqual(CustomerContactInfo::getContactName, contactNameSec)
                    .andEqual(CustomerContactInfo::getContactOrder, 2)
                    .andEqual(CustomerContactInfo::getIsValid, true);
            // customer_contact_info表有数据则更新
            List<CustomerContactInfo> customerContactInfoList = customerContactInfoRepo.findAllByCondition(condition);
            if (CollectionUtils.isEmpty(customerContactInfoList)) {
                Condition<UserContactChannelInfo> channelInfoCondition = new Condition<>(UserContactChannelInfo.class);
                channelInfoCondition.and().andEqual(UserContactChannelInfo::getUid, uid)
                        .andEqual(UserContactChannelInfo::getContactNbrSec, contactNbrSec)
                        .andEqual(UserContactChannelInfo::getContactNameSec, contactNameSec);
                List<UserContactChannelInfo> channelInfoList = userContactChannelInfoMapper.findAllByCondition(channelInfoCondition);
                // 渠道联系人表数据为空则直接插入一条数据，否则直接跳过
                if (CollectionUtils.isEmpty(channelInfoList)) {
                    CustomerContactInfo customerContactInfo = UserContactChannelSynHandle
                            .buildCustomerContactInfo(data.getUid(), defaultChannel, data.getContactNbrSec(), data.getContactNameSec(),
                                    data.getContactRelSec(), data.getInfoTypeSec(), data.getCreatedAt(), data.getUpdatedAt());
                    customerContactInfo.setCustomerNo(customerNo);
                    customerContactInfo.setContactOrder((byte) 2);
                    customerContactInfo.setContactType("一般联系人");
                    customerContactInfoRepo.save(customerContactInfo);
                } else {
                    throw SkipSynException.of("渠道联系人信息表数据已存在，无需同步");
                }
            } else {
                boolean contactInfoMatch = customerContactInfoList.stream().anyMatch(customerContactInfo ->
                        StringUtils.equals(customerContactInfo.getContactMobile(), data.getContactNbrSec()) &&
                                StringUtils.equals(customerContactInfo.getContactName(), data.getContactNameSec()) &&
                                StringUtils.equals(customerContactInfo.getContactSourceType(), data.getInfoTypeSec()) &&
                                StringUtils.equals(customerContactInfo.getContactRelation(), ContactRelationEnum.covertUserRelationDefaultOther(data.getContactRelSec()).name()));
                if (contactInfoMatch) {
                    return;
                }
                for (CustomerContactInfo customerContactInfo : customerContactInfoList) {
                    customerContactInfo.setContactRelation(ContactRelationEnum.covertUserRelationDefaultOther(data.getContactRelSec()).name());
                    customerContactInfo.setContactSourceType(data.getInfoTypeSec());
                    customerContactInfoRepo.updateByPrimaryKey(customerContactInfo);
                }
            }
        }
    }

    /**
     * 修复第三联系人数据异常
     *
     * @param data       personas联系人信息
     * @param uid        用户uid
     * @param customerNo 用户客户号
     */
    private void fixThirdContactInfo(UserContactInfo data, String uid, String customerNo) {
        String contactNbrThd = data.getContactNbrThd();
        String contactNameThd = data.getContactNameThd();
        if (StringUtils.isNotBlank(contactNbrThd) && StringUtils.isNotBlank(contactNameThd)) {
            Condition<CustomerContactInfo> condition = new Condition<>(CustomerContactInfo.class);
            condition.and().andEqual(CustomerContactInfo::getUid, uid)
                    .andEqual(CustomerContactInfo::getContactMobile, contactNbrThd)
                    .andEqual(CustomerContactInfo::getContactName, contactNameThd)
                    .andEqual(CustomerContactInfo::getContactOrder, 3)
                    .andEqual(CustomerContactInfo::getIsValid, true);
            // customer_contact_info表有数据则更新
            List<CustomerContactInfo> customerContactInfoList = customerContactInfoRepo.findAllByCondition(condition);
            if (CollectionUtils.isEmpty(customerContactInfoList)) {
                Condition<UserContactChannelInfo> channelInfoCondition = new Condition<>(UserContactChannelInfo.class);
                channelInfoCondition.and().andEqual(UserContactChannelInfo::getUid, uid)
                        .andEqual(UserContactChannelInfo::getContactNbrThd, contactNbrThd)
                        .andEqual(UserContactChannelInfo::getContactNameThd, contactNameThd);
                List<UserContactChannelInfo> channelInfoList = userContactChannelInfoMapper.findAllByCondition(channelInfoCondition);
                // 渠道联系人表数据为空则直接插入一条数据，否则直接跳过
                if (CollectionUtils.isEmpty(channelInfoList)) {
                    CustomerContactInfo customerContactInfo = UserContactChannelSynHandle
                            .buildCustomerContactInfo(data.getUid(), defaultChannel, data.getContactNbrThd(), data.getContactNameThd(),
                                    data.getContactRelThd(), data.getInfoTypeThd(), data.getCreatedAt(), data.getUpdatedAt());
                    customerContactInfo.setCustomerNo(customerNo);
                    customerContactInfo.setContactOrder((byte) 3);
                    customerContactInfo.setContactType("一般联系人");
                    customerContactInfoRepo.save(customerContactInfo);
                } else {
                    throw SkipSynException.of("渠道联系人信息表数据已存在，无需同步");
                }
            } else {
                boolean contactInfoMatch = customerContactInfoList.stream().anyMatch(customerContactInfo ->
                        StringUtils.equals(customerContactInfo.getContactMobile(), data.getContactNbrThd()) &&
                                StringUtils.equals(customerContactInfo.getContactName(), data.getContactNameThd()) &&
                                StringUtils.equals(customerContactInfo.getContactSourceType(), data.getInfoTypeThd()) &&
                                StringUtils.equals(customerContactInfo.getContactRelation(), ContactRelationEnum.covertUserRelationDefaultOther(data.getContactRelThd()).name()));
                if (contactInfoMatch) {
                    return;
                }
                for (CustomerContactInfo customerContactInfo : customerContactInfoList) {
                    customerContactInfo.setContactRelation(ContactRelationEnum.covertUserRelationDefaultOther(data.getContactRelThd()).name());
                    customerContactInfo.setContactSourceType(data.getInfoTypeThd());
                    customerContactInfoRepo.updateByPrimaryKey(customerContactInfo);
                }
            }
        }
    }


    /**
     * 修复第四联系人数据异常
     *
     * @param data       personas联系人信息
     * @param uid        用户uid
     * @param customerNo 用户客户号
     */
    private void fixForthContactInfo(UserContactInfo data, String uid, String customerNo) {
        String contactNbrFor = data.getContactNbrFor();
        String contactNameFor = data.getContactNameFor();
        if (StringUtils.isNotBlank(contactNbrFor) && StringUtils.isNotBlank(contactNameFor)) {
            Condition<CustomerContactInfo> condition = new Condition<>(CustomerContactInfo.class);
            condition.and().andEqual(CustomerContactInfo::getUid, uid)
                    .andEqual(CustomerContactInfo::getContactMobile, contactNbrFor)
                    .andEqual(CustomerContactInfo::getContactName, contactNameFor)
                    .andEqual(CustomerContactInfo::getContactOrder, 4)
                    .andEqual(CustomerContactInfo::getIsValid, true);
            // customer_contact_info表有数据则更新
            List<CustomerContactInfo> customerContactInfoList = customerContactInfoRepo.findAllByCondition(condition);
            if (CollectionUtils.isEmpty(customerContactInfoList)) {
                Condition<UserContactChannelInfo> channelInfoCondition = new Condition<>(UserContactChannelInfo.class);
                channelInfoCondition.and().andEqual(UserContactChannelInfo::getUid, uid)
                        .andEqual(UserContactChannelInfo::getContactNbrFor, contactNbrFor)
                        .andEqual(UserContactChannelInfo::getContactNameFor, contactNameFor);
                List<UserContactChannelInfo> channelInfoList = userContactChannelInfoMapper.findAllByCondition(channelInfoCondition);
                // 渠道联系人表数据为空则直接插入一条数据，否则直接跳过
                if (CollectionUtils.isEmpty(channelInfoList)) {
                    CustomerContactInfo customerContactInfo = UserContactChannelSynHandle
                            .buildCustomerContactInfo(data.getUid(), defaultChannel, data.getContactNbrFor(), data.getContactNameFor(),
                                    data.getContactRelFor(), data.getInfoTypeFor(), data.getCreatedAt(), data.getUpdatedAt());
                    customerContactInfo.setCustomerNo(customerNo);
                    customerContactInfo.setContactOrder((byte) 4);
                    customerContactInfo.setContactType("一般联系人");
                    customerContactInfoRepo.save(customerContactInfo);
                } else {
                    throw SkipSynException.of("渠道联系人信息表数据已存在，无需同步");
                }
            } else {
                boolean contactInfoMatch = customerContactInfoList.stream().anyMatch(customerContactInfo ->
                        StringUtils.equals(customerContactInfo.getContactMobile(), data.getContactNbrFor()) &&
                                StringUtils.equals(customerContactInfo.getContactName(), data.getContactNameFor()) &&
                                StringUtils.equals(customerContactInfo.getContactSourceType(), data.getInfoTypeFor()) &&
                                StringUtils.equals(customerContactInfo.getContactRelation(), ContactRelationEnum.covertUserRelationDefaultOther(data.getContactRelFor()).name()));
                if (contactInfoMatch) {
                    return;
                }
                for (CustomerContactInfo customerContactInfo : customerContactInfoList) {
                    customerContactInfo.setContactRelation(ContactRelationEnum.covertUserRelationDefaultOther(data.getContactRelFor()).name());
                    customerContactInfo.setContactSourceType(data.getInfoTypeFor());
                    customerContactInfoRepo.updateByPrimaryKey(customerContactInfo);
                }
            }
        }
    }
}
