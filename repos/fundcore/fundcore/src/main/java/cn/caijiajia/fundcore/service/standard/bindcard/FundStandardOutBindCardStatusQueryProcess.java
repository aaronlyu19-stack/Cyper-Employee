package cn.caijiajia.fundcore.service.standard.bindcard;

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
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.sensorsdata.SensorsDataService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 用于绑卡申请前，调用资方接口判断是否需要签约
 * <p>
 * Created by huangshimin on 2022-05-24.
 */
@Slf4j
@Service
public class FundStandardOutBindCardStatusQueryProcess extends AbstractStandardBizFlowProcess<BindCardBo> {


    @Autowired
    private BindCardService bindCardService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private SensorsDataService sensorsDataService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<BindCardBo> context, BindCardBo bindCardBo) {
        TryBindCardReq tryBindCardReq = bindCardBo.getTryBindCardReq();
        // 优先判断是否有这个接口
        if (fundGatewayAdaptor.getFundGwConfigByKey(tryBindCardReq.getBank(), TransCodeEnum.SIGN_STATUS_QUERY) != null) {
            TryBindCardResult tryBindCardResult = fundGatewayAdaptor.sendMsg(tryBindCardReq.getBank(), TransCodeEnum.SIGN_STATUS_QUERY,
                    JSONObject.toJSONString(tryBindCardReq), TryBindCardResult.class);

            bindCardBo.setTryBindCardResp(SignStatusEnum.SIGN_FAIL.equals(tryBindCardResult.getSignStatus()) ?
                    bindCardService.buildBindCardFailResp(BindCardErrorEnum.CARD_INVALID, tryBindCardResult.getRetMsg())
                    : bindCardService.buildBindCardSuccessResp(false));
            // 设置下一步
            context.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, tryBindCardResult.getSignStatus().name());

            // 向神策发送失败消息
            if (!Objects.equals(StatusEnum.SUCCESS, tryBindCardResult.getStatus())) {
                sensorsDataService.sendTryBindCardFailedMsg(tryBindCardReq, tryBindCardResult);
            }
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
