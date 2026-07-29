package cn.caijiajia.lendengine.lendapply.service.adapter;

import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.TransStatusType;
import cn.caijiajia.lendengine.constant.TransType;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.producer.bo.TransLogMsg;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.impl.lendtrans.LendTransServiceImpl;
import cn.caijiajia.lendengine.service.lendtrans.LendTransExtend;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

/**
 * @author limingliang
 */
@Service
public class TransLogMsgAdapter {

    @Autowired
    private LendengineProducer lendengineProducer;

    @Autowired
    private LendengineFunctions functions;

    public void sendTransLogMsg(LendApplyCommitInput input, LendApplyBo lendApplyBo, CardBo lendCard, TransStatusType transStatusType) {
        if (sendMsgDisabled(lendApplyBo.fetchAccount().getBizType())) {
            return;
        }
        TransLogMsg transLogMsg = buildTransLogMsg(input, lendApplyBo, lendCard, transStatusType);
        sendTransLogMsg(JSON.toJSONString(transLogMsg));
    }

    public void sendTransLogMsg(LendApplyBo lendApplyBo, LendTransExtend lendTransExtend) {
        if (sendMsgDisabled(lendApplyBo.fetchAccount().getBizType())) {
            return;
        }
        Map<String, Object> map = LendTransServiceImpl.buildLendTransExtend(lendTransExtend);
        sendTransLogMsg(JSON.toJSONString(map));
    }

    private boolean sendMsgDisabled(BizTypeCode bizType) {
        return LeBizUtils.isDcp(bizType);
    }

    private void sendTransLogMsg(String transLogMsg) {
        lendengineProducer.sendTransLogMsg(transLogMsg);
    }

    private TransLogMsg buildTransLogMsg(LendApplyCommitInput input, LendApplyBo lendApplyBo, CardBo lendCard, TransStatusType transStatusType) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.Account account = lendApplyBo.fetchAccount();

        return TransLogMsg.builder()
                .amount(BizFlowFieldGetter.lendAmount(input, lendApplyBo))
                .businessType(BusinessTypeEnum.valueOf(functions.normalizeBizType(account.getBizType().name())))
                .cardBankName(Optional.ofNullable(lendCard).map(CardBo::getBankName).orElse(null))
                .cardNo(Optional.ofNullable(lendCard).map(CardBo::getCardNo).orElse(null))
                .transLogId(lendApplyBo.getLendApplyNo())
                .uid(input.getUid())
                .orderNo(lendApplyBo.getStageOrderNo())
                .transStatusType(transStatusType)
                .transType(TransType.MERCHANT_PAY)
                .lendType(BizFlowFieldGetter.lendType(input).name())
                .bank(lendRecordDataBo.getBank())
                .extField(lendApplyBo.getExtField())
                .orderDes(LEConstants.SYSTEM)
                .build();
    }

}
