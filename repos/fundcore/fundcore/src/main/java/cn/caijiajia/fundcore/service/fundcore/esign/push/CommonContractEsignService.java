package cn.caijiajia.fundcore.service.fundcore.esign.push;

import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.ContractEsignSelector;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.builder.ContractBuilder;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CommonContractEsignService implements IESignMsgSendService {

    @Autowired
    private ContractEsignSelector contractEsignSelector;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        // 封装合同参数
        ContractBuilder contractBuilder = contractEsignSelector.selectBuilder(bankESignInfo.getTemplateCode());
        Map<String, Object> params = contractBuilder.build(lendTransBo);
        // 增加额外参数补充
        Map<String, Object> newParams = contractBuilder.build(lendTransBo, bankESignInfo.getTemplateCode());
        if (MapUtils.isNotEmpty(newParams)) {
            params.putAll(newParams);
        }
        return EsignMsg.builder().bizSerial(lendTransBo.getLendForm().getStageOrderNo())
                .borrowerUid(lendTransBo.getLendForm().getUid())
                .param(params)
                .templateCode(bankESignInfo.getTemplateCode())
                .useStep(bankESignInfo.getUseStep())
                .repair("false")
                .build();
    }
}
