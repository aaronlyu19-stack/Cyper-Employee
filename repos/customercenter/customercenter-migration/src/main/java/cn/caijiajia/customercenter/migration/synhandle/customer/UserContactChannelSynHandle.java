package cn.caijiajia.customercenter.migration.synhandle.customer;

import cn.caijiajia.customercenter.base.aspect.ChannelConvertAspect;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.customercenter.base.util.LockUtil;
import cn.caijiajia.customercenter.customer.po.CustomerContactInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerContactInfoRepo;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.mapper.UserContactChannelInfoMapper;
import cn.caijiajia.customercenter.migration.personas.mapper.UserMapper;
import cn.caijiajia.customercenter.migration.personas.po.UserContactChannelInfo;
import cn.caijiajia.customercenter.migration.personas.po.UserContactInfo;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import cn.caijiajia.customercenter.migration.synservice.CustomerContactCompareService;
import cn.caijiajia.customercenter.migration.synservice.CustomerContactSynService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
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
@Component
@Slf4j
public class UserContactChannelSynHandle implements IDataSynHandle<UserContactChannelInfo> {

    @Resource
    private UserContactChannelInfoMapper userContactChannelInfoMapper;

    @Resource
    private CustomerContactInfoRepo customerContactInfoRepo;

    @Resource
    private CustomerContactSynService customerContactSynService;

    @Resource
    private CommonConfigs commonConfigs;

    @Resource
    private UserMapper userMapper;

    @Resource
    private CustomerContactCompareService customerContactCompareService;

    // 号码获取类型
    private final static Set<String> CONTACT_SOURCE_TYPE_SET = ImmutableSet.of("R", "O", "T");

    // 主营渠道列表
    private final static Set<String> CONTACT_HB_CHANNEL_SET = ImmutableSet.of("WEAPP_CASH", "HB_PAY", "HB_CASH", "WEAPP", "HUANBEIAPP", "H5_APPLY", "HB");

    @Override
    public List<UserContactChannelInfo> fetchData(Long minId, Long maxId) {
        Condition<UserContactChannelInfo> condition = new Condition<>(UserContactChannelInfo.class);
        condition.and().andLessThanEqual(UserContactChannelInfo::getId, maxId);
        condition.and().andGreaterThanEqual(UserContactChannelInfo::getId, minId);
        return userContactChannelInfoMapper.findAllByCondition(condition);
    }

    @Override
    public List<UserContactChannelInfo> fetchDataByPk(IncrementDataSynTask task) {
        String dataPkType = task.getDataPkType();
        String dataPk = task.getDataPk();
        if ("id".equalsIgnoreCase(dataPkType)) {
            Long id = Long.valueOf(dataPk);
            return fetchData(id, id);
        }
        Condition<UserContactInfo> condition = new Condition<>(UserContactInfo.class);
        condition.and().andEqual(UserContactInfo::getUid, dataPk);
        return userContactChannelInfoMapper.findAllByCondition(condition);
    }

    @Override
    public boolean synData(UserContactChannelInfo data) throws SkipSynException {
        String uid = data.getUid();
        String customerNo = userMapper.selectCustomerNoByUid(uid);
        if (StringUtils.isBlank(customerNo)) {
            throw new RuntimeException("客户或客户号不存在");
        }
        String channel = ChannelConvertAspect.channelConvert(data.getChannel(), commonConfigs.getChannelConvertMapper());
        if (StringUtils.isBlank(channel)) {
            channel = "HB";
        }
        // 1. 构建客户联系人信息
        String finalChannel = channel;
        return LockUtil.createCustomerLock(() -> {
            List<CustomerContactInfo> infos = buildCustomerContactInfo(data, finalChannel);
            if (infos.isEmpty()) {
                return true;
            }
            List<CustomerContactInfo> toSave = infos.stream()
                    .peek(x -> x.setCustomerNo(customerNo))
                    .collect(Collectors.toList());
            // 2. 保存数据
            customerContactSynService.overrideContactList(toSave, uid, finalChannel);
            return true;
        }, uid);
    }

    @Override
    public boolean synIncrementData(UserContactChannelInfo data, String operationType) {
        return synData(data);
    }

    /**
     * 构建客户联系人信息
     *
     * @param data 历史的联系人数据
     * @return 迁移后的联系人数据
     */
    private List<CustomerContactInfo> buildCustomerContactInfo(UserContactChannelInfo data, String channel) {
        List<CustomerContactInfo> result = new ArrayList<>(4);
        CustomerContactInfo info;
        Date updatedAt = data.getUpdatedAt();
        Date createdAt = data.getCreatedAt();
        if (StringUtils.isNotBlank(data.getContactNbrFst())) {
            info = buildCustomerContactInfo(data.getUid(), channel, data.getContactNbrFst(), data.getContactNameFst(),
                    data.getContactRelFst(), data.getInfoTypeFst(), createdAt, updatedAt);
            info.setContactOrder((byte) 1);
            info.setContactType("亲密联系人");
            info.setContactInfoRemark("{\"source\":\"渠道联系人信息表迁移\"}");
            result.add(info);
        }
        if (StringUtils.isNotBlank(data.getContactNbrSec())) {
            info = buildCustomerContactInfo(data.getUid(), channel, data.getContactNbrSec(), data.getContactNameSec(),
                    data.getContactRelSec(), data.getInfoTypeSec(), createdAt, updatedAt);
            info.setContactOrder((byte) 2);
            info.setContactType("一般联系人");
            info.setContactInfoRemark("{\"source\":\"渠道联系人信息表迁移\"}");
            result.add(info);
        }
        if (StringUtils.isNotBlank(data.getContactNbrThd())) {
            info = buildCustomerContactInfo(data.getUid(), channel, data.getContactNbrThd(), data.getContactNameThd(),
                    data.getContactRelThd(), data.getInfoTypeThd(), createdAt, updatedAt);
            info.setContactOrder((byte) 3);
            info.setContactType("一般联系人");
            info.setContactInfoRemark("{\"source\":\"渠道联系人信息表迁移\"}");
            result.add(info);
        }
        if (StringUtils.isNotBlank(data.getContactNbrFor())) {
            info = buildCustomerContactInfo(data.getUid(), channel, data.getContactNbrFor(), data.getContactNameFor(),
                    data.getContactRelFor(), data.getInfoTypeFor(), createdAt, updatedAt);
            info.setContactOrder((byte) 4);
            info.setContactType("一般联系人");
            info.setContactInfoRemark("{\"source\":\"渠道联系人信息表迁移\"}");
            result.add(info);
        }
        return result;
    }

    /**
     * 构建客户联系人信息
     *
     * @param uid       用户id
     * @param channel   渠道
     * @param mobile    手机号
     * @param name      姓名
     * @param relation  关系
     * @param source    来源
     * @param createdAt 创建时间
     * @param updatedAt 更新时间
     * @return 客户联系人信息
     */
    public static CustomerContactInfo buildCustomerContactInfo(String uid, String channel, String mobile, String name,
                                                               String relation, String source, Date createdAt, Date updatedAt) {
        CustomerContactInfo info = new CustomerContactInfo();
        info.setUid(uid);
        info.setChannel(channel);
        info.setContactMobile(mobile);
        if (StringUtils.isBlank(name)) {
            name = "未知";
        }
        info.setContactName(name);
        if (StringUtils.isBlank(relation)) {
            relation = ContactRelationEnum.USER_RELATION_OTHER.name();
        } else {
            relation = Optional.ofNullable(ContactRelationEnum.covertUserRelation(relation)).orElse(ContactRelationEnum.USER_RELATION_OTHER).name();
        }
        info.setContactRelation(relation);
        if (CONTACT_SOURCE_TYPE_SET.contains(source)) {
            info.setContactSourceType(source);
        }
        info.setCreatedAt(createdAt);
        info.setUpdatedAt(updatedAt);
        info.setIsValid(true);
        return info;
    }

    @Override
    public boolean compareData(UserContactChannelInfo data, String pkType, Object pk) {
        // 不需要接口层面比对
        // 数据库字段层面比对
        String uid = data.getUid();
        String channel = ChannelConvertAspect.channelConvert(data.getChannel(), commonConfigs.getChannelConvertMapper());
        if (StringUtils.isBlank(channel)) {
            channel = "HB";
        }
        Condition<CustomerContactInfo> condition = new Condition<>(CustomerContactInfo.class);
        condition.and()
                .andEqual(CustomerContactInfo::getUid, uid)
                .andEqual(CustomerContactInfo::getChannel, channel)
                .andEqual(CustomerContactInfo::getIsValid, true)
                .andIn(CustomerContactInfo::getContactMobile,
                        Arrays.asList(data.getContactNbrFst(), data.getContactNbrSec(), data.getContactNbrThd(), data.getContactNbrFor()));
        List<CustomerContactInfo> contactInfos = customerContactInfoRepo.findAllByCondition(condition);
        customerContactCompareService.compareContactChannelInfo(data, contactInfos);
        return true;
    }

    @Override
    public boolean dataRepair(UserContactChannelInfo data, String dataPkType, String dataPk, String errMsg) {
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
            syncContactChannelCompareFailData(data);
        }
        return true;
    }

    /**
     * 同步渠道联系人比较失败数据
     *
     * @param data 比对失败的渠道联系人数据
     */
    private void syncContactChannelCompareFailData(UserContactChannelInfo data) {
        String uid = data.getUid();
        String customerNo = userMapper.selectCustomerNoByUid(uid);
        if (StringUtils.isBlank(customerNo)) {
            throw new RuntimeException("客户或客户号不存在");
        }
        String channel = ChannelConvertAspect.channelConvert(data.getChannel(), commonConfigs.getChannelConvertMapper());
        Condition<CustomerContactInfo> contactInfoCondition = new Condition<>(CustomerContactInfo.class);
        contactInfoCondition.and()
                .andEqual(CustomerContactInfo::getUid, uid)
                .andEqual(CustomerContactInfo::getChannel, channel)
                .andEqual(CustomerContactInfo::getIsValid, true);
        List<CustomerContactInfo> customerContactInfoList = customerContactInfoRepo.findAllByCondition(contactInfoCondition);
        // 判断并处理第一联系人
        if (StringUtils.isNotBlank(data.getContactNbrFst())) {
            boolean notExistContactFst = customerContactInfoList.stream()
                    .noneMatch(contactInfo -> StringUtils.equals(contactInfo.getContactMobile(), data.getContactNbrFst()));
            if (notExistContactFst) {
                CustomerContactInfo customerContactInfo = buildCustomerContactInfo(data.getUid(), channel, data.getContactNbrFst(), data.getContactNameFst(), data.getContactRelFst(),
                        data.getInfoTypeFst(), 1, customerNo, data.getCreatedAt(), data.getUpdatedAt());
                saveContactInfo(customerContactInfo);
            }
        }
        // 判断并处理第二联系人
        if (StringUtils.isNotBlank(data.getContactNbrSec())) {
            boolean notExistContactSec = customerContactInfoList.stream()
                    .noneMatch(contactInfo -> StringUtils.equals(contactInfo.getContactMobile(), data.getContactNbrSec()));
            if (notExistContactSec) {
                CustomerContactInfo customerContactInfo = buildCustomerContactInfo(data.getUid(), channel, data.getContactNbrSec(), data.getContactNameSec(), data.getContactRelSec(),
                        data.getInfoTypeSec(), 2, customerNo, data.getCreatedAt(), data.getUpdatedAt());
                saveContactInfo(customerContactInfo);
            }
        }
        // 判断并处理第三联系人
        if (StringUtils.isNotBlank(data.getContactNbrThd())) {
            boolean notExistContactThd = customerContactInfoList.stream()
                    .noneMatch(contactInfo -> StringUtils.equals(contactInfo.getContactMobile(), data.getContactNbrThd()));
            if (notExistContactThd) {
                CustomerContactInfo customerContactInfo = buildCustomerContactInfo(data.getUid(), channel, data.getContactNbrThd(), data.getContactNameThd(), data.getContactRelThd(),
                        data.getInfoTypeThd(), 3, customerNo, data.getCreatedAt(), data.getUpdatedAt());
                saveContactInfo(customerContactInfo);
            }
        }
        // 判断并处理第四联系人
        if (StringUtils.isNotBlank(data.getContactNbrFor())) {
            boolean notExistContactFor = customerContactInfoList.stream()
                    .noneMatch(contactInfo -> StringUtils.equals(contactInfo.getContactMobile(), data.getContactNbrFor()));
            if (notExistContactFor) {
                CustomerContactInfo customerContactInfo = buildCustomerContactInfo(data.getUid(), channel, data.getContactNbrFor(), data.getContactNameFor(), data.getContactRelFor(),
                        data.getInfoTypeFor(), 4, customerNo, data.getCreatedAt(), data.getUpdatedAt());
                saveContactInfo(customerContactInfo);
            }
        }

    }


    private CustomerContactInfo buildCustomerContactInfo(String uid, String channel, String contactMobile,
                                                         String contactName, String contactRelation,
                                                         String contactSourceType, int contactOrder,
                                                         String customerNo,
                                                         Date createdAt, Date updatedAt) {
        CustomerContactInfo customerContactInfo = new CustomerContactInfo();
        customerContactInfo.setUid(uid);
        customerContactInfo.setChannel(channel);
        customerContactInfo.setCustomerNo(customerNo);
        customerContactInfo.setContactMobile(contactMobile);
        customerContactInfo.setContactName(contactName);
        customerContactInfo.setContactSourceType(contactSourceType);
        ContactRelationEnum contactRelationEnum = ContactRelationEnum.covertUserRelationDefaultOther(contactRelation);
        customerContactInfo.setContactRelation(contactRelationEnum.name());
        customerContactInfo.setContactOrder((byte) contactOrder);
        if (contactOrder == 1) {
            customerContactInfo.setContactType("紧急联系人");
        } else {
            customerContactInfo.setContactType("一般联系人");
        }
        Map<String, String> map = Maps.newHashMap();
        map.put("source", "修数脚本修复数据");
        customerContactInfo.setContactInfoRemark(JSON.toJSONString(map));
        customerContactInfo.setCreatedAt(createdAt);
        customerContactInfo.setUpdatedAt(updatedAt);
        customerContactInfo.setIsValid(true);
        return customerContactInfo;
    }

    /**
     * 修数保存联系人信息
     *
     * @param contactInfo 联系人信息
     */
    private void saveContactInfo(CustomerContactInfo contactInfo) {
        String uid = contactInfo.getUid();
        String channel = contactInfo.getChannel();
        List<CustomerContactInfo> srcContacts = customerContactInfoRepo.findAllValid(uid, channel);
        List<CustomerContactInfo> sameMobileContactList = srcContacts.stream()
                .filter(contact -> StringUtils.equals(contact.getContactMobile(), contactInfo.getContactMobile()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(sameMobileContactList)) {
            // 如果为空，代表没有相同的手机号，判断是否有改顺位的记录，如果有则置为失效，然后插入新记录
            srcContacts.stream()
                    .filter(contact -> Objects.equals(contact.getContactOrder(), contactInfo.getContactOrder()))
                    .findFirst().ifPresent((o) -> customerContactInfoRepo.invalidContactList(Lists.newArrayList(o)));
            customerContactInfoRepo.saveAllByHints(Lists.newArrayList(contactInfo),
                    new Hints<CustomerContactInfo>().ignoreNullValue(true));
        } else {
            for (CustomerContactInfo sameMobileContact : sameMobileContactList) {
                // 针对不同顺位的相同手机号记录做不通的处理
                if (sameMobileContact.getContactOrder() <= contactInfo.getContactOrder()) {
                    // 如果新增联系人和已有联系人姓名和关系都相同，则插入到只更新联系人列表中
                    if (StringUtils.equals(sameMobileContact.getContactName(), contactInfo.getContactName())
                            && StringUtils.equals(sameMobileContact.getContactRelation(), contactInfo.getContactRelation())) {
                        sameMobileContact.setUpdatedAt(new Date());
                        customerContactInfoRepo.updateByPrimaryKey(sameMobileContact);
                    } else {
                        // 如果新增联系人和已有联系人姓名和关系不相同，则把旧联系人插入到删除联系人列表中，新联系人插入到插入联系人列表中
                        contactInfo.setContactOrder(sameMobileContact.getContactOrder());
                        if (sameMobileContact.getContactOrder() == 1) {
                            contactInfo.setContactType("紧急联系人");
                        }
                        customerContactInfoRepo.invalidContactList(Lists.newArrayList(sameMobileContact));
                        customerContactInfoRepo.saveAllByHints(Lists.newArrayList(contactInfo),
                                new Hints<CustomerContactInfo>().ignoreNullValue(true));
                    }
                } else {
                    customerContactInfoRepo.invalidContactList(Lists.newArrayList(sameMobileContact));
                    // 如果相同的手机号是比更新的顺位大，则将新增的手机号更新到当前顺位
                    srcContacts.stream()
                            .filter(contact -> Objects.equals(contact.getContactOrder(), contactInfo.getContactOrder()))
                            .findFirst().ifPresent((o) -> customerContactInfoRepo.invalidContactList(Lists.newArrayList(o)));
                    customerContactInfoRepo.saveAllByHints(Lists.newArrayList(contactInfo),
                            new Hints<CustomerContactInfo>().ignoreNullValue(true));
                }
            }
        }
    }
}
