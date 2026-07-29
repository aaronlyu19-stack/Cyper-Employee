package cn.caijiajia.accountingoperation.bizflow.offlinerepay.enjoy;

import cn.caijiajia.accountingoperation.bizflow.BaseMyBizFlowProcess;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReserveInfoSaveReq;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveStoreService;
import cn.caijiajia.accountingoperation.service.repayreserve.ReserveCommonService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description: 账单制-线下还款提交RE
 * @author: xiajiyun
 * @createDate: 2021-12-24 5:58 下午
 */
@Service("enjoyOfflineRepayApplyProcess")
@Slf4j
public class EnjoyOfflineRepayApplyProcess extends BaseMyBizFlowProcess<OfflineRepayReserveContext> {

    private static final String KEY = "offlineRepayApplyProcess";

    @Autowired
    private OfflineRepayReserveStoreService offlineRepayReserveStoreService;
    @Autowired
    private OfflineRepayReserveService reserveService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private ReserveCommonService reserveCommonService;


    @Override
    public ProcessResult process(ProcessContext<OfflineRepayReserveContext> processContext,
                                 OfflineRepayReserveContext context) {
        String reserveNo = context.getReserveNo();
        log.info("enjoyOfflineRepayApplyProcess reserveNo = {}", reserveNo);
        String redisKey = Constants.OFFLINE_REPAY_ENJOY_REPAYAPPLY_LOCK + context.getRepayReserveProcess().getUid();
        offlineRepayReserveStoreService.updateOffline(context.getRepayReserveProcess(),
                ReserveStatusEnum.REPAY_PROCESSING, null, null, null);
        OfflineRepayReserveProcess repayReserveProcess = context.getRepayReserveProcess();
        OfflineReserveRepayQueryResp.ReserveRepayDetail repayDetail = context.getRepayDetail();
        try {
            distributedLock.lock(redisKey);
            // 转换对象
            ReserveInfoSaveReq convert = reserveService.convertReserveInfoSaveReq(repayReserveProcess, repayDetail);
            // 查询分期信息
            TNQBillRespFeign tnqBillRespFeign = reserveCommonService.findTNQBillRespFeign(convert);
            // 校验分期是否锁单
            reserveService.checkTermIdPayFlag(tnqBillRespFeign);
            // 还享花账单制-创建工单并提交RE还款
            String offline = reserveService.enjoyCreateOffline(convert, repayReserveProcess, repayDetail, tnqBillRespFeign, context);
            log.info("还享花-预约线下还款工单创建成功！{},{}", context.getReserveNo(), offline);
            offlineRepayReserveStoreService.updateOffline(context.getRepayReserveProcess(),
                    ReserveStatusEnum.REPAY_PROCESSING, null, null, offline);
        } catch (Exception ex) {
            log.warn("enjoyOfflineRepayApplyProcess error {}", context.getReserveNo(), ex);
            boolean flag = reserveService.exceptionHandle(context, ex);
            log.info("enjoyOfflineRepayApplyProcess errorflag = {}", flag);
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
        return "账单制-线下还款提交RE";
    }


}
