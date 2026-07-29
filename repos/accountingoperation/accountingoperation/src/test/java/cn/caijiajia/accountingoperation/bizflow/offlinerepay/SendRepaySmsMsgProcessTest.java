package cn.caijiajia.accountingoperation.bizflow.offlinerepay;

import cn.caijiajia.accountingoperation.base.BaseUnitTest;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.bo.reserverepay.OfflineReserveProcessQueryBo;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineReserveQueryService;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @description: 线下还款-发送还款短信-节点
 * @author: xiajiyun
 * @createDate: 2021-07-06 1:49 下午
 */
@Ignore
public class SendRepaySmsMsgProcessTest extends BaseUnitTest {

    @Autowired
    private OfflineRepaySmsMsgProcess sendRepaySmsMsgProcess;

    @Autowired
    private OfflineReserveQueryService offlineReserveQueryService;


    @Test
//    @Ignore
    public void process(){
        // 查询
        List<String> status = ReserveStatusEnum.sendSmsStatus();
        OfflineReserveProcessQueryBo queryBo = OfflineReserveProcessQueryBo.builder()
                .reserveStatusList(status)
                .smsStatus("")
                .limit(10)
                .build();
        List<OfflineRepayReserveProcess> offlineRepayReserveProcesses = offlineReserveQueryService.queryNeedHandleDataSendEmail(queryBo);

        OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail = new OfflineReserveRepayQueryResp.ReserveRepayDetail();
        reserveRepayDetail.setReserveNo("HKYY2021071300ccc");
        OfflineRepayReserveInfoItem offlineRepayReserveInfoItem = new OfflineRepayReserveInfoItem();
        offlineRepayReserveInfoItem.setRepayAmount(200);
        reserveRepayDetail.setOfflineRepayReserveInfoItem(offlineRepayReserveInfoItem);
        reserveRepayDetail.setOfflineRepayReserveDetailItems(Lists.newArrayList());

        OfflineRepayReserveContext context = new OfflineRepayReserveContext(offlineRepayReserveProcesses.get(1),
                reserveRepayDetail, false);
        sendRepaySmsMsgProcess.process(null, context);

    }

}
