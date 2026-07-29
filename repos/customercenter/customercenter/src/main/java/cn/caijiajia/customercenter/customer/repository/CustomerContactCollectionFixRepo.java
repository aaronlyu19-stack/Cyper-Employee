package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.base.enums.PhoneTypeEnum;
import cn.caijiajia.customercenter.customer.mapper.CustomerContactCollectionFixMapper;
import cn.caijiajia.customercenter.customer.po.CustomerContactCollectionFix;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 号码服务修复数据表的数据操作类
 *
 * @author 付晓飞
 * @date 2025/2/21 11:36
 */
@Repository
public class CustomerContactCollectionFixRepo extends BaseRepository<CustomerContactCollectionFix, CustomerContactCollectionFixMapper> {

    // 成功状态
    private final String successStatus = "SUCCESS";
    // 初始状态
    private final String initStatus = "INIT";

    /**
     * 修改号码服务修复状态为成功
     *
     * @param uid           用户id
     * @param phoneTypeEnum 号码类型
     */
    public void success(String uid, PhoneTypeEnum phoneTypeEnum) {
        // 1. 构建查询条件
        Condition<CustomerContactCollectionFix> condition = new Condition<>(CustomerContactCollectionFix.class);
        // 根据uid和phoneType查询
        condition.and().andEqual(CustomerContactCollectionFix::getUid, uid)
                .andEqual(CustomerContactCollectionFix::getPhoneType, phoneTypeEnum.name());
        // 2. 构建更新数据
        CustomerContactCollectionFix customerContactCollectionFix = new CustomerContactCollectionFix();
        customerContactCollectionFix.setFixStatus(successStatus);
        // 3. 更新数据
        updateByHints(customerContactCollectionFix, condition, new Hints<CustomerContactCollectionFix>().ignoreNullValue(true));
    }

    /**
     * 查询需要修复的数据
     *
     * @param phoneTypeEnum 号码类型
     * @param dataNum       数据量
     */
    public List<CustomerContactCollectionFix> findToFix(PhoneTypeEnum phoneTypeEnum, int dataNum) {
        Condition<CustomerContactCollectionFix> condition = new Condition<>(CustomerContactCollectionFix.class);
        condition.and().andEqual(CustomerContactCollectionFix::getFixStatus, initStatus)
                .andEqual(CustomerContactCollectionFix::getPhoneType, phoneTypeEnum.name());
        Hints<CustomerContactCollectionFix> hints = new Hints<>();
        hints.limit(dataNum);
        return findAllByConditionHints(condition, hints);
    }
}
