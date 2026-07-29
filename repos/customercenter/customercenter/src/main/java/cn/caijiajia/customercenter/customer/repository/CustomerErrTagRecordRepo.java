package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.enums.ErrTagFixStatusEnum;
import cn.caijiajia.customercenter.customer.mapper.CustomerErrTagRecordMapper;
import cn.caijiajia.customercenter.customer.po.CustomerErrTagRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 异常标签记录持久化操作层
 *
 * @author 付晓飞
 * @date 2025/4/8 15:08
 */
@Repository
public class CustomerErrTagRecordRepo extends BaseRepository<CustomerErrTagRecord, CustomerErrTagRecordMapper> {

    private static final List<String> NOT_ERROR_TAG_STATUS = Arrays.asList(ErrTagFixStatusEnum.SUC.name(), ErrTagFixStatusEnum.INVALID.name());

    /**
     * 根据客户id查询异常标签记录(未修复成功的)
     *
     * @param uid 客户id
     * @return {@link List<CustomerErrTagRecord>}
     */
    public List<CustomerErrTagRecord> findByUid(String uid) {
        Condition<CustomerErrTagRecord> condition = new Condition<>(CustomerErrTagRecord.class);
        condition.and().andEqual(CustomerErrTagRecord::getUid, uid);
        condition.and().andNotIn(CustomerErrTagRecord::getFixStatus, NOT_ERROR_TAG_STATUS);
        return findAllByCondition(condition);
    }

    /**
     * 批量设置标签无效
     *
     * @param uid 客户id
     * @param tags 标签
     * @return int 影响行数
     */
    public int invalidTag(String uid, List<String> tags) {
        Condition<CustomerErrTagRecord> condition = new Condition<>(CustomerErrTagRecord.class);
        condition.and().andEqual(CustomerErrTagRecord::getUid, uid);
        condition.and().andNotIn(CustomerErrTagRecord::getFixStatus, NOT_ERROR_TAG_STATUS);
        if (tags != null && !tags.isEmpty()) {
            condition.and().andIn(CustomerErrTagRecord::getTag, tags);
        }
        CustomerErrTagRecord tagRecord = new CustomerErrTagRecord();
        tagRecord.setFixStatus(ErrTagFixStatusEnum.INVALID.name());
        tagRecord.setUpdatedAt(new Date());
        return updateByHints(tagRecord, condition, new Hints<CustomerErrTagRecord>().ignoreNullValue(true));
    }

}
