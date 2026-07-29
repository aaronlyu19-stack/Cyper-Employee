package cn.caijiajia.customercenter.migration.paymentengine.repository;

import cn.caijiajia.customercenter.migration.paymentengine.mapper.CardFeatureMapper;
import cn.caijiajia.customercenter.migration.paymentengine.po.CardFeature;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author 黄昊
 * @date 2024/6/27 9:47 AM
 */
@Repository
public class CardFeatureRepo extends BaseRepository<CardFeature, CardFeatureMapper> {

    public List<CardFeature> findData(Long minId, Long maxId) {
        Condition<CardFeature> condition = new Condition<>(CardFeature.class);
        condition.and().andBetween(CardFeature::getId, minId, maxId);
        return this.baseMapper.findAllByCondition(condition);
    }
}
