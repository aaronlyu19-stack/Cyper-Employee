package cn.caijiajia.channelcore.repository.settlerule;


import cn.caijiajia.channelcore.repository.entity.BindCard;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.channelcore.repository.mapper.BusBindCardMapper;
import cn.caijiajia.channelcore.repository.mapper.BusUserInfoMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * 功能描述：绑卡仓储
 *
 * @author xiayu
 * @date 2024/8/12 17:31
 */
@Repository
public class BindCardRepo extends BaseRepository<BindCard, BusBindCardMapper> {

    /**
     * 根据用户uid查询用户信息
     *
     * @param uid 小贷用户uid
     * @return 用户信息
     */
    public BindCard findByUidAndCardNo(String channel, String uid, String cardNo){
        Condition<BindCard> condition = new Condition<>(BindCard.class);
        condition.and().andEqual(BindCard::getChannel, channel).andEqual(BindCard::getUid, uid).andEqual(BindCard::getBankCardNo, cardNo);
        Hints<BindCard> hints = new Hints<BindCard>().addSort("updated_at", Direction.DESC);
        List<BindCard> allByConditionHints = findAllByConditionHints(condition, hints);
        return CollectionUtils.isEmpty(allByConditionHints) ? null : allByConditionHints.get(0);
    }

    public BindCard findOne(String channel, String openId, String cardNo) {
        Condition<BindCard> condition = new Condition<>(BindCard.class);
        condition.and().andEqual(BindCard::getChannel, channel).andEqual(BindCard::getCuid, openId).andEqual(BindCard::getBankCardNo, cardNo);
        Hints<BindCard> hints = new Hints<BindCard>().addSort("updated_at", Direction.DESC);
        List<BindCard> allByConditionHints = findAllByConditionHints(condition, hints);
        return CollectionUtils.isEmpty(allByConditionHints) ? null : allByConditionHints.get(0);
    }
}
