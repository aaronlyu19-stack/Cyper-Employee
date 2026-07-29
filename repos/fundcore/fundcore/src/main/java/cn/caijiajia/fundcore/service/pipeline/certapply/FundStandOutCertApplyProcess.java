package cn.caijiajia.fundcore.service.pipeline.certapply;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.cert.FundCertApplyBo;
import cn.caijiajia.fundcore.bo.clearing.jointloan.SubRepayPlanItemBo;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.enums.cert.CertFlowEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoSnapshotService;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubRepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.limit.FundLimitRateService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.fundcore.constant.cert.StandCertApplyProcessFactConstant.*;

/**
 * 调用资方 申请凭证
 *
 * @auth ：majc
 * @date ：2025/3/10
 **/
@Slf4j
public class FundStandOutCertApplyProcess extends AbstractStandCertApplyProcess {


    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private FundLimitRateService fundLimitRateService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private SubRepayPlanService subRepayPlanService;


    /**
     * 执行凭证申请流程的方法
     *
     * @param processContext 流程上下文，包含流程执行的环境信息
     * @param bo             凭证申请业务对象，包含申请所需的数据
     * @return ProcessResult 流程执行结果
     */
    @Override
    protected ProcessResult execute(ProcessContext<FundCertApplyBo> processContext, FundCertApplyBo bo) {
        try {
            // 检查是否达到限流条件
            if (fundLimitRateService.ifLimit(bo.getBank(), BizSupportEnum.SETTLE_CERT_APPLY)) {
                return createPausedProcessResult(bo.getBank() + "资方凭证申请限流，稍后执行");
            }

            // 发送凭证申请请求
            CertApplyResult result = applyCert(bo);
            // 记录执行申请完成的时间
            bo.setExecApplyEndDate(new Date());
            bo.setCertApplyResult(result);
            processContext.addFact(CERT_APPLY_RESULT, result.getStatus());
            bo.getCertApplyResultMap().put(CertFlowEnum.APPLY.name(), result);
            // 处理申请成功的情况
            if (result != null && StatusEnum.SUCCESS.equals(result.getStatus())) {
                bo.getFundGwRequest().put("certApplyResult", result);
                // 检查是否需要查询凭证结果
                if (StringUtil.isNotEmpty(result.getQueryNo())) {
                    processContext.addFact(NEED_QUERY_CERT_RESULT, YesNoEnum.YES.name());
                    bo.setQueryNo(result.getQueryNo());
                }
                // 检查是否需要下载凭证结果
                if (StringUtils.isNotEmpty(result.getDownloadNo())) {
                    processContext.addFact(NEED_DOWNLOAD_CERT_RESULT, YesNoEnum.YES.name());
                    bo.setQueryNo(result.getDownloadNo());
                }
                return next();
            }
            // 处理申请失败的情况
            if (result != null && Arrays.asList(StatusEnum.FAILED, StatusEnum.FAIL).contains(result.getStatus())) {
                if (ifOverFailTime(bo)) {
                    return next();
                }
                // 证明申请流水号 失败重新生成
                bo.setApplyNo(sequenceUtil.getSeqNo(bo.getBank(), BizSupportEnum.SETTLE_CERT_APPLY));
            }
        } catch (Exception e) {
            log.warn("FundStandOutCertApplyProcess,执行异常,{}", JSONObject.toJSONString(bo), e);
            return pause("凭证申请执行异常");
        }
        return pause();

    }

    /**
     * 凭证申请
     *
     * @param bo
     * @return
     */
    private CertApplyResult applyCert(FundCertApplyBo bo) {
        // 获取基金网关请求参数
        JSONObject jsonObject = new JSONObject();
        jsonObject.putAll(bo.getFundGwRequest());
        jsonObject.putAll(JSONObject.parseObject(JSONObject.toJSONString(bo)));
        jsonObject.remove("fundGwRequest");
        if (bo.isJointLoan()) {
            List<SubRepayPlanItemBo> subRepayPlanItemBos = subRepayPlanService.querySubRepayPlanByOrderNo(bo.getOrderNo(), bo.getBank());
            jsonObject.put("subRepayPlanItemBos", subRepayPlanItemBos);
        }
        return fundGatewayAdaptor.sendMsg(bo.getBank(), getApplyTransCodeEnum(bo), jsonObject.toJSONString(), CertApplyResult.class);
    }

    @Override
    protected boolean checkNode() {
        return true;
    }

    /**
     * 获取凭证申请的交易代码枚举
     *
     * @param bo 凭证申请业务对象
     * @return TransCodeEnum 交易代码枚举
     */
    public TransCodeEnum getApplyTransCodeEnum(FundCertApplyBo bo) {
        // 首先检查是否有通用的凭证申请配置
        if (fundGatewayAdaptor.getFundGwConfigByKey(bo.getBank(), TransCodeEnum.COMM_CERT_APPLY) != null) {
            if (bo.isJointLoan()) {
                return TransCodeEnum.JOINT_LOAN_COMM_CERT_APPLY;
            }
            return TransCodeEnum.COMM_CERT_APPLY;
        }
        // 根据凭证类型选择对应的交易代码
        switch (bo.getCertTypeEnum()) {
            case SETTLE:
                return TransCodeEnum.SETTLE_CERT_APPLY;
            case LOAN:
                return TransCodeEnum.LEND_VOUCHERS_APPLY;
            default:
                return TransCodeEnum.SUBSTITUTE_PROOF_APPLY;
        }
    }


}
