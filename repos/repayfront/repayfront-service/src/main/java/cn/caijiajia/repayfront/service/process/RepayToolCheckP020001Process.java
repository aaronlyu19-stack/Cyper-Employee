package cn.caijiajia.repayfront.service.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.common.constant.SparklingParamsConstants;
import cn.caijiajia.repayfront.domain.bo.PayTypeStrategyRespBo;
import cn.caijiajia.repayfront.domain.bo.RepayToolContext;
import cn.caijiajia.repayfront.util.RepayFrontRouteConvertUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @description: 还款工具策略出参节点
 * @author: wuqingwu
 * @create: 2023/06/08 11:26
 */
@Slf4j
@Service("repayToolCheckP020001")
public class RepayToolCheckP020001Process extends BaseBizFlowProcess<RepayToolContext> {
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayToolContext> processContext, RepayToolContext repayToolContext) {
        Map<String, Object> facts = processContext.getFacts();
        try {
            if(facts.get(SparklingParamsConstants.PAY_TYPE_LIST) != null){
                List<PayTypeStrategyRespBo> strategyRespBoList = JSON.parseArray(JSON.toJSONString(facts.get(SparklingParamsConstants.PAY_TYPE_LIST)) , PayTypeStrategyRespBo.class);
                repayToolContext.setStrategyRespBoList(strategyRespBoList);
                Boolean recommendSetFold = RepayFrontRouteConvertUtils.toBoolean(facts.get(SparklingParamsConstants.RECOMMEND_SET_FOLD));
                Boolean otherSetFold = RepayFrontRouteConvertUtils.toBoolean(facts.get(SparklingParamsConstants.OTHER_SET_FOLD));
                repayToolContext.setRecommendSetFold(recommendSetFold == null ? Boolean.FALSE : recommendSetFold);
                repayToolContext.setOtherSetFold(otherSetFold == null ? Boolean.TRUE : otherSetFold);
                return createSuccessProcessResult();
            }
            repayToolContext.setRecommendSetFold(Boolean.FALSE);
            repayToolContext.setOtherSetFold(Boolean.TRUE);
            repayToolContext.setStrategyRespBoList(clcDefaultPayType());
        } catch (Exception e){
            repayToolContext.setRecommendSetFold(Boolean.FALSE);
            repayToolContext.setOtherSetFold(Boolean.TRUE);
            repayToolContext.setStrategyRespBoList(clcDefaultPayType());
            log.warn("repayToolCheckP020001节点执行异常:" + e.getMessage());
        }
        return createSuccessProcessResult();
    }

    private List<PayTypeStrategyRespBo> clcDefaultPayType() {
        return Lists.newArrayList(PayTypeStrategyRespBo.builder()
                .payType(PayType.DEBIT_CARD.name())
                .payTypeName(PayType.DEBIT_CARD.getCaption())
                .groupFlag(Constants.RECOMMEND_SET)
                .defaultChosen(true)
                .cardNum(1)
                .grayShow(false)
                .supportShow(true)
                .payTypeSeqNo(1)
                .cover(false)
                .build());
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
