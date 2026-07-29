package cn.caijiajia.hbloandeal.service.mainpage;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.bo.repay.RepayStatsInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.JumpUrl;
import cn.caijiajia.hbloandeal.delegator.TradeOrderFeignClient;
import cn.caijiajia.hbloandeal.service.HomePageService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.ParameterThreadLocalUtils;
import cn.caijiajia.hbloandeal.util.ThreadPoolUtil;
import cn.caijiajia.loan.common.req.loan.PendingRepaymentReq;
import cn.caijiajia.loan.common.resp.pendingrepayment.PendingRepaymentResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 获取用户待还信息
 *
 * @author wangtingting
 */
@Service
@Slf4j
public class UserRepayInfoHandler {
    private static final Integer DAYS_OF_RECENT_REPAY = 7;

    private static final String SAFE_WORDS = "点击\"极速还款查看详情\"";
    private static ExecutorService executorService = ThreadPoolUtil.newFixedThreadExecutor(100);


    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private TradeOrderFeignClient tradeOrderFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private HomePageService homePageService;

    public AppMainPageInfo.RepayInfo getUserRepayInfo(String uid) {
        RepayStatsInfo repayStatsInfo;

        //开关打开调用TradeOrder获取待还信息，关闭还是从loan
        if (configs.getSevenDayRepaymentFromTradeOrder() == 1) {
            try {
                repayStatsInfo = getRepayStatsInfoFromTradeOrder(uid);
            } catch (Exception e) {
                return AppMainPageInfo.RepayInfo.builder()
                        .content(SAFE_WORDS)
                        .exceedStatus(false)
                        .url(JumpUrl.URL_REPAYMENT)
                        .build();
            }
        } else {
            repayStatsInfo = getRepayStatsInfo(uid, DAYS_OF_RECENT_REPAY);
        }
        if (repayStatsInfo.isHasPendingRepay()) {
            if (repayStatsInfo.isExceeded()) {
                AppMainPageInfo.RepayInfo repayInfo = AppMainPageInfo.RepayInfo.builder()
                        .content("逾期待还 " + TradeUtils.fenInteger2YuanBigDecimal(repayStatsInfo.getExceededAmount()))
                        .exceedStatus(true)
                        .url(JumpUrl.URL_REPAYMENT)
                        .build();
                if (repayStatsInfo.isContainsLightAssetRepay()) {
                    repayInfo.setContent("您有逾期的订单");
                }

                return repayInfo;
            } else {
                AppMainPageInfo.RepayInfo repayInfo = AppMainPageInfo.RepayInfo.builder()
                        .content("7日内待还 " + TradeUtils.fenInteger2YuanBigDecimal(repayStatsInfo.getRepayAmount()))
                        .exceedStatus(false)
                        .url(JumpUrl.URL_REPAYMENT)
                        .build();
                if (repayStatsInfo.isContainsLightAssetRepay()) {
                    repayInfo.setContent("您7日内有待还订单");
                }
                return repayInfo;
            }
        }

        return AppMainPageInfo.RepayInfo.builder()
                .content("7日内无待还 ")
                .exceedStatus(false)
                .url(JumpUrl.URL_REPAYMENT)
                .build();
    }

    public RepayStatsInfo getRepayStatsInfoFromTradeOrder(String uid) {
        if (StringUtils.isEmpty(uid)) {
            return new RepayStatsInfo();
        }

        List<StagePlanDom> sevenDayPendingRepayment = homePageService.getRepayStatsInfoFromTradeOrder(uid, 7);

        //是否有轻资产资方
        boolean containsLightAssetRepay = false;
        for (StagePlanDom stagePlanDom : sevenDayPendingRepayment) {
            if (assetBankConfigService.lightAssetBank(stagePlanDom.getAssetBank())) {
                containsLightAssetRepay = true;
                break;
            }
        }

        //是否有7日待还
        boolean hasPendingRepay = CollectionUtils.isNotEmpty(sevenDayPendingRepayment);
        //待还金额
        Integer repayAmount = 0;
        //逾期金额
        Integer exceededAmount = 0;

        if (hasPendingRepay) {
            for (StagePlanDom stagePlanDom : sevenDayPendingRepayment) {
                Integer daysToExceed = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(stagePlanDom.getRepayDate())).getDays();
                if (daysToExceed < 0) {
                    exceededAmount += stagePlanDom.getLeftAmount();
                }
                repayAmount += stagePlanDom.getLeftAmount();
            }
        }

        boolean exceeded = exceededAmount > 0;
        return RepayStatsInfo.builder()
                .containsLightAssetRepay(containsLightAssetRepay)
                .exceeded(exceeded)
                .exceededAmount(exceededAmount)
                .repayAmount(repayAmount)
                .hasPendingRepay(hasPendingRepay)
                .build();
    }

    public RepayStatsInfo getRepayStatsInfo(String uid, Integer days) {
        if (StringUtils.isEmpty(uid)) {
            return new RepayStatsInfo();
        }

        PendingRepaymentReq req = new PendingRepaymentReq();
        req.setUid(uid);
        req.setDayInterval(days - 1);
        List<PendingRepaymentResp> pendingRepayment = (List<PendingRepaymentResp>) loanFeignClient.getPendingRepaymentInfo(req);

        boolean containsLightAssetRepay = false;
        for (PendingRepaymentResp pendingRepaymentResp : pendingRepayment) {
            if (assetBankConfigService.isLightAssetBank(pendingRepaymentResp.getBank())) {
                containsLightAssetRepay = true;
                break;
            }
        }

        boolean hasPendingRepay = CollectionUtils.isNotEmpty(pendingRepayment);
        Integer repayAmount = 0;
        Integer exceededAmount = 0;

        if (hasPendingRepay) {
            for (PendingRepaymentResp pendingRepaymentResp : pendingRepayment) {
                Integer daysToExceed = Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(pendingRepaymentResp.getRepayDate())).getDays();
                if (daysToExceed < 0) {
                    exceededAmount += pendingRepaymentResp.getLeftAmount();
                }
                repayAmount += pendingRepaymentResp.getLeftAmount();
            }
        }

        boolean exceeded = exceededAmount > 0;
        return RepayStatsInfo.builder()
                .containsLightAssetRepay(containsLightAssetRepay)
                .exceeded(exceeded)
                .exceededAmount(exceededAmount)
                .repayAmount(repayAmount)
                .hasPendingRepay(hasPendingRepay)
                .build();
    }


    public Future<List<StagePlanDom>> buildQueryStagePlanTask(String uid) {
        final Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
        return executorService.submit(() -> {
            ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
            StagePlanQueryReq stagePlanQueryReq = StagePlanQueryReq.builder()
                    .fetchPendingPlan(true)
                    .allowLooseData(configs.getTradeorderTolerateSwitch() == 1)
                    .uid(uid)
                    .build();
            return tradeOrderFeignClient.queryStagePlan(stagePlanQueryReq);
        });
    }

    public List<StagePlanDom> getQueryStagePlanResult(Future<List<StagePlanDom>> stagePlanDomResultFuture, int verifyTimeout) {
        try {
            return stagePlanDomResultFuture.get(verifyTimeout, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            log.warn("获取tradeOrder结果超时,uid:{}", ParameterThreadLocal.getUid(), e);
            throw new CjjClientException(e);
        }
    }
}
