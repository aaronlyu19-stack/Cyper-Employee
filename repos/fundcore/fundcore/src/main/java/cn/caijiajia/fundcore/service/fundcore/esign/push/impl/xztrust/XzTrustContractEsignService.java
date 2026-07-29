package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.xztrust;

import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.ContractEsignSelector;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
public class XzTrustContractEsignService implements IESignMsgSendService {
    @Autowired
    private ContractEsignSelector contractEsignSelector;
    @Autowired
    private Configs configs;

    /**
     * 封装ESign推送消息
     *
     * @param bankESignInfo
     * @param lendTransBo
     * @return
     */
    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        // 订单号
        String orderNo = lendTransBo.getLendForm().getStageOrderNo();
        // 用户ID
        String uid = lendTransBo.getLendForm().getUid();
        // ESign模板code
        String templateCode = bankESignInfo.getTemplateCode();
        // 扩展字段
        Map<String, Object> exts = Maps.newHashMap();
        // 封装合同参数 BankEnum.XZTRUST
        Map<String, Object> params = contractEsignSelector.select(templateCode, BankEnum.XZTRUST).build(lendTransBo, exts);

        return EsignMsg.builder().bizSerial(orderNo)
                .borrowerUid(uid)
                .param(params)
                .templateCode(templateCode)
                .repair(getRepair(lendTransBo))
                .build();
    }

    private String getRepair(LendTransBo lendTransBo) {
        if (lendTransBo.getDataJson().containsKey("esignType")) {
            if (lendTransBo.getDataJson().getString("esignType").equals("reFile")) {
                return "true";
            }
        }
        return "false";
    }
}
