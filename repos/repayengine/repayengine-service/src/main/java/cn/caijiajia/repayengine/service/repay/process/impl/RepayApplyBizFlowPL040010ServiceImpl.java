package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.task.factory.RepayBatchRunnableFactory;
import cn.caijiajia.repayengine.util.RELog;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @description: 轻资产生成还款单
 * @author: wuqingwu
 * @create: 2021/07/29 16:58
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPL040010ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private RepayBatchRunnableFactory repayBatchRunnableFactory;

    @Autowired
    private ThreadPoolTaskExecutor lightAssetSyncProcessExecutor;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PL040010;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            List<String> stageOrderNoList = repayContext.getBo().getStagePlanItemList().stream().map(StagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());
            CopyOnWriteArrayList<StagePlanItem> stagePlanItemList = Lists.newCopyOnWriteArrayList();
            CountDownLatch countDownLatch = new CountDownLatch(stageOrderNoList.size());
            stageOrderNoList.forEach(item -> {
                lightAssetSyncProcessExecutor.execute(repayBatchRunnableFactory.getBatchQueryOrderTask(repayContext,item,stagePlanItemList,countDownLatch));
            });
            boolean await = countDownLatch.await(configs.getLqueryDeductBillWaitMilliSeconds(), TimeUnit.MILLISECONDS);
            if (countDownLatch.getCount() > 0) {
                if(stageOrderNoList.size() <= 1){
                    return createErrorProcessResult(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY.getMsg());
                }
                return createErrorProcessResult(String.format(ErrorCode.REPAY_LIGHT_ASSET_ORDER_ERROR.getMsg(),"获取订单超时"));
            }
            List<String> finishedOrderNoList = stagePlanItemList.stream().map(StagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());
            if(CollectionUtils.isEmpty(finishedOrderNoList) || finishedOrderNoList.size() != stageOrderNoList.size()){
                if(stageOrderNoList.size() <= 1){
                    return createErrorProcessResult(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY.getMsg());
                }
                return createErrorProcessResult(String.format(ErrorCode.REPAY_LIGHT_ASSET_ORDER_ERROR.getMsg(),"获取订单超时"));
            }
            repayContext.getBo().setStagePlanItemList(stagePlanItemList);
        } catch (HttpClientException e) {
            return createErrorProcessResult(e.getMessage());
        } catch (Exception e) {
            RE_LOG.warn(e, "获取轻资产订单信息异常");
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }


}