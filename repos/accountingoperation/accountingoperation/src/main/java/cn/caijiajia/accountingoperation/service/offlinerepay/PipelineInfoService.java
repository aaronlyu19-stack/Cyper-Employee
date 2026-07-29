package cn.caijiajia.accountingoperation.service.offlinerepay;

import cn.caijiajia.accountingoperation.domain.PipelineProcessInfo;
import cn.caijiajia.accountingoperation.domain.PipelineProcessInfoExample;
import cn.caijiajia.accountingoperation.domain.PipelineTaskInfo;
import cn.caijiajia.accountingoperation.domain.PipelineTaskInfoExample;
import cn.caijiajia.accountingoperation.mapper.PipelineProcessInfoMapper;
import cn.caijiajia.accountingoperation.mapper.PipelineTaskInfoMapper;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Date 2019/5/5
 * @Time 下午1:59
 * @Author LiLongsheng
 */
@Repository
public class PipelineInfoService {

    @Autowired
    private PipelineTaskInfoMapper pipelineTaskInfoMapper;

    @Autowired
    private PipelineProcessInfoMapper pipelineProcessInfoMapper;

    public void updateOverdueTask(String workOrderNo) {
        final PipelineProcessInfoExample pipelineProcessInfoExample = new PipelineProcessInfoExample();
        pipelineProcessInfoExample.createCriteria().andTaskSerialEqualTo(workOrderNo).andExecStatusEqualTo(PipelineExecStatus.PAUSED.name());
        PipelineProcessInfo pipelineProcessInfo = new PipelineProcessInfo();
        pipelineProcessInfo.setExecStatus(PipelineExecStatus.DONE.name());
        pipelineProcessInfoMapper.updateByExampleSelective(pipelineProcessInfo, pipelineProcessInfoExample);

        final PipelineTaskInfoExample pipelineTaskInfoExample = new PipelineTaskInfoExample();
        pipelineTaskInfoExample.createCriteria().andSerialEqualTo(workOrderNo).andExecStatusEqualTo(PipelineExecStatus.PAUSED.name());
        PipelineTaskInfo pipelineTaskInfo = new PipelineTaskInfo();
        pipelineTaskInfo.setExecStatus(PipelineExecStatus.DONE.name());
        pipelineTaskInfoMapper.updateByExampleSelective(pipelineTaskInfo, pipelineTaskInfoExample);

    }

    public Boolean selectRecordEmptyBySerial(String workOrderNo) {
        final PipelineTaskInfoExample example = new PipelineTaskInfoExample();
        example.createCriteria().andSerialEqualTo(workOrderNo);
        List<PipelineTaskInfo> pipelineTaskInfos = pipelineTaskInfoMapper.selectByExample(example);
        return CollectionUtils.isEmpty(pipelineTaskInfos);
    }

    @Deprecated
    public Boolean isDoneFoticRepayWorkOrderProcess(String workOrderNo) {
        PipelineProcessInfoExample example = new PipelineProcessInfoExample();
        example.createCriteria().andTaskSerialEqualTo(workOrderNo).andNameEqualTo("DefaultOfflineIncomeProcess");
        List<PipelineProcessInfo> pipelineProcessInfos = pipelineProcessInfoMapper.selectByExample(example);
        return !CollectionUtils.isEmpty(pipelineProcessInfos);
    }
}
