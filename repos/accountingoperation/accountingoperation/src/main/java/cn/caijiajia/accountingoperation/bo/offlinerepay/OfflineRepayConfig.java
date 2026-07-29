package cn.caijiajia.accountingoperation.bo.offlinerepay;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Date:2019/1/17
 * Time:下午3:03
 *
 * @author:lilongsheng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor

public class OfflineRepayConfig {

    private Integer batchSize = 20;

    private Integer workOrderEffectDays = 0;
    /**
     * 人工发单 的发单经办可能的角色 uid
     * 当前是 `催收／客服`
     */
    private List<String> currentRoleIds = Lists.newArrayList();
    /**
     * 相关告警的邮件
     */
    private List<String> alertEmails = Lists.newArrayList();

    private int alertThreshold = 3;

    /**
     * 强制走数禾试算对资方
     */
    private List<String> loanTrialBanks;

    /**
     * 提前结清灰度总开关.
     */
    private boolean openEarlyPay = true;

    /**
     * 提前结清灰度资方开关.
     */
    private List<String>  openEarlyPayBanks = Lists.newArrayList();

    private List<String> checkSameWithOnlineBanks = Lists.newArrayList();

    private List<String> checkUseDockingBanks = Lists.newArrayList();

    private List<String> notAllowOffLineRepayBanks = Lists.newArrayList();

    /*** OfflineRepayWorkOrderProcess 是否校验 ***/
    private boolean processRecheck = false;

    /**
     * 是否隔离账单制订单
     */
    private boolean isolateBill = false;

    private List<String> ignoreCallRepayTrailList = new ArrayList<>();

}
