package cn.caijiajia.fundcore.service.standard.lend.spd;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleInfoBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.LendResultStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
/**
 * @author admin
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_AFTER_PERSONALIZATION)
public class FundStandardOutSpdLendFailReturnApplyProcess extends AbstractStandardBizFlowProcess<LendTransBo> {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private TransLogService transLogService;
    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        // 用户ID
        String uid = lendForm.getUid();
        // 订单号
        String orderNo = lendForm.getStageOrderNo();
        // 支持的银行
        String bank = lendForm.getBank();
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        if (MapUtils.isNotEmpty(lendResult.getLendExtParam()) &&
                lendResult.getLendExtParam().containsKey("directFail")) {
            log.info("该失败订单无需红冲,直接失败！订单号：{}，放款结果：{}", orderNo, JSONObject.toJSONString(lendResult));
            return createSuccessProcessResult();
        }
        CreditApplyResult creditResult = lendTransBo.getLendProcess().getCreditResult();
        String applyNo = lendTransBo.getLendProcess().getApplyNo();
        Date lendApplyTime = new Date();
        QuotaHandleInfoBo quotaHandleInfoBo = QuotaHandleInfoBo.builder()
                .applyNo(applyNo)
                .creditContractNo(creditResult != null ? creditResult.getCreditContractNo() : null)
                .orderNo(lendForm.getStageOrderNo())
                .useAmt(lendForm.getAmount()).uid(uid).bank(bank).dataJson(lendTransBo.getDataJson())
                .entrustDt(lendTransBo.getLendProcess().getEntrustDt())
                .creditApplyNo(lendTransBo.getLendProcess().getCreditApplyNo())
                .transferReq(lendTransBo.getTransferSeq())
                .creditContractInfo(lendTransBo.getCreditContractInfo())
                .applyDt(lendApplyTime)
                .lendForm(lendTransBo.getLendForm())
                .lendProcessParam(lendTransBo.getLendProcess())
                .build();
        lendTransBo.getLendProcess().setLendApplyTime(lendApplyTime);
        QuotaHandleResult quotaHandleResult = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.LEND_RETURN_APPLY, JSONObject.toJSONString(quotaHandleInfoBo), QuotaHandleResult.class);
        if (quotaHandleResult == null) {
            return createPausedProcessResult("浦发借款回退红冲异常，请重试",true);
        }
        if (StatusEnum.SUCCESS.equals(quotaHandleResult.getStatus())) {
            log.info("浦发借款回退红冲成功：{}", JSONObject.toJSONString(quotaHandleResult));
            TransLog translog = transLogService.getByOrderNoAndType(lendForm.getStageOrderNo(), TransType.LEND.toString());
            if(translog != null){
                TransLog updateTransLog = new TransLog();
                updateTransLog.setMessage("浦发借款回退红冲成功");
                updateTransLog.setRespCode(LendResultStatusEnum.HTHC.getCode());
                transLogService.updateTransLogByBizSerial(updateTransLog, translog.getBizSerial());
            }
            return createSuccessProcessResult();
        }
        return createPausedProcessResult("浦发借款回退红冲未成功，请重试",true);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
