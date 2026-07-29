package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.domain.BatchJobStatus;
import cn.caijiajia.fundcore.domain.BatchJobStatusExample;
import cn.caijiajia.fundcore.domain.BatchJobStatusKey;
import cn.caijiajia.fundcore.mapper.BatchJobStatusMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2021-10-31.
 */
@Service
public class BatchJobStatusService extends BaseDbService {

    @Autowired
    private BatchJobStatusMapper batchJobStatusMapper;


    public BatchJobStatus selectLastOneByPrimaryKey(BatchJobStatusKey key) {
        return batchJobStatusMapper.selectLastOneByPrimaryKey(key);
    }

    public List<BatchJobStatus> selectBatchLogByTypeAndStatusAndDate(String typeSyncStagePlan, Date date, String jobStatus, String orderBy) {
        BatchJobStatusExample batchJobStatusExample = new BatchJobStatusExample();
        initBatchJobStatusExampleCriteria().apply(batchJobStatusExample).andJobTypeEqualTo(typeSyncStagePlan).andDateEqualTo(date)
                .andStatusEqualTo(jobStatus);
        batchJobStatusExample.setOrderByClause(orderBy);
        return batchJobStatusMapper.selectByExample(batchJobStatusExample);
    }

    public void deleteByPrimaryKey(BatchJobStatusKey key) {
        batchJobStatusMapper.deleteByPrimaryKey(key);
    }

    public void updateByPrimaryKeySelective(BatchJobStatus batchJobStatus) {
        batchJobStatusMapper.updateByPrimaryKeySelective(batchJobStatus);
    }

    public BatchJobStatus selectByPrimaryKey(BatchJobStatusKey key) {
        return batchJobStatusMapper.selectByPrimaryKey(key);
    }

    public void insertSelective(BatchJobStatus batchJobStatus) {
        batchJobStatusMapper.insertSelective(batchJobStatus);
    }
}
