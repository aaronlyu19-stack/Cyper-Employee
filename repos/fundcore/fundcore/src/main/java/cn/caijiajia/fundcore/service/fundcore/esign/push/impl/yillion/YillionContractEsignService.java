package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.yillion;

import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.esign.push.IESignMsgSendService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.ContractEsignSelector;
import cn.caijiajia.fundcore.util.LoanUseUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 亿联银行合同
 *
 * @Author wangjingyuan
 * @Date 2020-05-18 11:19
 * @Version 1.0
 **/
@Slf4j
@Service
public class YillionContractEsignService implements IESignMsgSendService {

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
        String loanUse = LoanUseUtils.getLoanUse(lendTransBo.getLendForm().getComUseType());
        exts.put("loanUse", Strings.isNullOrEmpty(loanUse) ? "个人消费" : loanUse);
        // 封装合同参数
        Map<String, Object> params = contractEsignSelector.select(templateCode, BankEnum.YILLION).build(lendTransBo, exts);

        return EsignMsg.builder().bizSerial(orderNo)
                .borrowerUid(uid)
                .param(params)
                .templateCode(templateCode)
                .repair("false")
                .build();
    }
}
