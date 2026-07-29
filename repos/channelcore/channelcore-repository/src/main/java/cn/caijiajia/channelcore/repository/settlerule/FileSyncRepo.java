package cn.caijiajia.channelcore.repository.settlerule;

import cn.caijiajia.channelcore.repository.JobCommonBo;
import cn.caijiajia.channelcore.repository.entity.FileSyncRequest;
import cn.caijiajia.channelcore.repository.mapper.FileSyncRequestMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * 功能描述：授信记录操作类
 *
 * @author xiayu
 * @date 2024/8/12 17:31
 */
@Repository
public class FileSyncRepo extends BaseRepository<FileSyncRequest, FileSyncRequestMapper> {

    /**
     * 根据业务流水号查询数据
     * @param serial serial
     * @param status status
     * @param channel channel
     * @return FileSyncRequest
     */
    public FileSyncRequest findBySerial(String serial, List<String> status, String channel) {
        Condition<FileSyncRequest> condition = new Condition<>(FileSyncRequest.class);
        condition.and().andEqual(FileSyncRequest::getBizSerial, serial);
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(FileSyncRequest::getChannel, channel);
        }
        if (!CollectionUtils.isEmpty(status)) {
            condition.and().andIn(FileSyncRequest::getStatus, status);
        }
        return findOne(condition);
    }

    /**
     * 查询需要处理的数据
     * @param jobCommonBo jobCommonBo
     * @return List<FileSyncRequest>
     */
    public List<FileSyncRequest> queryHandleData(JobCommonBo jobCommonBo) {
        return super.baseMapper.queryHandleData(jobCommonBo);
    }


    /**
     * 更新状态
     *
     * @param id
     * @param serial       serial
     * @param channel      channel
     * @param sourceStatus sourceStatus
     * @param status       status
     */
    public void updateBySerial(Long id, String serial, String channel, String sourceStatus, String status) {
        Condition<FileSyncRequest> condition = new Condition<>(FileSyncRequest.class);
        if (StringUtils.isNotBlank(serial)) {
            condition.and().andEqual(FileSyncRequest::getBizSerial, serial);
        }
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(FileSyncRequest::getChannel, channel);
        }
        if (StringUtils.isNotBlank(sourceStatus)) {
            condition.and().andEqual(FileSyncRequest::getStatus, sourceStatus);
        }

        if (id != null) {
            condition.and().andEqual(FileSyncRequest::getId, id);
        }
        FileSyncRequest fileSyncRequest = new FileSyncRequest();
        fileSyncRequest.setStatus(status);
        update(fileSyncRequest, condition);
    }


    /**
     * 更新状态执行次数加1
     *
     * @param id
     * @param serial       serial
     * @param channel      channel
     * @param sourceStatus sourceStatus
     * @param status       status
     */
    public void updateStatusAndRetryCount(Long id, String serial, String channel, String sourceStatus, String status) {
        super.baseMapper.updateStatusAndRetryCount(id, serial, channel, sourceStatus, status);
    }
}
