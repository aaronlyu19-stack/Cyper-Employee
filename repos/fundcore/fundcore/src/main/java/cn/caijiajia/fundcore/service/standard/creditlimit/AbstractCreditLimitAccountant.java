package cn.caijiajia.fundcore.service.standard.creditlimit;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.creditlimit.CreditLimitAccountantContext;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;

/**
 * @desc ：授信额度 专业会计师
 * @auth ：mickey
 * @date ：2022/11/28
 **/
@Slf4j
public abstract class AbstractCreditLimitAccountant {


    @Autowired
    protected CreditInfoService creditInfoService;

    @Autowired
    protected StageService stageService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    public void calculate(CreditLimitAccountantContext context) {

        // 计算参数准备
        prepare(context);
        // 开始计算
        calculatingLimit(context);
        // 检查
        check(context);
        // 输出计算结果
        recordResult(context);
    }

    public void prepare(CreditLimitAccountantContext context) {
        CreditInfo creditInfo = this.creditInfoService.querySuccessCreditInfo(CreditInfoCondition.builder()
                .uid(context.getMUid()).bank(context.getMBank())
                .assetId(context.getAssetId()).build());
        if (null == creditInfo) {
            log.warn("用户授信成功记录不存在,{}", context.getMUid());
            throw new RuntimeException("用户授信成功记录不存在" + context.getMUid());
        }
        context.setPCreditInfo(creditInfo);
    }

    public void check(CreditLimitAccountantContext context) {
        Pair<Integer, Integer> oLimit2AvailableLimit = context.getOLimit2AvailableLimit();
        if (oLimit2AvailableLimit.getKey().intValue() < oLimit2AvailableLimit.getValue().intValue()) {
            log.warn("可用额度大于授信额度，{}", JSON.toJSONString(context));
            throw new RuntimeException("可用额度大于授信额度" + context.getMUid());
        }
    }

    public void calculatingLimit(CreditLimitAccountantContext context) {
        context.setOLimit2AvailableLimit(Pair.of(getCreditLimit(context), getCreditAvailableLimit(context)));
    }

    public void recordResult(CreditLimitAccountantContext context) {
        creditInfoService.updateLimitByAccountant(context.getPCreditInfo(), context.getOLimit2AvailableLimit().getKey(), context.getOLimit2AvailableLimit().getValue());
    }

    protected Integer getCreditAvailableLimit(CreditLimitAccountantContext context) {
        Integer lendingAmount = getLendingAmount(context);
        CreditInfo creditInfo = context.getPCreditInfo();

        int availableLimit = creditInfo.getCreditLimit() - lendingAmount;
        // 如果可用额度小于0，置0
        if (availableLimit < 0) {
            availableLimit = 0;
        }
        if (availableLimit > creditInfo.getCreditLimit()) {
            availableLimit = creditInfo.getCreditLimit();
        }
        return availableLimit;
    }

    protected Integer getLendingAmount(CreditLimitAccountantContext context) {
        List<StageOrder> stageOrders;
        if (StringUtils.isBlank(context.getPCreditInfo().getShareGroup())) {
            stageOrders = this.stageService.querySuccessStageOrdersByUid(context.getMUid());
        } else {
            List<String> assetIdList = standardGrayChecker.queryAssetIdByShareGroup(context.getMBank(), context.getPCreditInfo().getShareGroup());
            stageOrders = stageOrderService.getOrdersByUidAndAssetIdAndHbStatus(context.getMUid(), assetIdList, Arrays.asList(StagePlanStatusEnum.LENDING.name(), StagePlanStatusEnum.PAY_OFF.name()));
        }
        if (CollectionUtils.isEmpty(stageOrders)) {
            return 0;
        }
        Integer sumPrincipal = stageOrders.stream().filter(stageOrder -> StagePlanStatusEnum.LENDING.name().equals(stageOrder.getFundStatus()))
                .map(stageOrder -> {
                    List<StagePlan> stagePlans = this.stageService.queryStagePlansByStageOrderNo(stageOrder.getStageOrderNo());
                    if (CollectionUtils.isEmpty(stagePlans)) {
                        return stageOrder.getAmount();
                    } else {
                        return stagePlans.stream().filter(stagePlan -> StagePlanStatusEnum.LENDING.name().equals(stagePlan.getFundStatus())).mapToInt(StagePlan::getPrincipal).sum();

                    }
                }).reduce(Integer::sum).orElse(0);
        return sumPrincipal;
    }

    protected Integer getCreditLimit(CreditLimitAccountantContext context) {
        return context.getPCreditInfo().getCreditLimit();
    }
}
