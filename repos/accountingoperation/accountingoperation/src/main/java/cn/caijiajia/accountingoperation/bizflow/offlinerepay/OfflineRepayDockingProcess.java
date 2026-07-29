package cn.caijiajia.accountingoperation.bizflow.offlinerepay;


import cn.caijiajia.accountingoperation.bizflow.BaseMyBizFlowProcess;
import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayOrderInfoBo;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayOrderInfoExtentBo;
import cn.caijiajia.accountingoperation.bo.offlinerepay.RepayResultBo;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.TradeTypeEnum;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.proxy.BankGatewayProxyServiceProxy;
import cn.caijiajia.accountingoperation.service.CacheService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayOrderInfoService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineDockingService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveStoreService;
import cn.caijiajia.accountingoperation.util.BizFlowRetryException;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * <pre>
 * 推送docking
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/30
 */
@Service("offlineRepayDockingProcess")
@Slf4j
public class OfflineRepayDockingProcess extends BaseMyBizFlowProcess<OfflineRepayReserveContext> {
    protected static final String KEY = "offlineRepayDockingProcess";
    protected static final String SUBMIT_RECORD = "dockingSubmitRecord";
    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;
    @Autowired
    private OfflineRepayReserveStoreService offlineRepayReserveStoreService;
    @Autowired
    private OfflineDockingService dockingService;
    @Autowired
    private BankGatewayProxyServiceProxy bankGatewayProxyServiceProxy;
    @Autowired
    private OfflineRepayOrderInfoService offlineRepayOrderInfoService;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;
    @Autowired
    private Configs configs;
    @Autowired
    private CacheService cacheService;


    @Override
    public ProcessResult process(ProcessContext<OfflineRepayReserveContext> processContext,
                                 OfflineRepayReserveContext context) {
        log.info("offlineRepayDockingProcess start {} ", context.getReserveNo());
        // 如果是账单制，直接跳过
        if (TradeTypeEnum.STMT.name().equals(context.getRepayDetail().getOfflineRepayReserveInfoItem().getTradeType())) {
            offlineRepayReserveStoreService.updateStatus(context.getRepayReserveProcess(),
                    ReserveStatusEnum.DOCKING_SUCCESS, null, null);
            return successWithTrueFlag(processContext, KEY);
        }

        offlineRepayReserveStoreService.updateStatus(context.getRepayReserveProcess(),
                ReserveStatusEnum.DOCKING_PROCESSING, null, null);
        String repayWorkNo = context.getRepayReserveProcess().getOfflineRepayWorkNo();
        List<Boolean> list = new ArrayList<>();

        String redisKey = String.format(Constants.OFFLINE_REPAY_LOANINFO_KEY, context.getReserveNo());
        // 获取分期快照
        Map<String, LoanInfoNewItemFeign> cacheTNQBillRespFeign = getCacheTNQBillRespFeign(redisKey);

        //通知docking
        Map<String, List<OfflineRepayOrderInfoBo>> map = offlineRepayOrderInfoService.selectByWorkOrderNoGroupByOrder(repayWorkNo);
        for (String orderKey : map.keySet()) {

            LoanInfoNewItemFeign loan = null;
            if(MapUtils.isNotEmpty(cacheTNQBillRespFeign) && null != cacheTNQBillRespFeign.get(orderKey)){
                loan = cacheTNQBillRespFeign.get(orderKey);
                log.info("预约单:{},获取到缓存快照 = {}", context.getReserveNo(), JSON.toJSONString(loan));
            }else{
                loan = tnqBillClientProxy.findByBill(orderKey, RangeType.T);
            }

            //不通知资方直接跳过
            if (!configs.getOfflineRepayNeedNoticeBanks().contains(loan.getBank())) {
                log.info("预约单:{},1 offlineRepayDockingProcess skip notify bank {} {}", context.getReserveNo(), loan.getBillNo(), loan.getBank());
                continue;
            }
            //跳过通知资金的订单
            if (configs.getRepayReserveConfigBo().getSkipDockingOrders().contains(loan.getBillNo())) {
                log.info("预约单:{},2 offlineRepayDockingProcess skip notify bank {} {}", context.getReserveNo(), loan.getBank(), loan.getBillNo());
                continue;
            }
            List<OfflineRepayOrderInfoBo> plans = map.get(orderKey);
            if (earlySettle(plans, loan)) {
                log.info("offlineRepayDockingProcess docking earlySettle {}，{}，{}", context.getReserveNo(), loan.getBillNo(), plans.get(0).getExtentBo());
                list.add(repayDockingEarly(plans, loan));
            } else {
                for (OfflineRepayOrderInfoBo plan : plans) {
                    log.info("offlineRepayDockingProcess docking  {} {} {}", context.getReserveNo(), plan.getStagePlanNo(), plan.getExtentBo());
                    list.add(repayDocking(plan, loan));
                }
            }
        }
        if(list.contains(false)){
            throw new BizFlowRetryException(context.getReserveNo()+":资金未成功,等待重试");
        }
        //未成功 则重试查询
        offlineRepayReserveStoreService.updateStatus(context.getRepayReserveProcess(),
                ReserveStatusEnum.DOCKING_SUCCESS, null, null);
        // 清理缓存
        cacheService.delete(redisKey);
        //通知资方
        return successWithTrueFlag(processContext, KEY);

    }



    private boolean earlySettle(List<OfflineRepayOrderInfoBo> plans,
                                LoanInfoNewItemFeign loan) {
        if (plans.stream().allMatch(it -> it.getExtentBo() != null && Optional.ofNullable(it.getExtentBo().getEarlySettle()).orElse(false))) {
            return true;
        }
        List<String> planNos = plans.stream().map(it -> it.getStagePlanNo()).collect(Collectors.toList());
        return tnqBillClientProxy.earlySettle(planNos, loan.getTermList());
    }

    private boolean repayDockingEarly(List<OfflineRepayOrderInfoBo> plans,
                                      LoanInfoNewItemFeign loan) {
        OfflineRepayOrderInfoBo orderInfoBo = plans.get(0);
        OfflineRepayOrderInfoExtentBo extentBo = orderInfoBo.getExtentBo();
        //docking已经成功 直接返回
        if (dockingSuccess(extentBo)) {
            return true;
        }
        //已经提交 则查询
        if (extentBo != null && extentBo.getDockingBizSerial() != null) {
            RepayResultBo repayResultBo = repayResult(loan, orderInfoBo.getExtentBo().getDockingBizSerial());
            //设置分期的结果
            plans.forEach(it -> it.getExtentBo().setDockingResult(repayResultBo.getResult()));
        } else {
            //提交docking
            RepayReq repayReq = dockingService.buildDockingRepayEarly(orderInfoBo.getWorkOrderNo(), plans, loan);
            RepayResultBo repay = bankGatewayProxyServiceProxy.repay(repayReq);
            //设置分期的结果
            plans.forEach(it -> it.setExtentBo(createBo(true, repayReq.getBizSerial(), repay.getResult(), it.getExtentBo())));
        }
        offlineRepayOrderInfoService.updateExtend(plans);
        //未成功 则重试查询
        return TransResultStatus.SUCCESS.name().equalsIgnoreCase(orderInfoBo.getExtentBo().getDockingResult());
    }

    private OfflineRepayOrderInfoExtentBo createBo(boolean earlySettle,
                                                   String bizSerial,
                                                   String result, OfflineRepayOrderInfoExtentBo dockingBo) {
        if (dockingBo == null) {
            dockingBo = new OfflineRepayOrderInfoExtentBo();
        }
        dockingBo.setEarlySettle(earlySettle);
        dockingBo.setDockingBizSerial(bizSerial);
        dockingBo.setDockingResult(result);
        return dockingBo;
    }

    private boolean dockingSuccess(OfflineRepayOrderInfoExtentBo extentBo) {
        return extentBo != null && TransResultStatus.SUCCESS.name().equalsIgnoreCase(extentBo.getDockingResult());
    }

    private boolean repayDocking(OfflineRepayOrderInfoBo orderInfoBo,
                              LoanInfoNewItemFeign loan) {
        OfflineRepayOrderInfoExtentBo extentBo = orderInfoBo.getExtentBo();
        //docking已经成功 直接返回
        if (dockingSuccess(extentBo)) {
            return true;
        }
        //已经提交 则查询
        if (extentBo != null && extentBo.getDockingBizSerial() != null) {
            RepayResultBo repayResultBo = repayResult(loan, orderInfoBo.getExtentBo().getDockingBizSerial());
            //设置分期的结果
            extentBo.setDockingResult(repayResultBo.getResult());
        } else {
            //提交docking
            RepayReq repayReq = dockingService.buildDockingRepay(orderInfoBo.getWorkOrderNo(), orderInfoBo, loan);
            RepayResultBo repay = bankGatewayProxyServiceProxy.repay(repayReq);
            //设置分期的结果
            orderInfoBo.setExtentBo(createBo(false, repayReq.getBizSerial(), repay.getResult(), extentBo));
        }
        offlineRepayOrderInfoService.updateExtend(Lists.newArrayList(orderInfoBo));
        return TransResultStatus.SUCCESS.name().equalsIgnoreCase(orderInfoBo.getExtentBo().getDockingResult());
    }

    private RepayResultBo repayResult(LoanInfoNewItemFeign loan, String bizSerial) {
        return bankGatewayProxyServiceProxy.queryRepayStatus(loan.getUid(),
                loan.getBank(), loan.getBillNo(), bizSerial);
    }

    /**
     * 获取分期快照
     */
    private Map<String, LoanInfoNewItemFeign> getCacheTNQBillRespFeign(String redisKey){

        String redisValue = cacheService.get(redisKey);
        if(StringUtils.isNotBlank(redisValue)){
            log.info("redisValue = {}", redisValue);
            List<LoanInfoNewItemFeign> loanInfoNewItemFeigns = JSON.parseArray(redisValue, LoanInfoNewItemFeign.class);
            if(CollectionUtils.isNotEmpty(loanInfoNewItemFeigns)){
                 return loanInfoNewItemFeigns.stream().collect(Collectors.toMap(LoanInfoNewItemFeign::getBillNo, Function.identity()));
            }
        }
        log.info("根据key = {}, 未找到值", redisKey);
        return null;
    }

    @Override
    public String getName() {
        return "线下调用资方";
    }

}
