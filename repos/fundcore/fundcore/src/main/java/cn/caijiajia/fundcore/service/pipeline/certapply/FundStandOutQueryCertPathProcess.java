package cn.caijiajia.fundcore.service.pipeline.certapply;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.cert.FundCertApplyBo;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.enums.cert.CertFlowEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

import static cn.caijiajia.fundcore.constant.cert.StandCertApplyProcessFactConstant.CERT_APPLY_RESULT;
import static cn.caijiajia.fundcore.constant.cert.StandCertApplyProcessFactConstant.NEED_DOWNLOAD_CERT_RESULT;

/**
 * 证明查询下载
 *
 * @auth ：majc
 * @date ：2025/3/10
 **/
@Slf4j
public class FundStandOutQueryCertPathProcess extends AbstractStandCertApplyProcess {

    /**
     * 执行凭证查询的处理过程
     *
     * @param processContext 进程上下文，包含处理过程中所需的各种信息和工具
     * @param bo             业务对象，包含具体的凭证申请信息
     * @return 返回处理结果，指示下一步操作或处理状态
     */
    @Override
    protected ProcessResult execute(ProcessContext<FundCertApplyBo> processContext, FundCertApplyBo bo) {
        try {
            if (ifWait(bo)) {
                return pause("FundStandOutQueryCertPathProcess，pause，wait minute");
            }
            // 执行凭证查询操作
            CertApplyResult certQueryResult = handCertQuery(bo);
            bo.setCertApplyResult(certQueryResult);
            bo.getCertApplyResultMap().put(CertFlowEnum.QUERY.name(), certQueryResult);
            processContext.addFact(CERT_APPLY_RESULT, certQueryResult.getStatus());
            // 如果凭证查询成功，则更新业务对象并设置后续处理所需的节点
            if (certQueryResult != null && StatusEnum.SUCCESS.equals(certQueryResult.getStatus())) {
                // 检查是否需要下载凭证结果
                if (StringUtils.isNotEmpty(certQueryResult.getDownloadNo())) {
                    processContext.addFact(NEED_DOWNLOAD_CERT_RESULT, YesNoEnum.YES.name());
                    bo.setDownloadNo(certQueryResult.getDownloadNo());
                }
                bo.setTargetPath(certQueryResult.getTargetPath());
                return next();
            }
            // 处理申请失败的情况
            // 如果失败超过指定的时间，则直接处理为失败
            if (certQueryResult != null && Arrays.asList(StatusEnum.FAILED, StatusEnum.FAIL).contains(certQueryResult.getStatus()) && ifOverFailTime(bo)) {
                return next();
            }
        } catch (Exception e) {
            // 记录处理过程中的异常信息
            log.warn("FundStandOutQueryCertPathProcess,执行异常,{}", JSONObject.toJSONString(bo), e);
        }
        return pause();
    }

    /**
     * 处理查询逻辑
     *
     * @param bo 证书申请业务对象
     * @return 证书申请结果对象，包含查询结果
     */
    private CertApplyResult handCertQuery(FundCertApplyBo bo) {
        // 获取基金网关请求参数
        JSONObject jsonObject = new JSONObject();
        jsonObject.putAll(bo.getFundGwRequest());
        jsonObject.putAll(JSONObject.parseObject(JSONObject.toJSONString(bo)));
        jsonObject.remove("fundGwRequest");
        CertApplyResult result = fundGatewayAdaptor.sendMsg(bo.getBank(), getQueryTransCodeEnum(bo), jsonObject.toJSONString(), CertApplyResult.class);
        return result;
    }

    @Override
    protected boolean checkNode() {
        return true;
    }


    /**
     * 根据业务对象获取查询的交易代码枚举
     *
     * @param bo 证书申请业务对象
     * @return 交易代码枚举，用于确定查询类型
     */
    private TransCodeEnum getQueryTransCodeEnum(FundCertApplyBo bo) {
        if (fundGatewayAdaptor.getFundGwConfigByKey(bo.getBank(), TransCodeEnum.PROOF_SEARCH_QUERY) != null) {
            if (bo.isJointLoan()) {
                return TransCodeEnum.JOINT_LOAN_COMM_CERT_QUERY;
            }
            return TransCodeEnum.PROOF_SEARCH_QUERY;
        }
        switch (bo.getCertTypeEnum()) {
            case SETTLE:
                return TransCodeEnum.SETTLE_CERT_QUERY;
            case LOAN:
                return TransCodeEnum.LEND_VOUCHERS_QUERY;
            default:
                return TransCodeEnum.SUBSTITUTE_PROOF_QUERY;

        }

    }

}
