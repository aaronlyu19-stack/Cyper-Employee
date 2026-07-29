package cn.caijiajia.channelcore.repository.settlerule;


import cn.caijiajia.channelcore.repository.entity.ReconFileConfig;
import cn.caijiajia.channelcore.repository.mapper.ReconFileConfigMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

/**
 * 文件记录
 * @author xiayu
 */
@Repository
public class ReconFileConfigRepo extends BaseRepository<ReconFileConfig, ReconFileConfigMapper> {

    public ReconFileConfig queryByChannelAndFileType(String channel, String fileType) {
        Condition<ReconFileConfig> condition = new Condition<>(ReconFileConfig.class);
        condition.and().andEqual(ReconFileConfig::getChannel, channel).andEqual(ReconFileConfig::getFileType, fileType);
        return findOne(condition);

    }

}
