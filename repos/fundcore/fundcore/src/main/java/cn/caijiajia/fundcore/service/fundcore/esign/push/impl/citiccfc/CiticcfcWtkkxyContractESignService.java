package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.citiccfc;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 委托扣款协议字段
 *
 * @Author wangjingyuan
 * @Date 2020/11/23 11:26 上午
 * @Version 1.0
 **/
@Service
public class CiticcfcWtkkxyContractESignService implements IESignMsgSendService {

    @Autowired
    private ResourceMappingTool resourceMappingTool;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankESignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendForm.getStageOrderNo();
        Map<String, Object> params = resourceMappingTool.selectResource(lendTransBo,
                Lists.newArrayList("contractNoNew", "signDay", "userName", "userIdNo"));
        params.put("orderNo",stageOrderNo);
        EsignMsg eSignMsg = EsignMsg.builder()
                .bizSerial(stageOrderNo)
                .borrowerUid(lendForm.getUid())
                .param(params)
                .templateCode(bankESignInfo.getTemplateCode())
                .repair("false").build();
        return eSignMsg;
    }
}
