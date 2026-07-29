package cn.caijiajia.payment.service.merchpay.impl.process.approvalprocess;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowplus.common.req.ProcessInstanceReq;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.payment.common.constant.BPMConstant;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.domain.bo.common.ApprovalProcessInfoBo;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import cn.caijiajia.trade.common.bpm.bo.BizInfo;
import cn.caijiajia.trade.common.bpm.bo.SubmitProcessOutput;
import cn.caijiajia.trade.common.bpm.service.BPMService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 审批
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_APPROVAL_PROCESS_NODE_300100)
public class MerchPayBizFlowAP300100ServiceImpl extends AbstractMerchPayBizFlowService {

    @Autowired
    private BPMService bpmService;

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {

        ApprovalProcessInfoBo approvalProcessInfoBoFullParam = merchPayApplyContext.getApprovalProcessInfoBoFullParam();
        if (!approvalProcessInfoBoFullParam.getNeedApproval()) {
            // 不需要审批
            return createSuccessProcessResult();
        }

        ProcessInstanceReq processInstanceReq = buildProcessInstanceReq(approvalProcessInfoBoFullParam);
        MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();
        BizInfo bizInfo = buildBizInfo(approvalProcessInfoBoFullParam, merchPayTransInfo);

        // 提交审批
        PayRouterResultBo payRouterResultBoFullParam = merchPayApplyContext.getPayRouterResultBoFullParam();
        boolean needClearThreadLocalUid = false;
        if (!Objects.isNull(payRouterResultBoFullParam)
                && !StringUtils.isBlank(payRouterResultBoFullParam.getApprovalProcessStartUid())) {
            ParameterThreadLocal.setUid(payRouterResultBoFullParam.getApprovalProcessStartUid());
            needClearThreadLocalUid = true;
        }

        SubmitProcessOutput submitProcessOutput = bpmService.synSubmitProcessV2(processInstanceReq, bizInfo);

        if (needClearThreadLocalUid) {
            // 清理线程池变量
            ParameterThreadLocal.setUid("");
        }
        approvalProcessInfoBoFullParam.setOrderNo(submitProcessOutput.getApprovalProcessOrderNo());
        return createSuccessProcessResult();
    }

    private ProcessInstanceReq buildProcessInstanceReq(ApprovalProcessInfoBo approvalProcessInfoBoFullParam) {
        Map<String, Object> variables = new HashMap<>();
        Map<String, Object> dataMap = buildData(approvalProcessInfoBoFullParam);
        variables.put(BPMConstant.DATAMAP_PROCESS_INSTANCE_DATA_STRUCTURE, dataMap);
        List<JSONObject> zDataMap = buildZData(approvalProcessInfoBoFullParam);
        variables.put(BPMConstant.ZDATA_PROCESS_INSTANCE_DATA_STRUCTURE, zDataMap);
        ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder()
                // 流程唯一标识，必填
                .processKey(approvalProcessInfoBoFullParam.getApprovalProcessKeyEnum().getKey())
                .issue(approvalProcessInfoBoFullParam.getApprovalProcessTitle())
                // 流程变量，这些数据会在回调的时候全部返回
                .variables(variables)
                .build();
        return processInstanceReq;
    }

    private BizInfo buildBizInfo(ApprovalProcessInfoBo approvalProcessInfoBo, MerchPayTransInfo merchPayTransInfo){

        BizInfo bizInfo = new BizInfo();
        bizInfo.setBizDimension(TransType.MERCH_PAY.name());
        ApprovalProcessInfoBo.ApprovalProcessBizData approvalProcessBizData = approvalProcessInfoBo.getApprovalProcessBizData();
        bizInfo.setBizOwner(approvalProcessBizData.getApplicant());
        bizInfo.setBizSerial(merchPayTransInfo.getBizSerial());
        return bizInfo;
    }

    private Map<String, Object> buildData(ApprovalProcessInfoBo approvalProcessInfoBo) {
        ApprovalProcessInfoBo.ApprovalProcessBizData approvalProcessBizData = approvalProcessInfoBo.getApprovalProcessBizData();
        Map<String, Object> bizData = Maps.newHashMap();
        // 审批主体
        bizData.put(BPMConstant.SPZT_DATA_MAP_KEY_ORACLE_MERCH_PAY, approvalProcessBizData.getApprovalSubject());
        // 每刻编号
        bizData.put(BPMConstant.MKBH_DATA_MAP_KEY_ORACLE_MERCH_PAY, approvalProcessBizData.getOracleBillNo());
        // 实际申请人
        bizData.put(BPMConstant.MKBH_DATA_MAP_KEY_ORACLE_SJSQR, approvalProcessBizData.getSjsqr());
        // 实际申请部门
        bizData.put(BPMConstant.MKBH_DATA_MAP_KEY_ORACLE_SJSQBM, approvalProcessBizData.getSjsqbm());
        // 付款账户
        bizData.put(BPMConstant.MKBH_DATA_MAP_KEY_ORACLE_FKZH, approvalProcessBizData.getFkzh());
        // 触发原因
        bizData.put(BPMConstant.MKBH_DATA_MAP_KEY_ORACLE_CFYY, approvalProcessBizData.getCfyy());
        return bizData;
    }

    private List<JSONObject> buildZData(ApprovalProcessInfoBo approvalProcessInfoBo) {
        ApprovalProcessInfoBo.ApprovalProcessBizData approvalProcessBizData = approvalProcessInfoBo.getApprovalProcessBizData();
        List<JSONObject> bizZDataList = Lists.newArrayList();
        JSONObject zDataJson = new JSONObject();
        List<JSONObject> boEuOsDfmxbJsonList = Lists.newArrayList();
        JSONObject boEuOsDfmxbJson = new JSONObject();
        // 收款账户名称
        boEuOsDfmxbJson.put(BPMConstant.SKZHMC_BO_EU_OS_DFMXB_KEY_ORACLE_MERCH_PAY, approvalProcessBizData.getPayeeName());
        // 收款账号
        boEuOsDfmxbJson.put(BPMConstant.SKZH_BO_EU_OS_DFMXB_KEY_ORACLE_MERCH_PAY, approvalProcessBizData.getPayeeCardNo());
        // 付款金额
        boEuOsDfmxbJson.put(BPMConstant.FKJE_BO_EU_OS_DFMXB_KEY_ORACLE_MERCH_PAY, approvalProcessBizData.getPayeeAmount().toString());
        // 备注
        boEuOsDfmxbJson.put(BPMConstant.BZ_BO_EU_OS_DFMXB_KEY_ORACLE_MERCH_PAY, approvalProcessBizData.getRemark());
        boEuOsDfmxbJsonList.add(boEuOsDfmxbJson);
        zDataJson.put(BPMConstant.ZDATA_BO_EU_OS_DFMXB_PROCESS_INSTANCE_DATA_STRUCTURE, boEuOsDfmxbJsonList);
        bizZDataList.add(zDataJson);

        return bizZDataList;
    }

}
