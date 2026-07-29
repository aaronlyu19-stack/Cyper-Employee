package cn.caijiajia.hbloandeal.service.cms;

import cn.caijiajia.hbloandeal.bo.repay.RepayStatsInfo;
import cn.caijiajia.hbloandeal.cms.PendingRepayInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.mainpage.UserRepayInfoHandler;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by Terry on 2019/11/12.
 */
@Service
@Slf4j
public class CMSPendingRepayInfoService {
    private static final Integer DAYS_OF_RECENT_REPAY = 7;

    private static final String SAFE_WORDS = "点击 极速还款 查看";

    private static final String SEVEN_DAYS_PENDING_REPAY = "近7日待还";

    @Autowired
    private UserRepayInfoHandler userRepayInfoHandler;

    @Autowired
    private Configs configs;

    public PendingRepayInfo getPendingRepayInfo(String uid, Integer days) {
        if (days == null) {
            days = DAYS_OF_RECENT_REPAY;
        }

        RepayStatsInfo repayStatsInfo;
        try {
            repayStatsInfo = userRepayInfoHandler.getRepayStatsInfoFromTradeOrder(uid);
        } catch (Exception e) {
            log.debug("CMS调用TradeOrder接口异常，uid:{}",uid,e);
            return PendingRepayInfo.builder()
                    .title(SEVEN_DAYS_PENDING_REPAY)
                    .repaymentTip(SAFE_WORDS)
                    .hasPendingRepay(true)
                    .build();
        }
        return pendingRepayInfoV2(repayStatsInfo, days);
    }


    private PendingRepayInfo pendingRepayInfoV2(RepayStatsInfo repayStatsInfo,Integer days){
        PendingRepayInfo repayInfo;
        if (repayStatsInfo.isHasPendingRepay()) {
            repayInfo = PendingRepayInfo.builder()
                    .hasPendingRepay(true)
                    .build();
            if (repayStatsInfo.isExceeded()) {
                repayInfo.setTitle("逾期待还");
                repayInfo.setExceeded(true);
                repayInfo.setRepaymentTip(TradeUtils.decimalFormatFromFen(repayStatsInfo.getExceededAmount()));
                return repayInfo;
            } else {
                repayInfo.setTitle(days + "日内待还");
                repayInfo.setRepaymentTip(TradeUtils.decimalFormatFromFen(repayStatsInfo.getRepayAmount()));
                return repayInfo;
            }
        } else {
            repayInfo = PendingRepayInfo.builder()
                    .title(days + "日内无待还")
                    .repaymentTip("")
                    .hasPendingRepay(false)
                    .daysToCalculatePendingRepay(days)
                    .build();
        }
        BeanUtils.copyProperties(repayStatsInfo, repayInfo);
        return repayInfo;
    }
}
