package cn.caijiajia.fundcore.service.pipeline.proofapply;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.proofapply.CertApplyGwTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.job.esign.qinnobank.service.CommonProofEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.pipeline.proofapply.service.ProofApplyCertService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Arrays;
import java.util.Objects;

/**
 * @ClassName ProofApplyCertEntranceProcess
 * @Description 结清证明入口 用于初始化certdateinfo表
 * @Author wangweiye
 * @Date 2023/6/15 19:48
 * @Version 1.0
 * 。。
 **/
@Slf4j
@Component
public class ProofApplyCertEntranceProcess extends AutoNameProcess<CertApplyGwTransBo> {

    @Autowired
    ProofApplyCertService proofApplyCertService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcess(ProcessContext<CertApplyGwTransBo> processContext, CertApplyGwTransBo bo) {
        //初始化流程
        if (bo.getStatusType() == null){
            throw new RuntimeException("未知的场景");
        }
        StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(bo.getOrderNo());
        bo.setLendCardNo(order.getLendCardNo());
        bo.setData(proofApplyCertService.getData(bo, order));
        Map<String, Object> facts = Optional.ofNullable(processContext.getFacts()).orElse(new HashMap<>());
        facts.put("bank", order.getFund());
        StageOrder stageOrder = new StageOrder();
        BeanUtils.copyProperties(order,stageOrder);
        bo.setOrder(stageOrder);
        processContext.addFacts(facts);
        proofApplyCertService.initSettleCert(bo);

        //是否需要生成协议
        Map<String, Object> bankMap = configs.getBankProperties().get(bo.getBank());
        if(bankMap != null && bankMap.containsKey("proofGenerateType") && bankMap.containsKey("proofTemplateCodeList")){
            if(bankMap.get("proofGenerateType").toString().contains(bo.getStatusType().name())){
                bo.setTemplateCodeList(Arrays.asList(bankMap.get("proofTemplateCodeList").toString()));
                processContext.addFact("needGenerateContract", YesNoEnum.YES.name());
            }
        }
        return next();
    }
}
