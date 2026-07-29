package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.domain.bo.card.VerifyInfo;
import cn.caijiajia.paymentengine.domain.context.BindCardConfirmContext;
import cn.caijiajia.paymentengine.domain.context.Context;
import cn.caijiajia.paymentengine.service.card.ICommonChannelBindCardService;
import cn.caijiajia.paymentengine.service.card.IVerifyInfoService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * @description: 查询渠道结果
 * @author: wuqingwu
 * @create: 2022/05/21 13:26
 */
@Process(BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P220011)
public class CommonBindCardP220011ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private IVerifyInfoService verifyInfoService;
    @Autowired
    private ICommonChannelBindCardService commonChannelBindCardService;
    @Autowired
    private PaymentEngineConfigFunctions configFunctions;

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P220011;
    }

    @Override
    public void initFacts(ProcessContext<Context> processContext) {
        Map<String, Object> facts = processContext.getFacts();
        String uid = ((BindCardConfirmContext) processContext.getRequestParam()).getBindCardConfirmBo().getUid();
        if(configFunctions.checkCardToCustomercenterGrayUid(CommonConst.COMMON_BAND_CARD,uid)){
            //灰度内，走新客户中心流程
            facts.put(CommonConst.GRAY_CUSTOMERCENTER,true);
            return;
        }
        //灰度外，走card老流程
        facts.put(CommonConst.GRAY_CUSTOMERCENTER,false);
    }


    @Override
    public ProcessResult process(BindCardConfirmContext bindCardConfirmContext) {
        String verifySerial = bindCardConfirmContext.getBindCardConfirmBo().getVerifySerial();
        VerifyInfo verifyInfo = verifyInfoService.getByVerifySerial(verifySerial);
        if(!verifyInfo.getVerifyStatus().isFinishedStatus()){
            commonChannelBindCardService.queryBindCardResult(verifyInfo);
        }
        if(!verifyInfo.getVerifyStatus().isFinishedStatus()){
            return createPausedProcessResult("绑卡结果确认中");
        }
        return createSuccessProcessResult();
    }

}