package cn.caijiajia.channelcore.components.bizflow.lend.submit;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.lend.LendContext;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 功能描述：同步结果到数禾
 * @author 夏宇
 * @date 2024/8/14 13:38
 */
@Service
@Slf4j
public class SyncDeductResultToSHProcess extends BaseProcess<LendContext> {

    @Override
    public String getName() {
        return "同步结果到数禾";
    }

    /**
     * 借款协议处理
     * @param processContext 流程上下文
     * @param context   提审数据上下文
     * @return 处理结果，如果处理成功流程继续执行，失败会hold住
     */
    @Override
    public ProcessResult process(ProcessContext<LendContext> processContext, LendContext context) {
       log.info("开始同步借款结果到数禾");
       return createSuccessProcessResult();
    }

    @Override
    protected boolean retryOnException(ProcessContext<LendContext> processContext, LendContext bizData, CjjServerException exception) {
        return true;
    }

}
