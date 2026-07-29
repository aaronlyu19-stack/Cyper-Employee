package cn.caijiajia.fundcore.service.fundcore.esign.push.fumin;

import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.zyxj.ZyxjWarrantyContractEsignService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

@Service
public class FuminWarranytyContractEsignService implements IESignMsgSendService {
    @Autowired
    private ZyxjWarrantyContractEsignService zyxjWarrantyContractEsignService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainCardService obtainCardService;


    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        EsignMsg esignMsg = zyxjWarrantyContractEsignService.encapsulateMsg(bankESignInfo, lendTransBo);
        Map<String, Object> param = esignMsg.getParam();
        StageOrder stageOrderNo = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getLendForm().getStageOrderNo());
        CardVo cardInfo = obtainCardService.getCardInfo(lendTransBo.getLendForm().getDebitCardNo());
        param.put("creditApplyNo", stageOrderNo.getStageOrderNo());
        param.put("repayCardName", cardInfo.getBankName());
        param.put("lendCardNo", cardInfo.getCardNo());
        param.put("contractNoNew", stageOrderNo.getLoanReceiptNo());
        param.put("signDay", new SimpleDateFormat("yyyy年MM月dd日").format(new Date()));
        return esignMsg;
    }
}
