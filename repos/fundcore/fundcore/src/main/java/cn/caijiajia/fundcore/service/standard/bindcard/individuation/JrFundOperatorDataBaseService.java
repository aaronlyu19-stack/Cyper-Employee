package cn.caijiajia.fundcore.service.standard.bindcard.individuation;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.SupportBankListResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 极融扩展处理类
 *
 * @author lv
 */
@Slf4j
@Service
public class JrFundOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private ValidationLogService validationLogService;

    @Autowired
    private JrFundOperatorDataBaseService jrFundOperatorDataBaseService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    /**
     * 绑卡前，判断当前传入的卡号是否与绑卡表中最新的卡号一致，如果不一致，还需要调用资方绑卡接口
     *
     * @param context
     */
    @Override
    public void doBeforeTryBindCard(ProcessContext context) {
        BindCardBo bindCardBo = (BindCardBo) context.getRequestParam();
        TryBindCardReq tryBindCardReq = bindCardBo.getTryBindCardReq();
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(tryBindCardReq.getUid()).bank(tryBindCardReq.getBank())
                .assetId(tryBindCardReq.getBank()).build());
        if(creditInfo != null){
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("creditInfo",creditInfo);
            SupportBankListResult result =  fundGatewayAdaptor.sendMsg(tryBindCardReq.getBank(), TransCodeEnum.SUPPORT_BANKLIST_QUERY, jsonObject.toJSONString(), SupportBankListResult.class);
            if (result != null && StatusEnum.SUCCESS == result.getStatus()){
                if (!CollectionUtils.isEmpty(result.getSupportBankList())) {
                    log.info("jrfund-doBeforeTryBindCard,{},{},{}",tryBindCardReq.getOpenBank(),tryBindCardReq.getUid(),JSONObject.toJSONString(result.getSupportBankList()));
                    List<String> collect = result.getSupportBankList().stream().map(bankInfo -> bankInfo.getBankName()).collect(toList());
                    if(!collect.contains(tryBindCardReq.getOpenBank()) && collect.stream().noneMatch(o->o.contains(tryBindCardReq.getOpenBank()))){
                        context.addFact(DecisionInputConstant.FACT_FUND_STANDARD_SUPPORT_BIND_CARD_FLAG, Boolean.FALSE);
                    }
                }
            }
        }
        context.addFact(DecisionInputConstant.FACT_FUND_STANDARD_RE_TRY_BIND_CARD, Boolean.TRUE);
    }

    /**
     * 绑卡成功后，将最新绑定的卡设置为默认卡
     * @param context
     */
    @Override
    public void doAfterBindCardSuccess(ProcessContext context) {
        BindCardBo bindCardBo = (BindCardBo) context.getRequestParam();
        ConfirmBindCardReq confirmBindCardReq = bindCardBo.getConfirmBindCardReq();
        ValidationLog vLog = validationLogService.queryValidationLog(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());

        // 如果绑卡成功，清除老的默认卡，设置当期卡为默认卡
        if (ValidationLogStatus.SUCCESS.toString().equals(vLog.getStatus())) {
            jrFundOperatorDataBaseService.updateCardOriginalStatus(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
        }else if(StatusEnum.PROCESS.toString().equals(vLog.getStatus())){
            context.addFact(DecisionInputConstant.FACT_FUND_STANDARD_WATING_BIND_CARD_NOTIFY, Boolean.TRUE);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateCardOriginalStatus(String uid, String cardNo) {
        validationLogService.clearDefaultCardOriginal(uid);
        validationLogService.updateDefaultCardOriginal(uid, cardNo);
    }

    @Override
    public String getBank() {
        return BankEnum.JRFUND.name();
    }
}
