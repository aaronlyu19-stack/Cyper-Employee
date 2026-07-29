package cn.caijiajia.accountingoperation.bizflow.offlinerepay;

import cn.caijiajia.accountingoperation.base.BaseUnitTest;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.bo.reserverepay.OfflineReserveProcessQueryBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineReserveQueryService;
import cn.sunline.cls.param.enums.ReserveStatus;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @description: 线下还款-销账节点
 * @author: xiajiyun
 * @createDate: 2021-07-06 8:23 下午
 */
@Ignore
public class ChargeOffProcessTest extends BaseUnitTest {

    @Autowired
    private OfflineRepayChargeOffProcess chargeOffProcess;

    @Autowired
    private OfflineReserveQueryService offlineReserveQueryService;

    @Test
    @Ignore
    public void process() {
        // 查询同步成功状态的流程信息
        OfflineReserveProcessQueryBo queryBo = OfflineReserveProcessQueryBo.builder()
                .reserveStatus(ReserveStatus.SUCCESS.name())
                .shardingTotal(2)
                .shardingItem(1)
                .limit(10)
                .build();
        List<OfflineRepayReserveProcess> offlineRepayReserveProcesses = offlineReserveQueryService.queryNeedHandleData(queryBo);

        OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail = new OfflineReserveRepayQueryResp.ReserveRepayDetail();
        reserveRepayDetail.setReserveNo("HKYY2021070200001");
        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = new OfflineRepayReserveInfoItem();
        offlineRepayReserveInfoItem.setRepayAmount(200);
        reserveRepayDetail.setOfflineRepayReserveInfoItem(offlineRepayReserveInfoItem);
        reserveRepayDetail.setOfflineRepayReserveDetailItems(Lists.newArrayList());

        OfflineRepayReserveContext context = new OfflineRepayReserveContext(offlineRepayReserveProcesses.get(0),
                reserveRepayDetail);
        chargeOffProcess.process(null, context);
    }

}
