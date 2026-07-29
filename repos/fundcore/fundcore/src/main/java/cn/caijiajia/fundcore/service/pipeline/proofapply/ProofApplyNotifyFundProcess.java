package cn.caijiajia.fundcore.service.pipeline.proofapply;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyResult;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.limit.FundLimitRateService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.pipeline.proofapply.service.ProofApplyCertService;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import jodd.util.StringUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.zookeeper.data.Stat;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;

/**
 * @ClassName ProofApplyNotifyFundProcess
 * @Description 证明申请
 * @Author wangweiye
 * @Date 2023/6/15 20:31
 * @Version 1.0
 **/
public class ProofApplyNotifyFundProcess extends AutoNameProcess<CertApplyGwTransBo> {


    @Autowired
    private ProofApplyCertService proofApplyCertService;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private FundLimitRateService fundLimitRateService;

    @Override
    protected ProcessResult doProcess(ProcessContext<CertApplyGwTransBo> processContext, CertApplyGwTransBo bo) {
        if (fundLimitRateService.ifLimit(bo.getBank(), proofApplyCertService.getCertApplyBizSupportEnum(bo))) {
            return createPausedProcessResult( bo.getBank() + "资方凭证申请限流，稍后执行");
        }
        JSONObject data = bo.getData();
        CertApplyResult result = fundGatewayAdaptor.sendMsg(bo.getBank(), proofApplyCertService.getApplyTransCodeEnum(bo), data.toJSONString(), CertApplyResult.class);
        if (result != null && Arrays.asList(StatusEnum.FAILED,StatusEnum.FAIL).contains(result.getStatus())) {
            // 证明申请流水号 失败重新生成
            data.put(GwParamKeyConstant.APPLY_NO, sequenceUtil.getSeqNo(bo.getBank(), BizSupportEnum.SETTLE_CERT_APPLY));
            return pause();
        }
        if (result != null && StatusEnum.SUCCESS.equals(result.getStatus())) {
            bo.setCertApplyResult(result);
            //记录申请日期
            bo.setCertDate(new SimpleDateFormat("yyyyMMdd").format(new Date()));
            if (StringUtil.isNotEmpty(result.getQueryNo()) || StringUtils.isNotEmpty(result.getDownloadNo())) {
                processContext.addFact("QUERY", true);
            }
            return next();
        }
        return pause();

    }
}
