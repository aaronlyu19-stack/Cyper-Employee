package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.base.enums.PhoneTypeEnum;
import cn.caijiajia.customercenter.customer.contact.mapper.CustomerContactCollectionMapper;
import cn.caijiajia.customercenter.customer.enums.PhoneTypeLatestEnum;
import cn.caijiajia.customercenter.customer.po.CustomerContactCollection;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 号码服务表的数据操作类
 *
 * @author 黄士民
 * @date 2024/5/8 16:45
 */
@Repository
public class CustomerContactCollectionRepo extends BaseRepository<CustomerContactCollection, CustomerContactCollectionMapper> {


    /**
     * @param uid             用户uid
     * @param phoneType       手机号类型
     * @param phoneTypeLatest 最新记录标志
     * @param channel         渠道
     * @return
     */
    public CustomerContactCollection findContactByUidAndPhoneTypeAndPhoneTypeLatestAndChannel(String uid, String phoneType, String phoneTypeLatest, String channel) {
        Condition<CustomerContactCollection> condition = new Condition<>(CustomerContactCollection.class);
        condition.and()
                .andEqual(CustomerContactCollection::getUid, uid)
                .andEqual(CustomerContactCollection::getPhoneType, phoneType);

        Optional.ofNullable(channel).ifPresent(c -> condition.and().andEqual(CustomerContactCollection::getChannel, channel));
        Optional.ofNullable(phoneTypeLatest).ifPresent(c -> condition.and().andEqual(CustomerContactCollection::getPhoneTypeLatest, phoneTypeLatest));
        return findOne(condition);
    }


    /**
     * 根据uid + 客户ID查询所有有效的号码信息
     *
     * @param uid        客户uid
     * @param customerNo 客户编号
     * @return
     */
    public List<CustomerContactCollection> findContactByUidAndCustomerNo(String uid, String customerNo) {
        Condition<CustomerContactCollection> condition = new Condition<>(CustomerContactCollection.class);
        condition.and()
                .andEqual(CustomerContactCollection::getUid, uid)
                .andEqual(CustomerContactCollection::getCustomerNo, customerNo)
                .andEqual(CustomerContactCollection::getPhoneTypeLatest, PhoneTypeLatestEnum.EFFECTIVE.getNum());
        return findAllByCondition(condition);
    }

    /**
     * 根据uid 查询所有有效的号码信息
     *
     * @param uid 客户uid
     * @return
     */
    public CustomerContactCollection findContactByUid(String uid) {
        Condition<CustomerContactCollection> condition = new Condition<>(CustomerContactCollection.class);
        condition.and()
                .andEqual(CustomerContactCollection::getUid, uid)
                .andEqual(CustomerContactCollection::getPhoneTypeLatest, PhoneTypeLatestEnum.EFFECTIVE.getNum());
        Hints<CustomerContactCollection> hints = new Hints<>();
        hints.addSort(CustomerContactCollection::getCreatedAt, Direction.DESC);
        return findOne(condition);
    }

    /**
     * 根据id，更新号码号码是否最新标志
     *
     * @param id              数据库主键
     * @param uid              数据库主键
     * @param phoneTypeLatest 最新标志
     */
    public void updatePhoneTypeLatestByIdAndUid(Long id, String uid, String phoneTypeLatest) {
        CustomerContactCollection customerContactCollection = new CustomerContactCollection();
        customerContactCollection.setUid(uid);
        customerContactCollection.setPhoneTypeLatest(phoneTypeLatest);
        updateByPrimaryKeyAndUid(customerContactCollection, id, uid);
    }

    /**
     * 根据uid删除号码记录
     *
     * @param uid
     */
    public void deleteByUid(String uid) {
        Condition<CustomerContactCollection> condition = new Condition<>(CustomerContactCollection.class);
        condition.and()
                .andEqual(CustomerContactCollection::getUid, uid);

        delete(condition);
    }

    /**
     * 查询多个uid下的号码类型
     *
     * @param phoneTypeLatest 最新的标志
     * @param uids            uid集合
     * @param phoneTypes      号码类型
     * @return
     */
    public List<CustomerContactCollection> selectByPhoneTypeLatestAndUidInAndPhoneTypeIn(String phoneTypeLatest, List<String> uids, List<String> phoneTypes) {
        Condition<CustomerContactCollection> condition = new Condition<>(CustomerContactCollection.class);
        condition.and()
                .andIn(CustomerContactCollection::getUid, uids)
                .andEqual(CustomerContactCollection::getPhoneTypeLatest, phoneTypeLatest)
                .andIn(CustomerContactCollection::getPhoneType, phoneTypes);
        return findAllByCondition(condition);
    }

    /**
     * 根据时间区间查询多个uid的号码类型
     *
     * @param uids         uid集合
     * @param phoneType    号码类型
     * @param createdStart 开始时间
     * @param createdEnd   结束时间
     * @return
     */
    public List<CustomerContactCollection> selectByUidInAndPhoneTypeAndCreatedAt(List<String> uids, String phoneType, Date createdStart, Date createdEnd) {
        Condition<CustomerContactCollection> condition = new Condition<>(CustomerContactCollection.class);
        condition.and()
                .andIn(CustomerContactCollection::getUid, uids)
                .andEqual(CustomerContactCollection::getPhoneType, phoneType)
                .andBetween(CustomerContactCollection::getCreatedAt, createdStart, createdEnd);
        return findAllByCondition(condition);
    }

    /**
     * 根据uid + id更新数据，因为号码服务是分表的，所以要加上uid为条件
     *
     * @param updateCollection
     * @param id
     * @param uid
     */
    public void updateByPrimaryKeyAndUid(CustomerContactCollection updateCollection, Long id, String uid) {
        Condition<CustomerContactCollection> condition = new Condition<>(CustomerContactCollection.class);
        condition.and()
                .andEqual(CustomerContactCollection::getUid, uid)
                .andEqual(CustomerContactCollection::getId, id);

        update(updateCollection, condition);
    }

    /**
     * 根据uid和手机号类型更新最新号码的 phone_type_latest 字段为 1
     *
     * @param uid               用户uid
     * @param phoneTypeEnum     号码类型
     */
    public void phoneTypeLatestFix(String uid, PhoneTypeEnum phoneTypeEnum) {
        // 1. 构建查询条件
        Condition<CustomerContactCollection> condition = new Condition<>(CustomerContactCollection.class);
        // 根据uid、号码类型查询
        condition.and()
                .andEqual(CustomerContactCollection::getUid, uid)
                .andEqual(CustomerContactCollection::getPhoneType, phoneTypeEnum.name());
        // 按照创建时间倒序，只取一条
        Hints<CustomerContactCollection> hints = new Hints<>();
        hints.addSort(CustomerContactCollection::getCreatedAt, Direction.DESC);
        hints.limit(1);
        // 不更新为空的字段（只更新 phone_type_latest 字段）
        hints.ignoreNullValue(true);
        // 2. 查询数据
        List<CustomerContactCollection> list = this.findAllByConditionHints(condition, hints);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        // 3. 构建待保存的数据，phone_type_latest 字段为 1
        CustomerContactCollection toSave = list.get(0);
        if (toSave == null || PhoneTypeLatestEnum.EFFECTIVE.getNum().equals(toSave.getPhoneTypeLatest())) {
            // 数据为空或者最新标志为 1，直接返回
            return;
        }
        toSave.setPhoneTypeLatest(PhoneTypeLatestEnum.EFFECTIVE.getNum());
        // 4. 数据更新
        this.updateByPrimaryKeyAndUid(toSave, toSave.getId(), uid);
    }
}
