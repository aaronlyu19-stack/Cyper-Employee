package cn.caijiajia.accountingoperation.job.repayreverse;

import cn.caijiajia.accountingoperation.bo.reserverepay.OfflineReserveProcessQueryBo;
import cn.caijiajia.accountingoperation.common.constants.*;
import cn.caijiajia.accountingoperation.common.constants.RefundBankEnterPrisesTypeEnum;
import cn.caijiajia.accountingoperation.common.req.reserve.OfflineReserveRepayReq;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.domain.RefundBankEnterprises;
import cn.caijiajia.accountingoperation.integration.OfflineReserveRepayClientProxy;
import cn.caijiajia.accountingoperation.exception.DefinedException;
import cn.caijiajia.accountingoperation.service.AccountBillWorkShopService;
import cn.caijiajia.accountingoperation.service.RefundBankEnterprisesService;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.repayreserve.HandleOfflineReserveRepayProcessService;
import cn.caijiajia.accountingoperation.service.repayreserve.MatchOfflineReserveRepayInfoService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveStoreService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineReserveQueryService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.assemble.element.domainobj.accountingconfig.CommonRuleElementObject;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.sunline.cls.param.enums.ReserveStatus;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 预约信息匹配
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/29
 */
@Slf4j
@JobInfo(jobName = "matchOfflineReserveRepayInfoJob")
public class MatchOfflineReserveRepayInfoJob extends BaseJob<OfflineRepayReserveProcess> {

    @Autowired
    private OfflineReserveQueryService offlineReserveQueryService;
    @Autowired
    private MatchOfflineReserveRepayInfoService handleReserveRepay;
    @Autowired
    private HandleOfflineReserveRepayProcessService handleOfflineReserveRepayProcessService;
    @Autowired
    private OfflineRepayReserveStoreService offlineRepayReserveStoreService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;
    @Autowired
    private OverFlowPaymentService overFlowPaymentService;
    @Autowired
    private Configs configs;
    @Autowired
    private RefundBankEnterprisesService refundBankEnterprisesService;
    @Autowired
    private AccountBillWorkShopService workShopService;
    @Autowired
    private ManualDeductCommonService manualDeductCommonService;
    @Override
    public List<OfflineRepayReserveProcess> queryNeedHandleData(Integer shardingTotal, Integer shardingItem, int limit) {
        // 查询同步成功状态的流程信息
        OfflineReserveProcessQueryBo queryBo = OfflineReserveProcessQueryBo.builder()
                .reserveStatus(ReserveStatus.SYNC.name())
                .shardingTotal(shardingTotal)
                .shardingItem(shardingItem)
                .startTime(DateUtil.getYesterdayZero()) // 昨天凌晨0点
                .endTime(DateUtil.getEndOfToday())
                .limit(limit)
                .build();
        return offlineReserveQueryService.queryNeedHandleData(queryBo);
    }

    @Override
    protected String distributedLockKey(OfflineRepayReserveProcess bo) {
        return "AO:OR:matchOfflineReserveRepayInfoJob:" + bo.getReserveNo();
    }

    /**
     * 处理逻辑
     *
     * @param bo
     */
    @Override
    public void process(OfflineRepayReserveProcess bo) {
        log.info("matchOfflineReserveRepayInfoJob start reserveNo = {}", bo.getReserveNo());
        String uid = bo.getUid();
        String redisKey = Constants.OFFLINE_REPAY_RESERVE_LOCK + uid;
        try {
            distributedLock.lock(redisKey);
            // 拉取当前uid状态='SYNC'的预约单
            List<OfflineRepayReserveProcess> list = offlineRepayReserveStoreService.selectOfflineRepayReserveProcessByUid(bo);
            if(CollectionUtils.isEmpty(list)){
                log.warn("match:预约单:{},uid:{},未获取SYNC状态预约单列表", bo.getReserveNo(), bo.getUid());
                return;
            }

            // 预约单号重排序：先预约的要先匹配银行流水
            List<OfflineRepayReserveProcess> sortCollect = list.stream().sorted(Comparator.comparing(OfflineRepayReserveProcess::getReserveNo)).collect(Collectors.toList());
            // 执行match
            sortCollect.forEach(this::match);
        } catch (Exception e) {
            log.error("match:预约单:{},uid = {}, 处理异常：", bo.getReserveNo(), uid, e);
        } finally {
            distributedLock.unlock(redisKey);
        }
    }

    /**
     * 匹配银行流水
     * @param bo
     */
    private void match(OfflineRepayReserveProcess bo) {
        log.info("match:{}", JSON.toJSONString(bo));
        String invokeFlag = Constants.INNER_INVOKE;
        boolean newMatchChargeUpLogSwitch = overFlowPaymentService.getMatchChargeUpLogSwitch(bo.getUid());
        try {
            // 1.校验依赖预约单
            if (StringUtils.isNotBlank(bo.getSuperiorReserveNo())) {
                boolean flag = handleReserveRepay.checkSuperiorReserveNoStatus(bo, invokeFlag);
                if (!flag) {
                    return;
                }
            }

            // 2.match
            boolean flag = handleReserveRepay.handleReserveRepay(bo, invokeFlag,newMatchChargeUpLogSwitch);
            log.info("match:预约单:{},匹配预约结果flag = {}", bo.getReserveNo(), flag);

            // 3.启动线下还款bizflow处理流程
            if (flag) {
                handleOfflineReserveRepayProcessService.offlineReserveRunBizFlow(bo, newMatchChargeUpLogSwitch);
            } else {
                //匹配失败统一更新为金额不足
                offlineRepayReserveStoreService.updateStatus(bo,
                        null, ReserveErrorCodeEnum.AMT_NOT_ENOUGH, ReserveErrorCodeEnum.AMT_NOT_ENOUGH.getDesc());
            }
        } catch (DefinedException e) {
            log.warn("match:预约单:{},他人代还自定义异常  = ", bo.getReserveNo(), e);
            // 更新描述
            ReserveErrorCodeEnum errorCodeEnum = ReserveErrorCodeEnum.matchEnum(e.getCode());
            offlineRepayReserveStoreService.updateStatus(bo, ReserveStatusEnum.INVALID, errorCodeEnum, errorCodeEnum.getDesc());
            // 更新核心状态
            saveOfflineRepayReserveInfo(bo.getUid(), bo.getReserveNo(), ReserveStatus.SYNC.name(), ReserveStatusEnum.INVALID.name(), errorCodeEnum.getDesc(), invokeFlag);
            //更新挂账流水remark 反欺诈紧急需求兼容方案
            List<String> bankSerialList = JSON.parseObject(e.getDeveloperMessage(), List.class);
            overFlowPaymentService.updateOverFlowPaymentRemark(bankSerialList, Constants.OHTER_REPAY);
            //他人代付失败短信通知
            sendOtherPayFailSms(bo);
            //他人代还退款记录落表
            batchInsertAutoRefund(bo.getReserveNo(), bankSerialList);
        } catch (Exception e) {
            log.warn("match:预约单:{},匹配异常  = ", bo.getReserveNo(), e);
            // 更新描述
            String shortMessage = manualDeductCommonService.getShortMessage(e.getMessage());
            offlineRepayReserveStoreService.updateStatus(bo,
                    null, ReserveErrorCodeEnum.EXCEPTION,  shortMessage);
        }

    }

    /**
     * 保存或更新预约信息
     * @param uid
     * @param reserveNo
     * @param currentReserveStatus
     * @param reserveStatus
     * @return
     */
    public OfflineReserveRepayResp saveOfflineRepayReserveInfo(String uid, String reserveNo, String currentReserveStatus, String reserveStatus, String errMsg, String invokeFlag) {
        try {
            OfflineReserveRepayReq offlineReserveRepayReq = new OfflineReserveRepayReq();
            offlineReserveRepayReq.setUid(uid);
            offlineReserveRepayReq.setReserveNo(reserveNo);
            offlineReserveRepayReq.setCurrentReserveStatus(currentReserveStatus);
            offlineReserveRepayReq.setReserveStatus(reserveStatus);
            if (StringUtils.isNotBlank(errMsg)){
                offlineReserveRepayReq.setErrorMsg(errMsg);
            }
            return offlineReserveRepayClientProxy.saveOfflineRepayReserveInfo(offlineReserveRepayReq, invokeFlag);
        } catch (Exception e) {
            log.warn("call loancore error", e);
            throw e;
        }
    }

    /**
     * 他人代付失败短信通知
     * @param reserveProcess
     */
    private void sendOtherPayFailSms(OfflineRepayReserveProcess reserveProcess) {
        if(configs.getRepayReserveConfigBo().isSendOtherPayFailSwitch()) {
            OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail = offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo(reserveProcess.getReserveNo());
            handleReserveRepay.sendFailSms(reserveProcess, reserveRepayDetail, ReserveStatusEnum.OTHER_REPAY_FAIL);
        }
    }

    /**
     * 他人代还自动退款记录落表
     * @param bankSerialList 他人代还网银流水号
     */
    private void batchInsertAutoRefund(String reserveNo, List<String> bankSerialList) {
        CommonRuleElementObject commonRule = workShopService.queryCommonRule();
        if(commonRule != null && commonRule.getIsAutoRefund()) {
            List<OverFlowPayment> flows = overFlowPaymentService.queryOverFlowPaymentByBankSerialList(bankSerialList);
            if(CollectionUtils.isNotEmpty(flows)) {
                List<RefundBankEnterprises> refunds = new ArrayList<>(flows.size());
                flows.forEach(flow->{
                    RefundBankEnterprises origin = new RefundBankEnterprises();
                    origin.setOrigRefundNo(reserveNo);
                    origin.setBankSerial(flow.getBankSerial());
                    origin.setChannel(flow.getChannel());
                    origin.setRefundChannel(RefundChannelEnum.BANKS_ENTERPRISES.name());
                    origin.setAmount(refundBankEnterprisesService.getRefundAmt(flow));
                    origin.setOriginType(RefundBankEnterPrisesOriginEnum.AUTO_REFUND.name());
                    origin.setRefundReason(RefundChargeUpSecondReasonType.REFUND_NORMAL_OTHER_PAY.name());
                    origin.setStatus(RefundBankEnterPrisesStatusEnum.INIT.name());
                    origin.setType(RefundBankEnterPrisesTypeEnum.ORIGIN.name());
                    origin.setBackChannel(commonRule.getBackChannel());
                    origin.setCreatedBy(Constants.SYSTEM);
                    origin.setUpdatedBy(Constants.SYSTEM);
                    refunds.add(origin);
                });
                refundBankEnterprisesService.batchInsert(refunds);
            }
        }
    }
}
