package cn.caijiajia.customercenter.migration.synservice;

import cn.caijiajia.customercenter.base.enums.ContactSourceType;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactForm;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.customer.po.CustomerContactInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerContactInfoRepo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.customercenter.base.enums.ContactRelationEnum.USER_RELATION_OTHER;

/**
 * 联系人同步服务
 *
 * @author 付晓飞
 * @date 2024/7/30 上午10:16
 */
@Component
public class CustomerContactSynService {

    @Resource
    private CustomerContactInfoRepo customerContactInfoRepo;

    /**
     * 覆盖联系人信息(数据迁移使用)
     *
     * @param targetContacts 新的联系人列表
     * @param uid         用户id
     * @param channel     渠道
     * @return 插入成功的联系人的数量
     */
    public int overrideContactList(List<CustomerContactInfo> targetContacts, String uid, String channel) {
        // 2. 查询现有的有效的联系人
        List<CustomerContactInfo> srcContacts = customerContactInfoRepo.findAllValid(uid, channel);
        // 3. 过滤需要新增的联系人
        Set<Byte> mobileOrderSet = filterContactList(targetContacts, srcContacts);
        if (CollectionUtils.isEmpty(mobileOrderSet)) {
            LogUtil.warn("没有需要新增的联系人", "overrideContactList", uid);
            return 0;
        }
        // 4. 对需要新增的顺位联系人，置为失效
        customerContactInfoRepo.invalidAllMigration(uid, channel, mobileOrderSet);
        // 5. 新增联系人
        return createContactList(targetContacts, mobileOrderSet);
    }


    /**
     * 创建联系人信息
     *
     * @param targetContacts            联系人操作请求
     * @param byteSet 需要保存的联系方式及顺位映射，如果为空，保存全部
     * @return 插入数据条数
     */
    private int createContactList(List<CustomerContactInfo> targetContacts, Set<Byte> byteSet) {
        if (CollectionUtils.isEmpty(byteSet)) {
            return customerContactInfoRepo.saveAllByHints(targetContacts, new Hints<CustomerContactInfo>().ignoreNullValue(true));
        }
        List<CustomerContactInfo> contactInfos = new ArrayList<>(targetContacts.size());
        for (CustomerContactInfo contactInfo : targetContacts) {
            // mobileOrderMap为空，或者 联系人顺位匹配时，进行数据保存
            if (byteSet.contains(contactInfo.getContactOrder())) {
                contactInfos.add(contactInfo);
            }
        }
        if (CollectionUtils.isEmpty(contactInfos)) {
            return 0;
        }
        // 历史联系人删除
        Condition<CustomerContactInfo> condition = new Condition<>(CustomerContactInfo.class);
        condition.and()
                .andEqual(CustomerContactInfo::getUid, contactInfos.get(0).getUid())
                .andEqual(CustomerContactInfo::getChannel, contactInfos.get(0).getChannel())
                .andEqual(CustomerContactInfo::getIsValid, false)
                .andIn(CustomerContactInfo::getContactMobile, contactInfos.stream().map(CustomerContactInfo::getContactMobile).collect(Collectors.toList()));
        customerContactInfoRepo.delete(condition);
        return customerContactInfoRepo.saveAllByHints(contactInfos, new Hints<CustomerContactInfo>().ignoreNullValue(true));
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
     * 对需要保存的联系人列表进行数据过滤
     *
     * @param targetContacts 提交的联系方式列表
     * @param srcContacts    现有的最新的联系方式列表
     * @return 需要保存的顺位(即原数据需要置为失效的顺位)
     */
    private Set<Byte> filterContactList(List<CustomerContactInfo> targetContacts, List<CustomerContactInfo> srcContacts) {
        Set<Byte> result = new HashSet<>(targetContacts.size());
        Map<Byte, List<CustomerContactInfo>> srcCollect = srcContacts.stream()
                .collect(Collectors.groupingBy(CustomerContactInfo::getContactOrder));
        for (CustomerContactInfo targetInfo : targetContacts) {
            List<CustomerContactInfo> srcInfos = srcCollect.get(targetInfo.getContactOrder());
            if (CollectionUtils.isNotEmpty(srcInfos)) {
                CustomerContactInfo srcInfo = srcInfos.get(0);
                if (!StringUtils.equals(srcInfo.getContactMobile(), targetInfo.getContactMobile())
                    || !StringUtils.equals(srcInfo.getContactName(), targetInfo.getContactName())
                    || !StringUtils.equals(srcInfo.getContactRelation(), targetInfo.getContactRelation())
                    || !StringUtils.equals(srcInfo.getContactSourceType(), targetInfo.getContactSourceType())) {
                    result.add(targetInfo.getContactOrder());
                }
            } else {
                result.add(targetInfo.getContactOrder());
            }
        }
        return result;
    }
}
