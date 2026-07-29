package cn.caijiajia.accountingoperation.bizflow.offlinerepay;


import cn.caijiajia.accountingoperation.bizflow.BaseMyBizFlowProcess;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveInfoSaveReq;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.service.CacheService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveStoreService;
import cn.caijiajia.accountingoperation.service.repayreserve.ReserveCommonService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


/**
 * <pre>
 * 线下还款提交RE
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/30
 */
@Service("offlineRepayApplyProcess")
@Slf4j
public class OfflineRepayApplyProcess extends BaseMyBizFlowProcess<OfflineRepayReserveContext> {
    protected static final String KEY = "offlineRepayApplyProcess";

    @Autowired
    private OfflineRepayReserveStoreService offlineRepayReserveStoreService;
    @Autowired
    private OfflineRepayReserveService reserveService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private ReserveCommonService reserveCommonService;
    @Autowired
    private Configs configs;
    @Autowired
    private CacheService cacheService;

    @Override
    public ProcessResult process(ProcessContext<OfflineRepayReserveContext> processContext,
                                 OfflineRepayReserveContext context) {
        log.info("offlineRepayApplyProcess start {} ", context.getReserveNo());
        String redisKey = Constants.OFFLINE_REPAY_REPAYAPPLY_LOCK + context.getRepayReserveProcess().getUid();
        offlineRepayReserveStoreService.updateOffline(context.getRepayReserveProcess(),
                ReserveStatusEnum.REPAY_PROCESSING, null, null, null);
        OfflineRepayReserveProcess repayReserveProcess = context.getRepayReserveProcess();
        OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail = context.getRepayDetail();
        String reserveNo = context.getReserveNo();
        try {
            distributedLock.lock(redisKey);
            // 转换对象
            ReserveInfoSaveReq convert = reserveService.convertReserveInfoSaveReq(repayReserveProcess, repayDetail);
            // 查询分期信息
            TNQBillRespFeign tnqBillRespFeign = reserveCommonService.findTNQBillRespFeign(convert);
            // 校验分期是否锁单
            reserveService.checkTermIdPayFlag(tnqBillRespFeign);
            // 创建工单并提交RE还款
            String offline = reserveService.createOffline(convert, repayReserveProcess, repayDetail, tnqBillRespFeign, context);
            log.info("预约线下还款工单创建成功！{},{}", reserveNo, offline);
            offlineRepayReserveStoreService.updateOffline(context.getRepayReserveProcess(),
                    ReserveStatusEnum.REPAY_PROCESSING, null, null, offline);
            // 缓存需要推送docking的分期快照
            cacheTNQBillRespFeign(tnqBillRespFeign, repayDetail);
        } catch (Exception ex) {
            log.error("offlineRepayApplyProcess error {}", context.getReserveNo(), ex);
            boolean flag = reserveService.exceptionHandle(context, ex);
            log.info("offlineRepayApplyProcess error {} flag = {}", context.getReserveNo(), flag);
            if (flag) {
                return successWithTrueFlag(processContext, KEY);
            }
            return successWithFalseFlag(processContext, KEY);
        } finally {
            distributedLock.unlock(redisKey);
        }
        return successWithTrueFlag(processContext, KEY);

    }


    @Override
    public String getName() {
        return "线下还款发起";
    }


    /**
     * 缓存需要推送docking的分期快照
     *
     * @param tnqBillRespFeign
     * @param repayDetail
     */
    private void cacheTNQBillRespFeign(TNQBillRespFeign tnqBillRespFeign, OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail) {
        // 如果非账单制，需要特殊处理：RE与AO解耦后，会出现客户账与资账并行入账的问题，
        // 如果客户账先入账，会导致在OfflineRepayDockingProcess节点，查询loancore的分期信息为已结清，就不会推送docking信息
        // 所以，这里提交RE还款成功后，需要将分期信息的快照放入到redis中，在docking节点直接拿快照

        // 订单制
        boolean orderType = !TradeTypeEnum.STMT.name().equals(repayDetail.getOfflineRepayReserveInfoItem().getTradeType());
        if (orderType) {
            List<LoanInfoNewItemFeign> loanList = tnqBillRespFeign.getLoanList();
            // 只有在配置内的资方才缓存快照
            List<LoanInfoNewItemFeign> collect = loanList.stream()
                    .filter(o -> configs.getOfflineRepayNeedNoticeBanks().contains(o.getBank()))
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(collect)) {
                String redisKey = String.format(Constants.OFFLINE_REPAY_LOANINFO_KEY, repayDetail.getReserveNo());
                cacheService.set(redisKey, JSON.toJSONString(collect), Constants.OFFLINE_REPAY_LOANINFO_KEY_TTL, TimeUnit.HOURS);
                log.info("缓存快照成功, redisKey = {}", redisKey);
            }
        }
    }


}
