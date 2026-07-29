package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.configuration.PaymentengineConfigs;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.context.BindCardApplyContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import cn.caijiajia.switchs.starter.core.SwitchContext;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

/**
 * @description: 准入校验
 * @author: wuqingwu
 * @create: 2021/11/30 17:11
 */

@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P110002)
public class CommonBindCardP110002ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private ICardTransService cardTransService;

    @Autowired
    private SwitchContext switchContext;

    @Autowired
    private PaymentengineConfigs configs;

    private static final String PAYMENTENGINE_EXT_LIMIT_SWITCH = "paymentengine_ext_limit_switch";

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_APPLY_NODE_P110002;
    }

    @Override
    public ProcessResult process(BindCardApplyContext bindCardApplyContext) {
        //检查扩展参数是否符合约定
        if(!checkExtKey(bindCardApplyContext.getBindCardApplyBo().getReqExtInfo())){
            bindCardApplyContext.setHbCode(HBCode.EXT_INFO_LIMIT_ERROR.getCode());
            throw PEExceptionUtils.newServerException(HBCode.EXT_INFO_LIMIT_ERROR);
        }
        CardTrans cardTrans = cardTransService.getByBizSerial(bindCardApplyContext.getBizSerial());
        if(cardTrans != null){
            bindCardApplyContext.setHbCode(HBCode.CARD_APPLY_REDUNDANCY.getCode());
            throw PEExceptionUtils.newServerException(HBCode.CARD_APPLY_REDUNDANCY);
        }
        bindCardApplyContext.getBindCardApplyBo().setTransSerial(IDUtils.genUUID());
        return createSuccessProcessResult();
    }

    private Boolean checkExtKey(Map<String, Object> reqExtInfo) {
        if(!BooleanUtils.isTrue(switchContext.getSwitch(PAYMENTENGINE_EXT_LIMIT_SWITCH,Boolean.class,false))
                || MapUtils.isEmpty(reqExtInfo)){
            return Boolean.TRUE;
        }
        List<String> bindCardExtLimitKeyList = configs.getBindCardExtLimitKeyList();
        for (Map.Entry<String, Object>  entry : reqExtInfo.entrySet()) {
            if(!bindCardExtLimitKeyList.contains(entry.getKey())){
                return Boolean.FALSE;
            }
        }
        return Boolean.TRUE;
    }
}
