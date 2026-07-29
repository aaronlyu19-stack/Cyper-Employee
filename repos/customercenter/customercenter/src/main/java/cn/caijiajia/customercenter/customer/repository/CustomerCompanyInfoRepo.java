package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.base.util.MoreCollectionUtils;
import cn.caijiajia.customercenter.customer.mapper.CustomerCompanyInfoMapper;
import cn.caijiajia.customercenter.customer.po.CustomerCompanyInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 客户名下公司表的数据操作类，主要针对小微企业主
 *
 * @author 林选伟
 * @date 2024/4/23 12:03
 */
@Repository
public class CustomerCompanyInfoRepo extends BaseRepository<CustomerCompanyInfo, CustomerCompanyInfoMapper> {

    /**
     * 根据uid + customerNo（如有）查询公司信息
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @param channel    渠道
     * @return 公司信息
     */
    public List<CustomerCompanyInfo> queryCompanyInfoByUidCustomerNoChannel(String uid, String customerNo, String channel) {
        Condition<CustomerCompanyInfo> condition = createCustomerCompanyInfo(uid);
        condition.and()
                .andEqual(CustomerCompanyInfo::getUid, uid);
        Optional.ofNullable(customerNo).ifPresent(n -> condition.and().andEqual(CustomerCompanyInfo::getCustomerNo, n));
        Optional.ofNullable(channel).ifPresent(c -> condition.and().andEqual(CustomerCompanyInfo::getChannel, c));

        return findAllByCondition(condition);
    }

    /**
     * 根据uid，按照id倒序排序取最后一条数据
     *
     * @param uid 客户uid
     * @return 公司信息
     */
    public CustomerCompanyInfo findOneCompanyByUid(String uid) {
        Condition<CustomerCompanyInfo> condition = createCustomerCompanyInfo(uid);

        Hints<CustomerCompanyInfo> hints = new Hints<>();
        hints.addSort("updated_at", Direction.DESC).limit(1);
        List<CustomerCompanyInfo> allByConditionHints = findAllByConditionHints(condition, hints);
        return MoreCollectionUtils.getFirst(allByConditionHints);
    }

    private Condition<CustomerCompanyInfo> createCustomerCompanyInfo(String uid) {
        Condition<CustomerCompanyInfo> condition = new Condition<>(CustomerCompanyInfo.class);
        condition.and()
                .andEqual(CustomerCompanyInfo::getUid, uid);
        return condition;
    }

    /**
     * 根据uid+信用编码获取公司信息
     *
     * @param uid
     * @param creditCode
     * @return
     */
    public CustomerCompanyInfo findCompanyByUidAndCreditCode(String uid, String creditCode) {
        Condition<CustomerCompanyInfo> condition = new Condition<>(CustomerCompanyInfo.class);
        condition.and()
                .andEqual(CustomerCompanyInfo::getUid, uid)
                .andEqual(CustomerCompanyInfo::getUnifiedSocialCreditCode, creditCode);
        return findOne(condition);
    }
}
