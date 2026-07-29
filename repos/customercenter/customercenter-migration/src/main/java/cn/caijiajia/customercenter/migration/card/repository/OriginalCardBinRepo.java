package cn.caijiajia.customercenter.migration.card.repository;

import cn.caijiajia.customercenter.migration.card.mapper.OriginalCardBinMapper;
import cn.caijiajia.customercenter.migration.card.po.OriginalCardBin;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

/**
 * @author 黄昊
 * @date 2024/6/24 5:36 PM
 */
@Repository
public class OriginalCardBinRepo extends BaseRepository<OriginalCardBin, OriginalCardBinMapper> {

    /**
     * 根据cardBin和长度查询cardBin信息
     *
     * @param cardBin 卡bin
     * @param length  卡长度
     * @return cardbin
     */
    public OriginalCardBin getCardBin(String cardBin, int length) {
        Condition<OriginalCardBin> condition = new Condition<>(OriginalCardBin.class);
        condition.and().andEqual(OriginalCardBin::getCardBin, cardBin).andEqual(OriginalCardBin::getLength, length);
        return this.baseMapper.findOne(condition);
    }
}
