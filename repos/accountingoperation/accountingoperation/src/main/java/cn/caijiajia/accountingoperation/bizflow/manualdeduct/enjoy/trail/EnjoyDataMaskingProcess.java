package cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.trail;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.AbstractEnjoyManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy.EnjoyTrailResp;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.EnjoyBizFlowNodeEnum;
import cn.caijiajia.accountingoperation.service.impl.querycard.AoCardServiceImpl;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description: 试算流程-信息脱敏-节点
 * @author: xiajiyun
 * @createDate: 2021-12-09 4:07 下午
 */
@Slf4j
@Service("enjoyDataMaskingProcess")
public class EnjoyDataMaskingProcess extends AbstractEnjoyManualDeductBizFlowService<EnjoyManualDeductContext> {

    @Override
    public ProcessResult process(ProcessContext<EnjoyManualDeductContext> processContext, EnjoyManualDeductContext enjoyManualDeductContext) {
        log.info("试算流程-信息脱敏-节点, enjoyDataMaskingProcess = {}, enjoyManualDeductContext = {}", processContext.getBizSerial(), JSON.toJSONString(enjoyManualDeductContext));
        EnjoyTrailResp trailResp = enjoyManualDeductContext.getTrailResp();
        List<EnjoyTrailResp.Card> cardVoList = trailResp.getCardVoList();
        if (CollectionUtils.isNotEmpty(cardVoList)) {
            cardVoList.forEach(card -> {
                if (StringUtils.isNotBlank(card.getCardNo())) {
                    card.setCardNo(AoCardServiceImpl.maskCardNo(card.getCardNo()));
                }
            });
        }
        return createSuccessProcessResult();
    }

    @Override
    protected EnjoyBizFlowNodeEnum getCurrentBizFlowNode() {
        return EnjoyBizFlowNodeEnum.enjoyDataMaskingProcess;
    }
}
