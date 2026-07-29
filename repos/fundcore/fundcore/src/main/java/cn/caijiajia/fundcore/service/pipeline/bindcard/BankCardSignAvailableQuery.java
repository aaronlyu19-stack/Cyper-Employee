package cn.caijiajia.fundcore.service.pipeline.bindcard;

import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.TryBindCardResult;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BindCardErrorEnum;
import cn.caijiajia.fundcore.enums.SignStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.bindcard.BindCardService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.sensorsdata.SensorsDataService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 绑卡前，优先调用资方接口确认是否需要绑卡
 * Created by huangshimin on 2021-07-08.
 */
@Slf4j
@Service
public class BankCardSignAvailableQuery extends AutoNameProcess<BindCardBo> {

    private final static List<StatusEnum> SIGN_STATUS = Lists.newArrayList(StatusEnum.SUCCESS, StatusEnum.FAIL);

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private BindCardService bindCardService;
    @Autowired
    private SensorsDataService sensorsDataService;

    @Autowired
    private ValidationLogService validationLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> processContext, BindCardBo bindCardBo) {
        log.info("查询资方银行卡有效性，请求参数：{}", bindCardBo);

        TryBindCardReq tryBindCardReq = bindCardBo.getTryBindCardReq();

        TryBindCardResult tryBindCardResult = fundGatewayAdaptor.sendMsg(tryBindCardReq.getBank(), TransCodeEnum.SIGN_STATUS_QUERY,
                JSONObject.toJSONString(tryBindCardReq), TryBindCardResult.class);

        if (tryBindCardResult != null && SIGN_STATUS.contains(tryBindCardResult.getStatus())) {
            // 当天绑卡id号，用于下个接口请求使用
            tryBindCardReq.getExtParam().put("curBindCardId", tryBindCardResult.getAuthId());
            // 其他渠道绑卡成功，落库
            if(SignStatusEnum.SIGN_SUCCESS.equals(tryBindCardResult.getSignStatus())){
                validationLogService.insertSuccessValidationLog(tryBindCardReq);
            }
            bindCardBo.setTryBindCardResp(SignStatusEnum.SIGN_FAIL.equals(tryBindCardResult.getSignStatus()) ?
                    bindCardService.buildBindCardFailResp(BindCardErrorEnum.CARD_INVALID, tryBindCardResult.getRetMsg())
                    : bindCardService.buildBindCardSuccessResp(false));
            processContext.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, tryBindCardResult.getSignStatus().name());

            // 向神策发送失败消息
            if (!Objects.equals(StatusEnum.SUCCESS, tryBindCardResult.getStatus())) {
                sensorsDataService.sendTryBindCardFailedMsg(tryBindCardReq, tryBindCardResult);
            }

            return next();
        }

        return pause();
    }
}
