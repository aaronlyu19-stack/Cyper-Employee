package cn.caijiajia.fundcore.service.standard.lend.focusloan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.monitor.LogMonitorEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.service.fundcore.common.LendLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.LogMonitorUtil;
import cn.caijiajia.lendengine.common.req.QueryLendRecordReq;
import cn.caijiajia.lendengine.common.resp.OrderInfoResp;
import cn.caijiajia.lendengine.feignclient.LendViewFeignClient;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 通知小贷贷中审核结果，一般为失败
 *
 * @author 黄士民
 * @date 2024/9/4 11:38
 */
@Slf4j
@Service
public class FundStandardFbpXdLendResultNotifyProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ObtainCardService obtainCardService;

    @Autowired
    private LendViewFeignClient lendViewFeignClient;

    @Autowired
    private LendLogService lendLogService;

    /**
     * LE放款终态code
     */
    private static final List<String> LE_LEND_FINALLY_KEY = Lists.newArrayList("lent", "lendFailed","rejected");

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        try {
            boolean leAuditResult = getLEAuditResult(lendTransBo);

            if (!leAuditResult) {
                return createPausedProcessResult("订单未到终态，hold住");
            }

            StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNoAndFund(lendForm.getStageOrderNo(), BankEnum.FOCUS_PETTY_LOAN.name());

            JSONObject paramJson = buildRequestParam(lendTransBo, order);

            QuotaHandleResult result = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(),
                    TransCodeEnum.LEND_RESULT_NOTIFY, paramJson.toJSONString(), QuotaHandleResult.class);

            if (result != null && BIZ_FINALLY_STATUS.contains(result.getStatus())) {
                return createSuccessProcessResult();
            }
            LogMonitorUtil.monitor(LogMonitorEnum.FOCUS_LOAN_XD_LEND_NOTIFY_XD_FAIL, order.getStageOrderNo());
        } catch (Exception e) {
            log.warn("获取LE审核结果失败！{}", e.getMessage());
        }
        return createPausedProcessResult("通知小贷贷中审核未成功，待重试");
    }

    /**
     * 获取LE审核结果，这边只要订单有了结果就通知小贷。包含成功或失败
     *
     * @param lendTransBo lendTransBo
     */
    private boolean getLEAuditResult(LendTransBo lendTransBo) {
        StageOrder order = stageOrderService.getStageOrderByOrderAndFund(lendTransBo.getStageOrderNo(), BankEnum.FOCUS_PETTY_LOAN.name());
        OrderInfoResp orderInfoResp = lendViewFeignClient.lendOrderInfoQuery(QueryLendRecordReq.builder()
                .orderNo(lendTransBo.getStageOrderNo())
                .build());
        if (orderInfoResp == null) {
            return false;
        }
        if (order != null && LE_LEND_FINALLY_KEY.contains(orderInfoResp.getApplyStatus())) {
            order.setInterestRate(orderInfoResp.getAnnualFeeRate());
            order.setLendCardNo(orderInfoResp.getLendCardNo());
            order.setBizDate(new Date());
            OrderExtendBo extend = new OrderExtendBo();
            if (StringUtils.isNotBlank(order.getExtend())) {
                extend = stageOrderService.parseExtendToObject(order.getId(), order.getExtend());
            }
            extend.setComUseType(orderInfoResp.getComUseType());
            extend.setAuditTime(orderInfoResp.getAuditTime());
            order.setExtend(JSONObject.toJSONString(extend));
            lendLogService.updateOrderToFailed(order, RejectPhaseEnum.LEND_FAILED_OUT.name());
            return true;
        }
        return false;
    }

    /**
     * 构建网关请求参数
     *
     * @param lendTransBo
     * @param order
     * @return
     */
    private JSONObject buildRequestParam(LendTransBo lendTransBo, StageOrder order) {
        CardVo cardInfo = obtainCardService.getCardInfo(order.getLendCardNo());

        JSONObject paramJson = new JSONObject();
        paramJson.put(GwParamKeyConstant.APPLY_NO, lendTransBo.getLendApplyNo());
        // 上传sftp目的路径
        paramJson.put(GwParamKeyConstant.FILE_PATH, lendTransBo.getDstPath());
        paramJson.put(GwParamKeyConstant.STAGE_ORDER, order);
        // 上传的协议名称
        paramJson.put(GwParamKeyConstant.CONTRACT_INFO, lendTransBo.getContractNames());
        paramJson.put(GwParamKeyConstant.CARD_INFO, cardInfo);

        paramJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());


        return paramJson;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
