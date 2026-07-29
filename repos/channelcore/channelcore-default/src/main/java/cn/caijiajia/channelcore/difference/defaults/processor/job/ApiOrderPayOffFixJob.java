package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.RestFulServiceContext;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;
import cn.caijiajia.channelcore.service.difference.lend.ILendOrderService;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;

/**
 * <pre>
 * api订单结清补偿任务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/4/12
 */
@Slf4j
@JobInfo(jobName = "apiOrderPayOffFixJob")
public class ApiOrderPayOffFixJob extends JobExecutor {

    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private RestFulServiceContext restFulServiceContext;
    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public JobResult execute(String externalData) {
        log.info("apiOrderPayOffFixJob executing...externalData:{}", externalData);
        final String[] orders = externalData.split(",");
        for (String orderNo : orders) {
            LendOrder lendOrder = lendOrderWrapMapper.queryByOrderNo(orderNo);
            if (lendOrder != null && !LendOrderStatusEnum.PAY_OFF.name().equals(lendOrder.getLoanStatus())) {
                OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(orderNo).build());
                if (orderInfoResp != null && orderInfoResp.getLendStatus().equalsIgnoreCase(StageOrderStatus.PAY_OFF.name())) {
                    final BaseRestFulService baseRestFulService = restFulServiceContext.fetchRestFulService(lendOrder.getChannel(), RestFulServices.LEND_ORDER_NOTIFY.getServiceId());
                    if (baseRestFulService != null) {
                        ILendOrderService lendOrderService = (ILendOrderService) baseRestFulService;
                        lendOrderService.notifyPayOff(lendOrder);
                    }
                    // 更新lendOrder
                    lendBasicService.payOffByOrderNo(orderNo, new Date());
                }
            }
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
