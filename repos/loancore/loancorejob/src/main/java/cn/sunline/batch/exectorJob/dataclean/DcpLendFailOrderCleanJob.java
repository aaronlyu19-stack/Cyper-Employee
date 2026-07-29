package cn.sunline.batch.exectorJob.dataclean;

import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.sunline.cls.own.batch.dataclean.service.impl.DcpLendFailOrderCleanService;
import cn.sunline.cls.own.batch.dataclean.vo.DataCleanExternalData;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * <pre>
 * 还享花放款失败订单历史数据清理
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/5/29
 */
@JobInfo(jobName = "dcpLendFailOrderCleanJob")
public class DcpLendFailOrderCleanJob extends BaseDataCleanJob {
    @Autowired
    private DcpLendFailOrderCleanService dcpLendFailOrderCleanService;

    /**
     * 处理数据清洗过程。此方法会调用数据清洗服务，对传入的数据进行清洗。
     *
     * @param dataCleanExternalData 包含需要清洗的外部数据的实体对象。此参数提供了数据清洗所需的所有外部数据。
     */
    @Override
    protected void processDataClean(DataCleanExternalData dataCleanExternalData) {
        dcpLendFailOrderCleanService.dataClean(dataCleanExternalData);
    }
}
