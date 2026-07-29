package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.citiccfc;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 个人信息提供授权书
 *
 * @author liuchenglong
 * @date 2021/12/23 下午3:41
 */
@Slf4j
@Service
public class CiticcfcGrxxtgsqsContractESignService implements IESignMsgSendService {
    @Autowired
    private ResourceMappingTool resourceMappingTool;

    @Override
    public EsignMsg encapsulateMsg(EsignConfig.BankEsignInfo bankEsignInfo, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String stageOrderNo = lendTransBo.getLendForm().getStageOrderNo();
        Map<String, Object> params = resourceMappingTool.selectResource(lendTransBo,
                Lists.newArrayList("contractNoNew", "signDay", "userName", "userIdNo"));
        params.put("orderNo",stageOrderNo);
        return EsignMsg.builder()
                .bizSerial(stageOrderNo)
                .borrowerUid(lendForm.getUid())
                .param(params)
                .templateCode(bankEsignInfo.getTemplateCode())
                .repair("false")
                .build();
    }
}
