package cn.caijiajia.fundcore.service.pipeline.v2.credit.hrbbcf;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.impl.GenerateImagesTransferNode;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.fundcore.credit.ICreditApplyService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 授信体系取数
 *
 * @Author wangjingyuan
 * @Date 2019-06-06 16:42
 * @Version 1.0
 **/
@Slf4j
@Service
public class HrbbcfUploadFileEntranceProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private GenerateImagesTransferNode generateImagesTransferNode;
    @Autowired
    private ContractTransitService contractTransitService;

    /**
     * 授信体系化取数
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        try {

            //设置流水号
            Map<String, Object> ext = Maps.newHashMap();
            String queryApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
            ext.put("hrbbcfApplyNo", queryApplyNo);

            //设置身份证照片
            FileTransferNode fileTransferNode = generateImagesTransferNode.generateImages(lendTransBo.getBank(), lendTransBo.getUid(), true, ext);
            FileTransferBo fileTransferBo = FileTransferBo.builder().bank(lendTransBo.getBank()).first(fileTransferNode).build();
            lendTransBo.setFileTransferBo(fileTransferBo);
            if(contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank())){
                //设置协议传输节点，衔接标准协议流程
                context.addFact(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.CREDIT.name());
                context.addFact(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.BEFORE);
                context.addFact(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG, YesNoEnum.YES);
            }

            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("{}授信前资料上传异常HrbbcfUploadFileEntranceProcess", lendTransBo.getBank(), e);
            return createPausedProcessResult("授信前资料上传异常");
        }
    }
}
