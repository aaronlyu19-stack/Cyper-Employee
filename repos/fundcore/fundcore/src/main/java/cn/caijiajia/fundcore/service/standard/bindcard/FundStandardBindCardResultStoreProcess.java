package cn.caijiajia.fundcore.service.standard.bindcard;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.ConfirmBindCardResult;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.BindCardErrorEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.bindcard.BindCardService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/**
 * 绑卡结果入库
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardBindCardResultStoreProcess extends AbstractStandardBizFlowProcess<BindCardBo> {

    @Autowired
    private ValidationLogService validationLogService;

    @Autowired
    private BindCardService bindCardService;

    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<BindCardBo> processContext, BindCardBo bindCardBo) {
        try {
            ConfirmBindCardReq confirmBindCardReq = bindCardBo.getConfirmBindCardReq();
            ValidationLog vLog = validationLogService.queryValidationLog(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
            ConfirmBindCardResult result = bindCardBo.getConfirmBindCardResult();
            bindCardBo.setConfirmBindCardResp(bindCardService.buildConfirmBindCardResp(processContext.getBizSerial(), result, vLog));

            operatorDataBaseFactory.findConcreteService(bindCardBo.getBank()).doAfterBindCardSuccess(processContext);

            boolean bindCardWaitingNotify = Optional.ofNullable(processContext.getFacts()).filter(map -> map.containsKey(DecisionInputConstant.FACT_FUND_STANDARD_WATING_BIND_CARD_NOTIFY))
                    .map(map -> Boolean.parseBoolean(String.valueOf(map.get(DecisionInputConstant.FACT_FUND_STANDARD_WATING_BIND_CARD_NOTIFY))))
                    .orElse(false);

            if(bindCardWaitingNotify){
                bindCardBo.setConfirmBindCardResp(bindCardService.buildConfirmBindCardResp(result, vLog));
            }

            // 判断是否需要同步资方协议号
            if (result != null && StringUtils.isNotBlank(result.getNeedSyncFundContractNo()) && Objects.equals(YesNoEnum.YES.name(), result.getNeedSyncFundContractNo())) {
                processContext.addFact(DecisionInputConstant.FACT_CONTRACT_NO_SYNC, YesNoEnum.YES);
            }

            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("更新绑卡结果失败", e);
            return createPausedProcessResult("更新绑卡结果失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
