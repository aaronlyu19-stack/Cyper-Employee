package cn.sunline.cls.own.batch.negotiate;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.NegotiateInfo;
import cn.sunline.common.KC;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 协商还款撤销处理
 *
 * @author mast
 */
public class P1000NegotiateRevoke implements ItemProcessor<LineItem<NegotiateInfo>, LineItem<NegotiateInfo>> {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private NegotiateRevokeService negotiateRevokeService;

    @Override
    public LineItem<NegotiateInfo> process(LineItem<NegotiateInfo> line) throws Exception {
        NegotiateInfo info = line.getLineObject();
        final String billNo = info.getBillNo();
        final Date processDate = info.getProcessDate();
        if (!ObjectUtils.allNotNull(info.getLoanNegotiateFlow())
                || CollectionUtils.isEmpty(info.getTermNegotiateList())) {
            logger.info("P1000NegotiateRevoke process skip by null with billNo {} and processDate {}", billNo, processDate);
            return line;
        }

        final String processDateFormat = KC.date.format(info.getProcessDate(), KC.datetimePattern.DATE);
        logger.info("订单 {} 协商还款撤销 撤销时间{}}", billNo, processDateFormat);
        try {
            negotiateRevokeService.handleRevoke(info);
        } catch (Exception e) {
            logger.error("协商还款撤销作业异常, 订单{}", billNo, e);
            throw e;
        }
        return line;
    }

}
