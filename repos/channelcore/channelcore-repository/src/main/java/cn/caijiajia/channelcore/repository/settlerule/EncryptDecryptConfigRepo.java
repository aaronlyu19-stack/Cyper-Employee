package cn.caijiajia.channelcore.repository.settlerule;

import cn.caijiajia.channelcore.repository.entity.EncryptDecryptConfig;
import cn.caijiajia.channelcore.repository.mapper.EncryptDecryptConfigMapper;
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
public class EncryptDecryptConfigRepo extends BaseRepository<EncryptDecryptConfig, EncryptDecryptConfigMapper> {

    /**
     * 根据用户uid查询用户信息
     *
     * @param channel 小贷用户uid
     * @return 用户信息
     */
    public EncryptDecryptConfig queryByChannelAndType(String channel, String type){
        Condition<EncryptDecryptConfig> condition = new Condition<>(EncryptDecryptConfig.class);
        condition.and().andEqual(EncryptDecryptConfig::getChannel, channel).andEqual(EncryptDecryptConfig::getType, type);
        Hints<EncryptDecryptConfig> hints = new Hints<EncryptDecryptConfig>().addSort("updated_at", Direction.DESC);
        List<EncryptDecryptConfig> allByConditionHints = findAllByConditionHints(condition, hints);
        return CollectionUtils.isEmpty(allByConditionHints) ? null : allByConditionHints.get(0);
    }

}
