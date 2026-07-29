package cn.caijiajia.fundcore.service.fundcore.obtaindata.impl;

import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.fundcore.bo.obtaindata.SparklingStrategyTransBo;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.SparklingStrategyService;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liuchenglong
 * @date 2021/12/31 下午5:12
 */
@Service
public class SparklingStrategyServiceImpl implements SparklingStrategyService {

    @Autowired
    private BizFlowFactory bizFlowFactory;

    private static final String BIZ_KEY = "fundCore_sparkling_strategy_obtain";

    private static final String SPARKLING_OBTAIN_TYPE = "sparklingObtainType";


    @Override
    public SparklingStrategyOutBo obtainSparklingStrategy(SparklingStrategyTransBo sparklingStrategyTransBo) {
        // 业务流请求参数
        BizFlowReq<SparklingStrategyTransBo> executeReq = new BizFlowReq<>();
        executeReq.setBizKey(BIZ_KEY);
        executeReq.setBizSerial(UUID.randomUUID().toString());

        Map<String, Object> facts = sparklingStrategyTransBo.getFacts();
        if (Objects.isNull(facts)) {
            facts = new HashMap<>(16);
        }
        facts.put(SPARKLING_OBTAIN_TYPE, sparklingStrategyTransBo.getBizSupport().name());
        // 数据输入项，与远程决策有关
        executeReq.setFacts(facts);

        executeReq.setRequestParam(sparklingStrategyTransBo);
        BizflowResp<SparklingStrategyTransBo> resp = bizFlowFactory.syncRunBizFlow(executeReq.getBizKey(), executeReq.getBizSerial(), executeReq.getFacts(), executeReq.getRequestParam());
        return resp.getRequestParam().getSparklingStrategyOutBo();
    }

    @Override
    public List<String> getRepayCheckItems(SparklingStrategyTransBo sparklingStrategyTransBo) {
        SparklingStrategyOutBo sparklingStrategyOutBo = obtainSparklingStrategy(sparklingStrategyTransBo);
        // 获取还款检查项
        List<SparklingStrategyOutBo.RepayCheckItem> repayCheckItemList = Optional.ofNullable(sparklingStrategyOutBo)
                .map(SparklingStrategyOutBo::getRepayCheckItems)
                .orElse(null);
        // 获取预还款的检查项
        return CollectionUtils.isEmpty(repayCheckItemList) ? new ArrayList<>() :
                repayCheckItemList.stream()
                        .filter(SparklingStrategyOutBo.RepayCheckItem::isEnableCheck)
                        .sorted(Comparator.comparing(SparklingStrategyOutBo.RepayCheckItem::getOrder))
                        .map(SparklingStrategyOutBo.RepayCheckItem::getCheckItem)
                        .collect(Collectors.toList());
    }
}
