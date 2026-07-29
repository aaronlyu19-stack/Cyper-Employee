package cn.caijiajia.customercenter.migration.synhandle.customer;

import cn.caijiajia.customercenter.base.enums.ContactRelationEnum;
import cn.caijiajia.customercenter.customer.po.CustomerContactInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerContactInfoRepo;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.mapper.UserContactLogMapper;
import cn.caijiajia.customercenter.migration.personas.mapper.UserMapper;
import cn.caijiajia.customercenter.migration.personas.po.UserContactLog;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import cn.caijiajia.customercenter.migration.synservice.CustomerContactCompareService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 客户联系人数据迁移
 *
 * @author 付晓飞
 * @date 2024/7/6 下午3:14
 */
@Component
@Slf4j
public class UserContactLogSynHandle implements IDataSynHandle<UserContactLog> {

    @Resource
    private UserContactLogMapper userContactLogMapper;

    @Resource
    private CustomerContactInfoRepo customerContactInfoRepo;

    @Resource
    private UserMapper userMapper;

    @Resource
    private CustomerContactCompareService customerContactCompareService;

    /**
     * 数据迁移默认渠道
     */
    private final static String defaultChannel = "HB";

    @Override
    public List<UserContactLog> fetchData(Long minId, Long maxId) {
        Condition<UserContactLog> condition = new Condition<>(UserContactLog.class);
        condition.and().andLessThanEqual(UserContactLog::getId, maxId);
        condition.and().andGreaterThanEqual(UserContactLog::getId, minId);
        return userContactLogMapper.findAllByCondition(condition);
    }

    @Override
    public List<UserContactLog> fetchDataByPk(IncrementDataSynTask task) {
        String dataPkType = task.getDataPkType();
        String dataPk = task.getDataPk();
        if (StringUtils.equalsIgnoreCase(dataPkType, "id")) {
            return Collections.singletonList(userContactLogMapper.findByPrimaryKey(Long.valueOf(dataPk)));
        }
        return null;
    }

    @Override
    public boolean synData(UserContactLog data) throws SkipSynException {
        // 1. 构建客户联系人信息
        CustomerContactInfo info = buildCustomerContactInfo(data);
        // 2. 保存数据
        if (StringUtils.isBlank(info.getContactMobile())) {
            return true;
        }
        String customerNo = userMapper.selectCustomerNoByUid(data.getUid());
        if (StringUtils.isBlank(customerNo)) {
            throw new RuntimeException("客户或客户号不存在");
        }
        info.setCustomerNo(customerNo);
        // 3. 查询历史数据是否已存在相同手机号
        Condition<CustomerContactInfo> condition = new Condition<>(CustomerContactInfo.class);
        condition.and()
                .andEqual(CustomerContactInfo::getUid, info.getUid())
                .andEqual(CustomerContactInfo::getContactMobile, info.getContactMobile())
                .andEqual(CustomerContactInfo::getIsValid, info.getIsValid());
        List<CustomerContactInfo> contactInfos = customerContactInfoRepo.findAllByCondition(condition);
        // 4. 如果没有再记录
        if (CollectionUtils.isEmpty(contactInfos)) {
            customerContactInfoRepo.saveByHints(info, new Hints<CustomerContactInfo>().ignoreNullValue(true));
        }
        return true;
    }

    /**
     * 构建客户联系人信息
     *
     * @param data 历史的联系人数据
     * @return 迁移后的联系人数据
     */
    private CustomerContactInfo buildCustomerContactInfo(UserContactLog data) {
        CustomerContactInfo contactInfo = new CustomerContactInfo();
        contactInfo.setUid(data.getUid());
        contactInfo.setChannel(defaultChannel);
        String contactName = data.getContactName();
        if (StringUtils.isBlank(contactName)) {
            contactName = "未知";
        }
        contactInfo.setContactName(contactName);
        contactInfo.setContactOrder((byte) 101);
        contactInfo.setIsValid(false);
        contactInfo.setContactMobile(data.getContactMobile());
        String relation = data.getContactRelation();
        if (StringUtils.isBlank(relation)) {
            relation = ContactRelationEnum.USER_RELATION_OTHER.name();
        } else {
            relation = Optional.ofNullable(ContactRelationEnum.covertUserRelation(relation)).orElse(ContactRelationEnum.USER_RELATION_OTHER).name();
        }
        contactInfo.setContactRelation(relation);
        contactInfo.setContactType("一般联系人");
        contactInfo.setContactInfoRemark("{\"source\":\"联系人日志信息表迁移\"}");
        contactInfo.setCreatedAt(data.getCreatedAt());
        contactInfo.setUpdatedAt(data.getUpdatedAt());
        return contactInfo;
    }

    @Override
    public boolean compareData(UserContactLog data, String pkType, Object pk) {
        // 数据库字段层面比对
        String uid = data.getUid();
        String contactMobile = data.getContactMobile();
        String contactName = data.getContactName();
        if (StringUtils.isBlank(contactName)) {
            contactName = "未知";
        }
        String contactRelation = data.getContactRelation();
        Condition<CustomerContactInfo> condition = new Condition<>(CustomerContactInfo.class);
        condition.and().andEqual(CustomerContactInfo::getUid, uid)
                .andEqual(CustomerContactInfo::getContactMobile, contactMobile)
                .andEqual(CustomerContactInfo::getContactName, contactName)
                .andEqual(CustomerContactInfo::getContactRelation, ContactRelationEnum.covertUserRelationDefaultOther(contactRelation).name());
        List<CustomerContactInfo> contactInfos = customerContactInfoRepo.findAllByCondition(condition);
        customerContactCompareService.compareContactLogInfo(data, contactInfos);
        return true;
    }


    @Override
    public boolean dataRepair(UserContactLog data, String dataPkType, String dataPk, String errMsg) {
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
            syncContactLogCompareFailData(data);
        }
        return true;
    }

    /**
     * 同步数据对比失败的数据
     *
     * @param data 联系人日志数据
     */
    private void syncContactLogCompareFailData(UserContactLog data) {
        // contactLog只存在有或者没有，如果没有，修数逻辑直接补充一条记录即可
        CustomerContactInfo contactInfo = buildCustomerContactInfo(data);
        String customerNo = userMapper.selectCustomerNoByUid(data.getUid());
        if (StringUtils.isBlank(customerNo)) {
            throw new RuntimeException("客户或客户号不存在");
        }
        contactInfo.setCustomerNo(customerNo);
        customerContactInfoRepo.saveByHints(contactInfo, new Hints<CustomerContactInfo>().ignoreNullValue(true));
    }
}
