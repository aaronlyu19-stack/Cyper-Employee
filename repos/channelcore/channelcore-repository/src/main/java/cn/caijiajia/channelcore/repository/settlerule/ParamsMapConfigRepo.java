package cn.caijiajia.channelcore.repository.settlerule;


import cn.caijiajia.channelcore.repository.entity.ParamsMapConfig;
import cn.caijiajia.channelcore.repository.entity.TradeBatchFile;
import cn.caijiajia.channelcore.repository.mapper.ParamsMapConfigMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 参数映射记录
 * @author xiayu
 */
@Repository
public class ParamsMapConfigRepo extends BaseRepository<ParamsMapConfig, ParamsMapConfigMapper> {

    public List<ParamsMapConfig> queryByChannelAndInterfaceCodeAndParamType(String channel, String interfaceCode, String paramType) {
        Condition<ParamsMapConfig> condition = new Condition<>(ParamsMapConfig.class);
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(ParamsMapConfig::getChannel, channel);
        }
        if (StringUtils.isNotBlank(interfaceCode)) {
            condition.and().andEqual(ParamsMapConfig::getInterfaceCode, interfaceCode);
        }
        if (StringUtils.isNotBlank(paramType)) {
            condition.and().andEqual(ParamsMapConfig::getParamType, paramType);
        }

        return findAllByCondition(condition);
    }
}
