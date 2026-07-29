package cn.caijiajia.fundcore.service.fundcore.credit.limit;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.fundcore.aspect.retry.RetryLimit;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.credit.CreditAvailableLimitBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.CreditOperateType;
import cn.caijiajia.fundcore.events.CreditAvailableLimitEvent;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 授信额度维护服务类
 *
 * @Author wangjingyuan
 * @Date 2021/2/1 2:03 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class CreditLimitService {

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private StageService stageService;

    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private StandardGrayChecker standardGrayChecker;
    
    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 支用额度
     *
     * @param bank
     * @param uid
     * @param lendAmount
     */
    @RetryLimit
    public void drawCredit(String bank, String uid, int lendAmount, String assetId) {
        updateCreditLimitByEventListener(bank, uid, "drawCredit", assetId);
    }

    /**
     * 恢复额度
     *
     * @param bank
     * @param uid
     * @param repayAmount
     */
    @RetryLimit
    public void recoveryCredit(String bank, String uid, int repayAmount, String assetId) {
        updateCreditLimitByEventListener(bank, uid, "recoveryCredit", assetId);
    }

    /**
     * 重新计算可用额度，根据授信额度值，与当前在借未还订单本金计算
     *
     * @param bank
     * @param uid
     */
    @RetryLimit
    public void recalculateCreditAvailableLimit(String bank, String uid, String assetId) {
        CreditInfo creditInfo = this.creditInfoService.querySuccessCreditInfo(CreditInfoCondition.builder()
                .uid(uid).bank(bank)
                .assetId(assetId).build());
        if (null == creditInfo) {
            log.warn("用户授信成功记录不存在,{}", uid);
            return;
        }
        List<StageOrder> stageOrders;
        if (StringUtils.isBlank(creditInfo.getShareGroup())) {
             stageOrders = this.stageService.querySuccessStageOrdersByUid(uid);
        } else {
            List<String> assetIdList = standardGrayChecker.queryAssetIdByShareGroup(bank, creditInfo.getShareGroup());
            stageOrders = stageOrderService.getOrdersByUidAndAssetIdAndHbStatus(uid, assetIdList, Arrays.asList(StagePlanStatusEnum.LENDING.name(), StagePlanStatusEnum.PAY_OFF.name()));
        }
        if (CollectionUtils.isEmpty(stageOrders)) {
            return;
        }
        AtomicInteger sumPrincipal = new AtomicInteger();
        stageOrders.stream().filter(stageOrder -> StagePlanStatusEnum.LENDING.name().equals(stageOrder.getFundStatus()))
                .forEach(stageOrder -> {
                    List<StagePlan> stagePlans = this.stageService.queryStagePlansByStageOrderNo(stageOrder.getStageOrderNo());
                    if (CollectionUtils.isEmpty(stagePlans)) {
                        sumPrincipal.getAndAdd(stageOrder.getAmount());
                    } else {
                        int sum = stagePlans.stream().filter(stagePlan -> StagePlanStatusEnum.LENDING.name().equals(stagePlan.getFundStatus())).mapToInt(StagePlan::getPrincipal).sum();
                        sumPrincipal.getAndAdd(sum);
                    }
                });
        int sum = creditInfo.getCreditLimit() - sumPrincipal.get();
        // 如果可用额度小于0，置0
        if (sum < 0) {
            sum = 0;
        }
        if (sum > creditInfo.getCreditLimit()) {
            sum = creditInfo.getCreditLimit();
        }
        this.creditInfoService.updateCreditAvailableAmount(creditInfo, new BigDecimal(sum));
    }

    /**
     * 授信额度通过事件刷新
     *
     * @param bank
     * @param uid
     * @param eventSource
     */
    public void updateCreditLimitByEventListener(String bank, String uid, String eventSource, String assetId) {
        try {
            if (bank != null && uid != null) {
                CreditAvailableLimitBo creditAvailableLimitBo = new CreditAvailableLimitBo();
                creditAvailableLimitBo.setUid(uid);
                creditAvailableLimitBo.setAssetId(assetId);
                creditAvailableLimitBo.setCreditOperateType(CreditOperateType.CREDIT_REFRESH);
                creditAvailableLimitBo.setAmount(BigDecimal.ZERO);
                log.info("bank:{},updateCreditLimitByEventListener发送可用额度变更事件：{}", bank, JSONObject.toJSONString(creditAvailableLimitBo));
                applicationContext.publishEvent(new CreditAvailableLimitEvent<>(bank, creditAvailableLimitBo));
            } else {
                log.warn("updateCreditLimitByEventListener发送可用额度变更事件失败 bank+uid为空 eventSource={}", eventSource);
            }
        } catch (CjjException e) {
            log.warn("updateCreditLimitByEventListener发送可用额度变更事件失败 bank+uid+eventSource数据={}", bank, uid, eventSource);
        }
    }
}
