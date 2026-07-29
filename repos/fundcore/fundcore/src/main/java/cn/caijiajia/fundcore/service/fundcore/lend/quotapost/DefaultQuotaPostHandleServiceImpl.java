package cn.caijiajia.fundcore.service.fundcore.lend.quotapost;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author 胡彪
 * @date 2020-03-19
 */
@Service
@Slf4j
public class DefaultQuotaPostHandleServiceImpl implements QuotaPostHandleService {

    @Override
    public ProcessResult handle(LendTransBo bo) {
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }
}
