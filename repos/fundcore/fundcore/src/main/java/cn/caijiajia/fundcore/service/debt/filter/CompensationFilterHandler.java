package cn.caijiajia.fundcore.service.debt.filter;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundIncomePushRuleModule;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.debt.DebtOrderFilterHandler;
import cn.caijiajia.fundcore.service.debt.DebtTransferContext;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 判断是否有代偿中 或 临近代偿的订单
 */
@Service
public class CompensationFilterHandler implements DebtOrderFilterHandler {

    @Autowired
    private Configs configs;

    @Override
    public boolean supports(List<String> debtAssetIdList, String assetId) {
        return debtAssetIdList.contains(assetId);
    }

    /**
     * 判断是否代偿中或临近代偿
     * @param context 债转订单过滤上下文
     * @return false则排除该订单
     */
    @Override
    public boolean handle(DebtTransferContext context) {
        Map debtConfig = JSON.parseObject(configs.getBankProperties().get(context.getStageOrder().getFund())
                .get("debtConfig").toString(), Map.class);
        int overDueDay = (int) Optional.ofNullable(debtConfig.get("overDueDay")).orElse(0);
        // 用户未还款，且逾期天数小于截止推送日， 则返回true 标识满足债转
        Optional<RepayPlanItemBo> optional = context.getOriginRepayPlanItemBoList().stream()
                .filter(item -> ClearingRepayPlanStatusEnum.NOT_REPAY.getCode() == item.getHbStatus())
                .min(Comparator.comparing(RepayPlanItemBo::getStageNo));
        return optional.filter(repayPlanItemBo -> DateUtils.betweenDays(new Date(), repayPlanItemBo.getAgreedRepayDate()) <= overDueDay)
                .isPresent();

    }

    @Override
    public int getOrder() {
        return 50;
    }
}
