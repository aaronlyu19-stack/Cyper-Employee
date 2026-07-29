package cn.caijiajia.channelcore.repository.settlerule;

import cn.caijiajia.channelcore.repository.entity.FileLog;
import cn.caijiajia.channelcore.repository.mapper.BusFileLogMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

/**
 * 功能描述：授信记录操作类
 *
 * @author xiayu
 * @date 2024/8/12 17:31
 */
@Repository
public class FileLogRepo extends BaseRepository<FileLog, BusFileLogMapper> {

    /**
     * 根据用户uid查询用户信息
     * @param uid 小贷用户uid
     * @return 用户信息
     */
    public FileLog findOneByUid(String uid){
        Condition<FileLog> condition = new Condition<>(FileLog.class);
        condition.and().andEqual(FileLog::getUid, uid);
        return findOne(condition);
    }

}
