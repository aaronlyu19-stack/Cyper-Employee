package cn.sunline.cls.own.batch.negotiate;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.NegotiateInfo;
import cn.sunline.cls.own.batch.common.BatchConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ChunkListener;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.item.Chunk;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 协商还款逾期撤销任务处理重试
 * @author wangtaotao
 */
public class NegotiateRevokeChunkListener implements ChunkListener {

    private Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private NegotiateRevokeService negotiateRevokeService;

    @Override
    public void beforeChunk(ChunkContext context) {
        Chunk inputs = (Chunk) context.getAttribute(BatchConstants.INPUTS_KEY);
        Object exception = context.getAttribute(BatchConstants.ROLLBACK_EXCEPTION);
        if (inputs == null || !(exception instanceof Throwable)) {
            return;
        }
        List<LineItem> items = inputs.getItems();
        for (LineItem<NegotiateInfo> item : items) {
            //处理异常重试的场景
            NegotiateInfo lineObject = item.getLineObject();
            final String billNo = lineObject.getBillNo();
            NegotiateInfo negotiateDailyInfo = negotiateRevokeService.loadItemByKey(billNo);
            logger.info("negotiateRevokeChunkListener inputIds={}", billNo);
            item.setLineObject(negotiateDailyInfo);
        }
    }

    @Override
    public void afterChunk(ChunkContext context) {

    }

    @Override
    public void afterChunkError(ChunkContext context) {

    }
}
