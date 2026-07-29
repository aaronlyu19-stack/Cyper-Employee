package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.req.UltraOrderResetStatusReq;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.UltraOrderFixDbService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;


/**
 * 轻资产超放流程
 * @author zengxiaojie
 */
@Slf4j
@JobInfo(jobName = "lightFundFixUltraOrderJob")
public class LightFundFixUltraOrderJob extends FundcoreJobExecutor {

    @Autowired
    private UltraOrderFixDbService ultraOrderFixDbService;

    @Autowired
    private StageOrderService stageOrderService;

    private static final String ORDER_SPLIT = ":";

    @Autowired
    private Configs configs;

    @Override
    protected void executeInternal(String externalData) {
        if (externalData.indexOf(ORDER_SPLIT) > -1) {
            String[] orderArr = externalData.split(ORDER_SPLIT);
            List<String> orderList = Arrays.asList(orderArr);
            orderList.forEach(orderNo -> {
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
                if (!StageOrderStatus.FAILED.name().equals(stageOrder.getHbStatus())) {
                    log.info("orderNo {} uid {} ultra order status is not failed", stageOrder.getStageOrderNo(), stageOrder.getUid());
                    return;
                }
                String lendBizKey = configs.getLendBsKey().get(stageOrder.getFund());
                ultraOrderFixDbService.buildUltraOrderFlow(
                        UltraOrderResetStatusReq.builder()
                                .bizSerial(UUID.randomUUID().toString())
                                .build(),
                        stageOrder, lendBizKey, true);
            });
        }
    }

}
