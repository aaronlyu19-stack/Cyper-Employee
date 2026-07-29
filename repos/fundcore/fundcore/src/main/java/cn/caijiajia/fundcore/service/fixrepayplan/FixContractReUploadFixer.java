package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.bo.job.ContractReUploadFileGwBo;
import cn.caijiajia.fundcore.enums.clearing.FixRepayPlanScene;
import cn.caijiajia.fundcore.service.fundcore.esign.fix.ContractReUploadFileGwHandler;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * @desc ：修复线上转线下
 * @auth ：majc
 * @date ：2023/4/17
 **/
@Slf4j
@Component
public class FixContractReUploadFixer implements IRepayPlanFixer<CommFixRepayPlanReq> {


    @Autowired
    private ContractReUploadFileGwHandler contractReUploadFileGwHandler;


    @Override
    public void fix(FixRepayPlanContext<CommFixRepayPlanReq> context) {
        CommFixRepayPlanReq bizData = context.getBizData();
        String stageOrderNo = bizData.getStageOrderNo();
        String templateCode = bizData.getExtraParams();
        try {
            contractReUploadFileGwHandler.handleBySerial(ContractReUploadFileGwBo.builder()
                    .contractNames(Arrays.asList(templateCode))
                    .bank(bizData.getBank())
                    .contractSerialList(Arrays.asList(stageOrderNo))
                    .build());
        } catch (Exception e) {
            log.warn("FixRestoreRepayPlanFixer,异常,bizData:{}", JSONObject.toJSONString(bizData), e);
        }

    }

    @Override
    public boolean support(FixRepayPlanContext context) {
        return FixRepayPlanScene.FIX_CONTRACT_RE_UPLOAD.equals(context.getFixRepayPlanScene());
    }
}
