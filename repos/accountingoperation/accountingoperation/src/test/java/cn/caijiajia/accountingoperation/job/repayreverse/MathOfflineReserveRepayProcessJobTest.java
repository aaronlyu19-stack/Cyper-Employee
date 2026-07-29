package cn.caijiajia.accountingoperation.job.repayreverse;
import cn.caijiajia.accountingoperation.base.BaseUnitTest;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.integration.OfflineReserveRepayClientProxy;
import cn.caijiajia.accountingoperation.service.repayreserve.MatchOfflineReserveRepayInfoService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;


import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doReturn;

/**
 * @description: math-job
 * @author: xiajiyun
 * @createDate: 2021-07-03 3:21 下午
 */
@Ignore
public class MathOfflineReserveRepayProcessJobTest extends BaseUnitTest {

    @Autowired
    private MatchOfflineReserveRepayInfoJob matchOfflineReserveRepayInfoJob;

    @Mock
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;

    @Autowired
    private MatchOfflineReserveRepayInfoService matchOfflineReserveRepayInfoService;

    private void mock(){
        OfflineReserveRepayQueryResp.ReserveRepayDetail offlineRepayReserveInfoItem = new OfflineReserveRepayQueryResp.ReserveRepayDetail();
        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem1 = new OfflineRepayReserveInfoItem();
        offlineRepayReserveInfoItem.setReserveNo("HKYY2021070200001");
        offlineRepayReserveInfoItem.setOfflineRepayReserveInfoItem(offlineRepayReserveInfoItem1);
        offlineRepayReserveInfoItem.setOfflineRepayReserveDetailItems(Lists.newArrayList());


        offlineRepayReserveInfoItem1.setUid("1111");
        offlineRepayReserveInfoItem1.setName("222");
        offlineRepayReserveInfoItem1.setMobile("333");
        offlineRepayReserveInfoItem1.setReserveNo("HKYY2021070200001");
        offlineRepayReserveInfoItem1.setReserveChannel("444");
        offlineRepayReserveInfoItem1.setReserveDate(DateUtil.convert2Date("2021-07-05 13:00:00", DateUtil.PATTERN_ALL));
        offlineRepayReserveInfoItem1.setReserveStatus("SYNC");
        offlineRepayReserveInfoItem1.setAmount(100);
        offlineRepayReserveInfoItem1.setRepayAmount(100);
        doReturn(offlineRepayReserveInfoItem).when(offlineReserveRepayClientProxy).queryOfflineRepayReserveInfo(any(String.class));
        doReturn(null).when(offlineReserveRepayClientProxy).saveOfflineRepayReserveInfo(any(), any());
        matchOfflineReserveRepayInfoService.setOfflineReserveRepayClientProxy(offlineReserveRepayClientProxy);
    }

    @Ignore
    @Test
    public void process(){
        mock();
        Integer shardingTotal = 2;
        Integer shardingItem = 0;
        int limit = 10;
        List<OfflineRepayReserveProcess> offlineRepayReserveProcesses = matchOfflineReserveRepayInfoJob.queryNeedHandleData(shardingTotal, shardingItem, limit);
        offlineRepayReserveProcesses.forEach(offlineRepayReserveProcess -> {
            matchOfflineReserveRepayInfoJob.process(offlineRepayReserveProcess);
        });

    }

    @Ignore
    @Test
    public void sendFailSms(){
        OfflineRepayReserveProcess reserveProcess = new OfflineRepayReserveProcess();
        reserveProcess.setId(76L);
        reserveProcess.setUid("a7e1c959-01f9-49cf-b27e-ec10465a22f3");
        reserveProcess.setReserveNo("HKYY2021071300ccc");
        reserveProcess.setReserveStatus(ReserveStatusEnum.INVALID.name());
        matchOfflineReserveRepayInfoService.sendFailSms(reserveProcess, null, ReserveStatusEnum.INVALID);
    }

}
