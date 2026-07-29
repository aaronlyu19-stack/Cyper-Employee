package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderExtWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;


/*
 * 批量刷新在贷订单的放款资方信息
 * */
@JobInfo
public class RefreshBankInfoJob extends JobExecutor {
    protected Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Resource
    private LendOrderExtWrapMapper lendOrderExtWrapMapper;
    @Resource
    private LoanDelegator loanDelegator;

    @Override
    public JobResult execute(String externalData) {
        List<LendOrder> lendOrders = new ArrayList<>();
        if (StringUtils.isNotBlank(externalData)) {
            lendOrders.add(lendOrderWrapMapper.queryByOrderNo(externalData));
        } else {
            lendOrders = lendOrderWrapMapper.queryLendOrdersLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        }
        logger.info("查询到在贷订单笔数：{}", lendOrders.size());
        //根据orderNo查询lendOrderExt信息然后刷新资方
        for (LendOrder lendOrder : lendOrders) {
            LendOrderExt lendOrderExt = lendOrderExtWrapMapper.queryExtByOrderNo(lendOrder.getOrderNo());
            if (lendOrderExt != null) {
                try {
                    StageOrdersResp stageOrdersResp = loanDelegator.getOrdersInfo(lendOrderExt.getUid(), null, Lists.newArrayList(lendOrderExt.getOrderNo()), false);
                    if (stageOrdersResp != null && !CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
                        OrdersInfo orderInfoResp = stageOrdersResp.getOrdersInfoList().get(0);
                        Integer count = lendOrderExtWrapMapper.updateBankInfoByInerSerial(lendOrderExt.getInnerSerial(), orderInfoResp.getBank(), orderInfoResp.getAssetId());
                        if (count > 0) {
                            logger.info("刷新订单号：{}bank为：{},assetId为：{}", lendOrder.getOrderNo(), lendOrderExt.getBank() + "->" + orderInfoResp.getBank(), lendOrderExt.getAssetId() + "->" + orderInfoResp.getAssetId());
                        }
                    }
                } catch (Exception e) {
                    logger.error("更新借款订单资方信息失败:", e);
                }

            }
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
    }
}
