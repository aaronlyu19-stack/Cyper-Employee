package cn.caijiajia.accountingoperation.job.repayreverse;

import cn.caijiajia.accountingoperation.bo.reserverepay.OfflineReserveRepayQueryBo;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineReserveQueryService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineReserveRepayHandleService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.sunline.cls.param.enums.ReserveStatus;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * <pre>
 * 同步核心预约信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/29
 */
@Slf4j
@JobInfo(jobName = "syncOfflineReserveRepayInfoJob")
public class SyncOfflineReserveRepayInfoJob extends BaseJob<OfflineReserveRepayQueryResp.ReserveRepayDetail> {

    @Autowired
    private OfflineReserveQueryService offlineReserveQueryService;
    @Autowired
    private OfflineReserveRepayHandleService offlineReserveRepayHandleService;

    @Override
    protected List<OfflineReserveRepayQueryResp.ReserveRepayDetail> queryNeedHandleData(Integer shardingTotal, Integer shardingItem, int limit) {
        OfflineReserveRepayQueryBo offlineReserveRepayQueryBo = OfflineReserveRepayQueryBo.builder()
                .reserveStatus(Lists.newArrayList(ReserveStatus.INIT.name()))
                .reserveStartDate(DateUtil.getStartOfToday())
                .reserveEndDate(DateUtil.getEndOfToday())
                .pageSize(limit)
                .build();
        return offlineReserveQueryService.queryReserveRepay(offlineReserveRepayQueryBo);
    }

    @Override
    protected String distributedLockKey(OfflineReserveRepayQueryResp.ReserveRepayDetail bo) {
        return "AO:OR:syncOfflineReserveRepayInfo:" + bo.getReserveNo();
    }

    @Override
    protected void process(OfflineReserveRepayQueryResp.ReserveRepayDetail bo) {
        offlineReserveRepayHandleService.syncOfflineReserveRepayInfo(bo, Constants.INNER_INVOKE);
    }

}
