package cn.caijiajia.fundcore.service.pipeline.v2.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.redis.client.DistributedLock;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 文件异步处理业务流
 *
 * @Author wangjingyuan
 * @Date 2020/5/19 11:13 上午
 * @Version 1.0
 **/
@Slf4j
@Service
public class FileAsyncFlowProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    private DistributedLock distributedLock;

    private static final String DISTRIBUTE_LOCK_KEY = "fundcore:sync:%s";

    /**
     * 异步业务流
     */
    private static final String FUNDCORE_FILE_COLLECT_TRANSFER = "fundcore_file_collect_transfer";

    /**
     * 创建异步业务流
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            String bank = lendTransBo.getBank();
            String flowKey = FUNDCORE_FILE_COLLECT_TRANSFER;
            // 拷贝原bo
            LendTransBo newLendTransBo = (LendTransBo) BeanUtils.cloneBean(lendTransBo);
            // 设置新的业务流标识
            newLendTransBo.setFlowSerial(bank + lendTransBo.getBizSupport().name() + newLendTransBo.getBizSerial());
            String distributeLockKey = String.format(DISTRIBUTE_LOCK_KEY, newLendTransBo.getStageOrderNo());
            boolean isLocked = distributedLock.tryLock(distributeLockKey, 2, 30);
            if (isLocked) {
                BfFlowInfoExample example = new BfFlowInfoExample();
                example.createCriteria().andBizSerialEqualTo(newLendTransBo.getFlowSerial()).andBizKeyEqualTo(flowKey);
                int curNm = bfFlowInfoMapper.countByExample(example);
                if (curNm == 0) {
                    bizFlowFactory.runBizFlow(bank, flowKey, newLendTransBo.getFlowSerial(), Maps.newHashMap(), newLendTransBo);
                }
                distributedLock.unlock(distributeLockKey);
            }
            return next();
        } catch (Exception e) {
            log.warn("创建异步文件流失败", e);
            return pause("创建异步文件流失败");
        }
    }
}
