package cn.caijiajia.channelcoreapi.processor.lend;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.util.DateUtil;

/**
 * 借款流程基础处理器-异步重试场景
 *
 * @author liuchenglong
 * @date 2025-02-18 16:51
 */
@Component
public abstract class BaseLendSubmitAsyncProcess extends BaseLendSubmitProcess {

    @Autowired
    private LendRecordService lendRecordService;

    @Override
    protected boolean retryOnException(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext, Exception exception) {
        super.loadIfAbsent(lendSubmitContext);
        final LendRecord lendRecord = lendRecordService.getLendRecord(lendSubmitContext.getChannel(), lendSubmitContext.getLendSerial());
        // 最多重试2天
        if (lendRecord != null && LocalDateTime.now().isBefore(DateUtil.plus(lendRecord.getCreatedAt(), 2, ChronoUnit.DAYS))) {
            return true;
        }
        return false;
    }
    
}
