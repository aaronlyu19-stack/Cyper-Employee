package cn.caijiajia.fundcore.service.pipeline.certapply;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.cert.FundCertApplyBo;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyResult;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.cert.CertFlowEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import static cn.caijiajia.fundcore.constant.cert.StandCertApplyProcessFactConstant.CERT_APPLY_RESULT;

/**
 * 证明查询下载
 *
 * @auth ：majc
 * @date ：2025/3/10
 **/
@Slf4j
public class FundStandOutDownloadCertProcess extends AbstractStandCertApplyProcess {

    /**
     * 执行资金证明申请的处理过程
     *
     * @param processContext 进程上下文，包含处理过程中所需的各种信息和工具
     * @param bo             业务对象，包含具体的资金证明申请信息
     * @return 返回处理结果，指示处理是否成功或需要暂停
     */
    @Override
    protected ProcessResult execute(ProcessContext<FundCertApplyBo> processContext, FundCertApplyBo bo) {
        try {
            if (ifWait(bo)) {
                return pause("FundStandOutTransferCertFileProcess，pause，wait minute");
            }
            // 尝试执行证书下载
            CertApplyResult downloadResult = handDownload(bo);
            bo.setCertApplyResult(downloadResult);
            bo.getCertApplyResultMap().put(CertFlowEnum.DOWNLOAD.name(), downloadResult);
            processContext.addFact(CERT_APPLY_RESULT, downloadResult.getStatus());
            // 如果下载结果成功，则更新下载编号并检查是否需要文件网关传输
            if (downloadResult != null && StatusEnum.SUCCESS.equals(downloadResult.getStatus())) {
                bo.setTargetPath(downloadResult.getTargetPath());
                return next();
            }

        } catch (Exception e) {
            // 异常处理，记录日志
            log.warn("FundStandOutQueryCertPathProcess,执行异常,{}", JSONObject.toJSONString(bo), e);
        }
        return pause();
    }

    @Override
    protected boolean checkNode() {
        return true;
    }

    /**
     * 处理下载逻辑
     *
     * @param bo 证书申请业务对象
     * @return 证书申请结果对象，包含下载结果
     */
    private CertApplyResult handDownload(FundCertApplyBo bo) {
        // 获取基金网关请求参数
        JSONObject jsonObject = new JSONObject();
        jsonObject.putAll(bo.getFundGwRequest());
        jsonObject.putAll(JSONObject.parseObject(JSONObject.toJSONString(bo)));
        jsonObject.remove("fundGwRequest");
        CertApplyResult result = fundGatewayAdaptor.sendMsg(bo.getBank(), TransCodeEnum.PROOF_DOWNLOAD_APPLY, jsonObject.toJSONString(), CertApplyResult.class);
        return result;
    }

}
