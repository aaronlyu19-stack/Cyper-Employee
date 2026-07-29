package cn.caijiajia.channelcoreapi.repository;


import cn.caijiajia.channelcoreapi.api.job.JobCommonBo;
import cn.caijiajia.channelcoreapi.repository.mapper.FileSyncRequestMapper;
import cn.caijiajia.channelcoreapi.repository.po.FileSyncRequest;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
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
public class FileSyncRepo extends BaseRepository {
    @Autowired
    private FileSyncRequestMapper fileRecordMapper;
    /**
     * 根据业务流水号查询数据
     * @param serial serial
     * @param status status
     * @param channel channel
     * @return FileSyncRequest
     */
    public FileSyncRequest findBySerial(String serial, List<String> status, String channel) {


        return super.apply(() -> {
            Condition<FileSyncRequest> condition = new Condition<>(FileSyncRequest.class);
            condition.and().andEqual(FileSyncRequest::getBizSerial, serial);
            if (StringUtils.isNotBlank(channel)) {
                condition.and().andEqual(FileSyncRequest::getChannel, channel);
            }
            if (!CollectionUtils.isEmpty(status)) {
                condition.and().andIn(FileSyncRequest::getStatus, status);
            }
            return fileRecordMapper.findOne(condition);
        });
    }

    /**
     * 查询需要处理的数据
     * @param jobCommonBo jobCommonBo
     * @return List<FileSyncRequest>
     */
    public List<FileSyncRequest> queryHandleData(JobCommonBo jobCommonBo) {
        return super.apply(() -> fileRecordMapper.queryHandleData(jobCommonBo));

    }


    /**
     * 更新状态
     * @param serial serial
     * @param channel channel
     * @param sourceStatus sourceStatus
     * @param status status
     *
     */
    public int updateBySerial(String serial, String channel, String sourceStatus, String status) {
        return super.apply(() -> {
            Condition<FileSyncRequest> condition = new Condition<>(FileSyncRequest.class);
            if (StringUtils.isNotBlank(serial)) {
                condition.and().andEqual(FileSyncRequest::getSerial, serial);
            }
            if (StringUtils.isNotBlank(channel)) {
                condition.and().andEqual(FileSyncRequest::getChannel, channel);
            }
            if (StringUtils.isNotBlank(sourceStatus)) {
                condition.and().andEqual(FileSyncRequest::getStatus, sourceStatus);
            }

            FileSyncRequest fileSyncRequest = new FileSyncRequest();
            fileSyncRequest.setStatus(status);
            return fileRecordMapper.update(fileSyncRequest, condition);
        });
    }

    /**
     *
     * 更新状态执行次数加1
     * @param serial serial
     * @param channel channel
     * @param sourceStatus sourceStatus
     * @param status status
     */
    public void updateStatusAndRetryCount(String serial, String channel, String sourceStatus, String status) {
        super.apply(() -> {
            fileRecordMapper.updateStatusAndRetryCount(serial, channel, sourceStatus, status);
        });

    }

    /**
     * 保存数据
     * @param fileSyncRequest fileSyncRequest
     */
    public void save(FileSyncRequest fileSyncRequest) {
        super.apply(() -> {
            fileRecordMapper.save(fileSyncRequest);
        });
    }
}
