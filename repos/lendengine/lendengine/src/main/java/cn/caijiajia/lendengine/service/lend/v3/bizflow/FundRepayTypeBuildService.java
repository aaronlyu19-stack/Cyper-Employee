package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 构建资方的还款方式
 *
 * @author fuxiaofei
 * at 2022/7/14 10:14 上午
 */
@Slf4j
@Service
public class FundRepayTypeBuildService extends BizFlowLendService {

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private Configs configs;

    @Override
    public String getBizNodeName() {
        return "资方还款方式构建节点";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.FUND_REPAY_TYPE_BUILD, context.getLendRouteBoV3().getUid(), configs.getFunGraySwitchNew())) {
            // 初始化productCd和还款方式的对应
            initRepayTypeProductCdMap(context);
            // 通过productCd构建资方支持的借款方案
            LendRouteV3Utils.buildFundRepayTypesByProductCd(context, fundConfigService);
        }
        return createSuccessProcessResult();
    }

    private void initRepayTypeProductCdMap(LendRouteContextV3 context) {
        Map<String, String> repayTypeProductCdMap = context.getLendRouteBoV3().fetchRepayTypeProductCdMap();
        LendRouteV3Bo lendRouteBoV3 = context.getLendRouteBoV3();
        // 预借款和轮询，只构建当前还款方式对应的productCd
        if (LeBizUtils.lendRoutePreLend(lendRouteBoV3) || LendRouteWayEnum.POLL == lendRouteBoV3.getLendRouteWay()) {
            String productCd = lendRouteBoV3.getProductCd();
            repayTypeProductCdMap.put(lendRouteBoV3.getRepayType(), productCd);
            return;
        }
        context.getCustomerStrategyV3Bo().getProcessRepayTypes().forEach(x -> {
            repayTypeProductCdMap.put(x.getRepayTypCode(), x.getProductCd());
        });
    }

}
