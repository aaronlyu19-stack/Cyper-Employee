package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.repository.mapper.FileRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.FileRecord;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <pre>
 * 文件存储
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Repository
public class FileRecordRepository extends BaseRepository {

    @Autowired
    private FileRecordMapper fileRecordMapper;

    /**
     * 保存文件记录
     *
     * @param fileRecord 文件记录
     */
    public void save(FileRecord fileRecord) {
        super.apply(() -> {
            fileRecord.setCreatedAt(LocalDateTime.now());
            fileRecord.setUpdatedAt(LocalDateTime.now());
            final int i = fileRecordMapper.save(fileRecord);
            ValidateUtil.checkArgument(i == 1, "保存文件记录失败");
        });
    }

    /**
     * 根据渠道和请求流水查询文件记录
     *
     * @param channel       渠道
     * @param requestSerial 渠道请求流水号
     * @return 文件记录
     */
    public List<FileRecord> findByChannelAndRequestSerial(String channel, String requestSerial) {
        return super.apply(() -> {
            Condition<FileRecord> condition = new Condition<>(FileRecord.class);
            condition.and()
                    .andEqual(FileRecord::getChannel, channel)
                    .andEqual(FileRecord::getRequestSerial, requestSerial)
            ;
            return fileRecordMapper.findAllByConditionHints(condition, new Hints<FileRecord>().addSort(FileRecord::getUpdatedAt, Direction.DESC));
        });
    }

    /**
     * 根据渠道和请求流水查询文件记录
     *
     * @param channel       渠道
     * @param requestSerial 渠道请求流水号
     * @return 文件记录
     */
    public List<FileRecord> findByChannelAndRequestSerialWithoutNull(String channel, String requestSerial) {
        return super.apply(() -> {
            final List<FileRecord> fileRecordList = this.findByChannelAndRequestSerial(channel, requestSerial);
            ValidateUtil.checkArgument(CollectionUtils.isNotEmpty(fileRecordList), "文件记录不能为空");
            return fileRecordList;
        });
    }

}
