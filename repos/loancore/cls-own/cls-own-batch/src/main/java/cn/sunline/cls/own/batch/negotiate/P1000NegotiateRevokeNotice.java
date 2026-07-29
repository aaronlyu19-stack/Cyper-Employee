package cn.sunline.cls.own.batch.negotiate;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.NegotiateInfo;
import cn.sunline.cls.base.facility.manager.NegotiateManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * 协商还款撤销通知
 *
 * @author mast
 */
public class P1000NegotiateRevokeNotice implements ItemProcessor<LineItem<NegotiateInfo>, LineItem<NegotiateInfo>> {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private NegotiateManager negotiateManager;

    @Override
    public LineItem<NegotiateInfo> process(LineItem<NegotiateInfo> line) throws Exception {
        NegotiateInfo info = line.getLineObject();
        final String billNo = info.getBillNo();
        try {
            negotiateManager.handleNegotiateNotice(info.getLoanNegotiateFlow());
        } catch (Exception e) {
            logger.error("协商还款撤销通知异常, 订单{}", billNo, e);
            throw e;
        }
        return line;
    }

}
