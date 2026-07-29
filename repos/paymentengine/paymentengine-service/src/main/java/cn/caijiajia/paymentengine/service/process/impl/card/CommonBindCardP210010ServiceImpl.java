package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.VerifyStatusEnum;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardConfirmBo;
import cn.caijiajia.paymentengine.domain.bo.card.VerifyInfo;
import cn.caijiajia.paymentengine.domain.bo.card.VerifyExtInfo;
import cn.caijiajia.paymentengine.domain.context.BindCardConfirmContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.card.IVerifyInfoService;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 流水验证
 * @author: wuqingwu
 * @create: 2021/12/06 14:09
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P210010)
public class CommonBindCardP210010ServiceImpl extends AbstractBizFlowServiceImpl {


    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_HANDLE_NODE_P210010;
    }
    @Autowired
    private ICardTransService cardTransService;
    @Autowired
    private IVerifyInfoService verifyInfoService;

    @Override
    public ProcessResult process(BindCardConfirmContext bindCardConfirmContext) {
        BindCardConfirmBo bindCardConfirmBo = bindCardConfirmContext.getBindCardConfirmBo();
        CardTrans cardTrans = cardTransService.getByTransSerial(bindCardConfirmBo.getTransSerial());
        if(cardTrans == null){
            bindCardConfirmContext.setHbCode(HBCode.SERIAL_NOT_EXIST_ERROR.getCode());
            throw PEExceptionUtils.newServerException(HBCode.SERIAL_NOT_EXIST_ERROR, bindCardConfirmBo.getTransSerial());
        }
        if(cardTrans.getTransStatus().isSuccessStatus()){
            bindCardConfirmContext.setHbCode(HBCode.SERIAL_ALREADY_FINISHED_ERROR.getCode());
            throw PEExceptionUtils.newServerException(HBCode.SERIAL_ALREADY_FINISHED_ERROR, bindCardConfirmBo.getTransSerial());
        }
        VerifyInfo verifyInfo = verifyInfoService.getByTransSerial(bindCardConfirmBo.getTransSerial());
        if(verifyInfo == null){
            bindCardConfirmContext.setHbCode(HBCode.SERIAL_NOT_EXIST_ERROR.getCode());
            throw PEExceptionUtils.newServerException(HBCode.SERIAL_NOT_EXIST_ERROR, bindCardConfirmBo.getTransSerial());
        }
        //更新控制流流水号
        VerifyExtInfo infoExtInfo = verifyInfo.fetchExtInfo();
        infoExtInfo.setBizControlSerial(bindCardConfirmContext.getBizControlSerial());
        verifyInfoService.updateByVerifySerial(VerifyInfo.builder()
                .verifySerial(verifyInfo.getVerifySerial())
                .submitAt(bindCardConfirmBo.getSubmitAt())
                .verifyCode(bindCardConfirmBo.getVerifyValue())
                .verifyStatus(VerifyStatusEnum.VERIFYING)
                .extInfo(infoExtInfo).build());

        bindCardConfirmBo.setUid(cardTrans.getUid());
        bindCardConfirmBo.setCardNo(cardTrans.getCardNo());
        bindCardConfirmBo.setCardType(cardTrans.getCardType());
        bindCardConfirmBo.setCertificateNo(cardTrans.getCertificateNo());
        bindCardConfirmBo.setCertificateType(cardTrans.getCertificateType());
        bindCardConfirmBo.setUserName(cardTrans.getUserName());
        bindCardConfirmBo.setBankMobile(cardTrans.getBankMobile());
        bindCardConfirmBo.setBankName(cardTrans.getBankName());
        bindCardConfirmBo.setAssetBank(cardTrans.getAssetBank());
        bindCardConfirmBo.setAssetId(cardTrans.getAssetId());
        bindCardConfirmBo.setTransChannel(cardTrans.getTransChannel());
        bindCardConfirmBo.setRequestSource(cardTrans.getRequestSource());
        bindCardConfirmBo.setVerifyToken(verifyInfo.getVerifyToken());
        bindCardConfirmBo.setVerifySerial(verifyInfo.getVerifySerial());
        bindCardConfirmBo.setSubSceneCode(cardTrans.getSubSceneCode());

        bindCardConfirmContext.setUid(cardTrans.getUid());
        return createSuccessProcessResult();
    }
}
