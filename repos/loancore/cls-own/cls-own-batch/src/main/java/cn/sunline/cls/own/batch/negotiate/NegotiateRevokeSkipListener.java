package cn.sunline.cls.own.batch.negotiate;

import cn.sunline.batch.listener.BatchSkipListener;
import cn.sunline.batch.listener.DefaultBatchSkipListener;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.NegotiateInfo;
import com.google.common.collect.Maps;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

/**
 * 协商还款逾期撤销任务跳过监控
 *
 * @author wangtaotao
 */
public class NegotiateRevokeSkipListener extends DefaultBatchSkipListener {

    private Logger logger = LoggerFactory.getLogger(BatchSkipListener.class);

    @Override
    public Map<String, String> achieveHandMethod(Object item, Throwable t) {
        Map<String, String> map = Maps.newHashMap();
        try {
            LineItem<NegotiateInfo> line = (LineItem<NegotiateInfo>) item;
            if (line == null) {
                logger.info("数据是空的");
                return map;
            }
            NegotiateInfo info = line.getLineObject();
            logger.info("协商还款逾期撤销过程异常数据{}", info.getBillNo());
        } catch (Exception e) {
            logger.error("协商还款逾期撤销skip处理异常{}", e.getMessage());
            logger.error("msg", e);
        }
        return map;
    }
}
