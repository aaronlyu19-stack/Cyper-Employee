package cn.caijiajia.fundcore.service.gateway.fundgw.callback;

import cn.caijiajia.fundcore.bo.guarantor.GuarantorCreditApplyReqBo;
import cn.caijiajia.fundcore.bo.guarantor.GuarantorCreditQueryReqBo;
import cn.caijiajia.fundcore.bo.guarantor.GuarantorLoanApplyReqBo;
import cn.caijiajia.fundcore.bo.guarantor.GuarantorLoanQueryReqBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 担保方授信/放款回调处理
 * <p>
 * 承接长银消金（changyincfc）在授信和放款流程中对担保方的调用，
 * 接收申请后落 trans_log 记录，查询接口根据流水号查 trans_log 返回状态。
 * </p>
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GuarantorFundgwCallbackService implements FundGatewayCallbackService {

    /** 担保方 interfaceId 前缀 */
    private static final String INTERFACE_ID_PREFIX = "changyincfc.guarantor.";

    private static final List<String> GUARANTOR_INTERFACE_IDS = Arrays.asList(
            "changyincfc.guarantor.creditApply",
            "changyincfc.guarantor.creditQuery",
            "changyincfc.guarantor.loanApply",
            "changyincfc.guarantor.loanQuery"
    );

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public boolean canHandle(GateWayMessageRequest request) {
        String interfaceId = request.getInterfaceId();
        return GUARANTOR_INTERFACE_IDS.contains(interfaceId);
    }

    @Override
    public String handle(GateWayMessageRequest request, Map<String, String> headerMap) {
        String interfaceId = request.getInterfaceId();
        String messageBody = request.getMessageBody();
        log.info("GuarantorFundgwCallbackService.handle() interfaceId:{}, body:{}", interfaceId, messageBody);
        try {
            JSONObject bodyJson = JSONObject.parseObject(messageBody);

            DbKeyThreadlocalStore.setBankThreadLocal(bodyJson.getString("bank"));

            String action = interfaceId.substring(INTERFACE_ID_PREFIX.length());

            switch (action) {
                case "creditApply":
                    return handleCreditApply(bodyJson);
                case "creditQuery":
                    return handleCreditQuery(bodyJson);
                case "loanApply":
                    return handleLoanApply(bodyJson);
                case "loanQuery":
                    return handleLoanQuery(bodyJson);
                default:
                    log.warn("未知的担保方接口:{}", interfaceId);
                    return buildErrorResponse("未知的接口类型");
            }
        } catch (Exception e) {
            log.error("担保方接口处理异常, interfaceId:{}", interfaceId, e);
            return buildErrorResponse("处理异常:" + e.getMessage());
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 授信申请：落 trans_log + 返回审核中（幂等）
     */
    private String handleCreditApply(JSONObject bodyJson) {
        GuarantorCreditApplyReqBo req = bodyJson.getJSONObject("notifyReq").toJavaObject(GuarantorCreditApplyReqBo.class);
        String applCde = req.getApplCde();

        // 幂等检查：按 biz_serial + trans_type 查询是否已存在
        TransLog existing = transLogService.findTransLogByBizSerial(applCde, TransType.GUARANTOR_CREDIT.name());
        if (existing != null) {
            log.info("担保方授信申请幂等命中, applCde:{}, guarApplSeq:{}", applCde, existing.getTransSerial());
            return buildCreditResp(applCde, existing.getTransSerial(), "01", "接收成功", "03");
        }

        String guarApplSeq = UUID.randomUUID().toString().replace("-", "");

        TransLog transLog = new TransLog();
        transLog.setTransSerial(guarApplSeq);
        transLog.setBizSerial(applCde);
        transLog.setTransType(TransType.GUARANTOR_CREDIT.name());
        transLog.setSubTransType("APPLY");
        transLog.setName(req.getCustName());
        transLog.setAmount(yuanToFen(req.getAdviceGuarAmt()));
        transLog.setResult(TransResultStatus.UNKNOWN.name());
        transLog.setMessage("担保方授信申请接收成功");
        transLog.setRespInfo(bodyJson.toJSONString());

        transLogService.insertSelective(transLog);
        log.info("担保方授信申请落库成功, applCde:{}, guarApplSeq:{}", applCde, guarApplSeq);

        return buildCreditResp(applCde, guarApplSeq, "01", "接收成功", "03");
    }

    /**
     * 授信查询：查 trans_log + 返回成功/掉单
     */
    private String handleCreditQuery(JSONObject bodyJson) {
        GuarantorCreditQueryReqBo req = bodyJson.getJSONObject("notifyReq").toJavaObject(GuarantorCreditQueryReqBo.class);
        String applCde = req.getApplCde();

        TransLog transLog = null;
        // 优先用 guarApplSeq（trans_serial 主键）查
        if (StringUtils.isNotBlank(req.getGuarApplSeq())) {
            transLog = transLogService.selectByPrimaryKey(req.getGuarApplSeq());
        }
        // 其次用 applCde（biz_serial）+ trans_type 查
        if (transLog == null) {
            transLog = transLogService.findTransLogByBizSerial(applCde, TransType.GUARANTOR_CREDIT.name());
        }

        if (transLog == null) {
            log.info("担保方授信查询未找到记录, applCde:{}, guarApplSeq:{}", applCde, req.getGuarApplSeq());
            return buildCreditResp(applCde, null, null, null, "99");
        }

        // 查询到记录，仅首次（非终态）置为成功，已是 SUCCESS 则跳过无谓更新
        if (!TransResultStatus.SUCCESS.name().equals(transLog.getResult())) {
            TransLog updateLog = new TransLog();
            updateLog.setTransSerial(transLog.getTransSerial());
            updateLog.setResult(TransResultStatus.SUCCESS.name());
            updateLog.setMessage("担保方授信查询成功");
            transLogService.updateByPrimaryKeySelective(updateLog);
            log.info("担保方授信查询成功并更新状态, applCde:{}, guarApplSeq:{}", applCde, transLog.getTransSerial());
        }

        return buildCreditResp(applCde, transLog.getTransSerial(), null, null, "01");
    }

    /**
     * 放款申请：落 trans_log + 返回审核中（幂等），parent_serial 关联授信
     */
    private String handleLoanApply(JSONObject bodyJson) {
        GuarantorLoanApplyReqBo req = bodyJson.getJSONObject("notifyReq").toJavaObject(GuarantorLoanApplyReqBo.class);
        String loanCde = req.getLoanCde();

        // 校验订单是否存在：用 outLoanSeq 查 stage_order.trans_serial
        StageOrder stageOrder = stageOrderService.getStageOrderByTransSerial(req.getOutLoanSeq());
        if (stageOrder == null) {
            log.warn("担保方放款申请对应订单不存在, loanCde:{}, outLoanSeq:{}", loanCde, req.getOutLoanSeq());
            return buildLoanResp(loanCde, null, "01", "订单不存在", "99");
        }

        // 幂等检查
        TransLog existing = transLogService.findTransLogByBizSerial(loanCde, TransType.GUARANTOR_LOAN.name());
        if (existing != null) {
            log.info("担保方放款申请幂等命中, loanCde:{}, guarLoanSeq:{}", loanCde, existing.getTransSerial());
            return buildLoanResp(loanCde, existing.getTransSerial(), "01", "接收成功", "03");
        }

        String guarLoanSeq = UUID.randomUUID().toString().replace("-", "");

        TransLog transLog = new TransLog();
        transLog.setTransSerial(guarLoanSeq);
        transLog.setBizSerial(loanCde);
        transLog.setTransType(TransType.GUARANTOR_LOAN.name());
        transLog.setSubTransType("APPLY");
        transLog.setName(req.getCustName());
        transLog.setAmount(yuanToFen(req.getLoanAmt()));
        transLog.setParentSerial(req.getGuarApplSeq());
        transLog.setSerialNo(req.getOutLoanSeq());
        // 查到订单，回填订单号和 uid
        transLog.setStageOrderNo(stageOrder.getStageOrderNo());
        transLog.setUid(stageOrder.getUid());
        transLog.setResult(TransResultStatus.UNKNOWN.name());
        transLog.setMessage("担保方放款申请接收成功");
        transLog.setRespInfo(bodyJson.toJSONString());

        transLogService.insertSelective(transLog);
        log.info("担保方放款申请落库成功, loanCde:{}, guarLoanSeq:{}, guarApplSeq:{}",
                loanCde, guarLoanSeq, req.getGuarApplSeq());

        return buildLoanResp(loanCde, guarLoanSeq, "01", "接收成功", "03");
    }

    /**
     * 放款查询：查 trans_log + 返回成功/掉单
     */
    private String handleLoanQuery(JSONObject bodyJson) {
        GuarantorLoanQueryReqBo req = bodyJson.getJSONObject("notifyReq").toJavaObject(GuarantorLoanQueryReqBo.class);
        String loanCde = req.getLoanCde();

        TransLog transLog = null;
        if (StringUtils.isNotBlank(req.getGuarLoanSeq())) {
            transLog = transLogService.selectByPrimaryKey(req.getGuarLoanSeq());
        }
        if (transLog == null) {
            transLog = transLogService.findTransLogByBizSerial(loanCde, TransType.GUARANTOR_LOAN.name());
        }

        if (transLog == null) {
            log.info("担保方放款查询未找到记录, loanCde:{}, guarLoanSeq:{}", loanCde, req.getGuarLoanSeq());
            return buildLoanResp(loanCde, null, null, null, "99");
        }

        // 查询到记录，仅首次（非终态）置为成功，已是 SUCCESS 则跳过无谓更新
        if (!TransResultStatus.SUCCESS.name().equals(transLog.getResult())) {
            TransLog updateLog = new TransLog();
            updateLog.setTransSerial(transLog.getTransSerial());
            updateLog.setResult(TransResultStatus.SUCCESS.name());
            updateLog.setMessage("担保方放款查询成功");
            transLogService.updateByPrimaryKeySelective(updateLog);
            log.info("担保方放款查询成功并更新状态, loanCde:{}, guarLoanSeq:{}", loanCde, transLog.getTransSerial());
        }

        return buildLoanResp(loanCde, transLog.getTransSerial(), null, null, "01");
    }

    /**
     * 元转分，null 或负数返回 null；不足分四舍五入，超过 int 上限直接抛异常避免静默溢出落错值
     */
    private Integer yuanToFen(BigDecimal yuan) {
        if (yuan == null || yuan.signum() < 0) {
            return null;
        }
        return yuan.movePointRight(2).setScale(0, RoundingMode.HALF_UP).intValueExact();
    }

    private String buildErrorResponse(String msg) {
        JSONObject resp = new JSONObject();
        resp.put("resultCode", "02");
        resp.put("resultDesc", msg);
        return resp.toJSONString();
    }

    /**
     * 构建授信接口响应（申请/查询通用），为空的字段不下发
     *
     * @param resultCode 受理结果码（01 受理成功 / 02 失败），查询接口可传 null
     * @param resultDesc 受理描述，查询接口可传 null
     * @param outSts     授信状态（03 处理中 / 01 成功 / 99 掉单）
     */
    private String buildCreditResp(String applCde, String guarApplSeq, String resultCode, String resultDesc, String outSts) {
        JSONObject resp = new JSONObject();
        resp.put("applCde", applCde);
        if (StringUtils.isNotBlank(guarApplSeq)) {
            resp.put("guarApplSeq", guarApplSeq);
        }
        if (StringUtils.isNotBlank(resultCode)) {
            resp.put("resultCode", resultCode);
        }
        if (StringUtils.isNotBlank(resultDesc)) {
            resp.put("resultDesc", resultDesc);
        }
        resp.put("outSts", outSts);
        return resp.toJSONString();
    }

    /**
     * 构建放款接口响应（申请/查询通用），为空的字段不下发
     *
     * @param resultCode 受理结果码（01 受理成功 / 02 失败），查询接口可传 null
     * @param resultDesc 受理描述，查询接口可传 null
     * @param loanStatus 放款状态（03 处理中 / 01 成功 / 99 掉单）
     */
    private String buildLoanResp(String loanCde, String guarLoanSeq, String resultCode, String resultDesc, String loanStatus) {
        JSONObject resp = new JSONObject();
        resp.put("loanCde", loanCde);
        if (StringUtils.isNotBlank(guarLoanSeq)) {
            resp.put("guarLoanSeq", guarLoanSeq);
        }
        if (StringUtils.isNotBlank(resultCode)) {
            resp.put("resultCode", resultCode);
        }
        if (StringUtils.isNotBlank(resultDesc)) {
            resp.put("resultDesc", resultDesc);
        }
        resp.put("loanStatus", loanStatus);
        return resp.toJSONString();
    }
}
