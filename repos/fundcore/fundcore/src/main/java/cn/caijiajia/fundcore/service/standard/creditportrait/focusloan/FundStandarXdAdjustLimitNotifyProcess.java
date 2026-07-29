package cn.caijiajia.fundcore.service.standard.creditportrait.focusloan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditPortraitResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundgw.CreditLimitAdjustReq;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.monitor.LogMonitorEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.LogMonitorUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 调额场景下，无需授信，需调用小贷进行通知，需要通知小贷协议
 *
 * @author 黄士民
 * @date 2024/10/4 10:10
 */
@Slf4j
@Service
public class FundStandarXdAdjustLimitNotifyProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private CreditInfoService creditInfoService;



    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 判断是否已经执行过调额请求
        if (lendTransBo.getLendProcess().getCreditPortraitResult() != null) {
            // 设置失败,表明已经请求过
            log.info("{} 已存在该调额申请记录", lendTransBo.getBizSerial());
            return createSuccessProcessResult();
        }
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.FILE_PATH, lendTransBo.getDstPath());
        dataJson.put(GwParamKeyConstant.CONTRACT_INFO, lendTransBo.getContractNames());
        dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
        CreditLimitAdjustReq creditLimitAdjustReq = CreditLimitAdjustReq.builder()
                .applyNo(lendTransBo.getLendProcess().getPortraitApplyNo())
                .creditInfo(creditInfo)
                .dataJson(dataJson)
                .build();

        CreditPortraitResult resp = fundGatewayAdaptor.sendMsg(lendForm.getBank(),
                TransCodeEnum.PROMOTE_APPLY, JSONObject.toJSONString(creditLimitAdjustReq), CreditPortraitResult.class);


        if (resp == null || !BIZ_FINALLY_STATUS.contains(resp.getStatus())) {
            LogMonitorUtil.monitor(LogMonitorEnum.FOCUS_LOAN_XD_CREDIT_LIMIT_ADJUST_NOTIFY_XD_FAIL, lendTransBo.getUid());
            return createPausedProcessResult("账户额度调整通知失败，待重试");
        }

        lendTransBo.getLendProcess().setCreditPortraitResult(resp);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
