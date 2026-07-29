package cn.caijiajia.fundcore.service.pipeline.v2.bindcard;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.UPLOAD_INFO_KEY;

/**
 * 绑卡协议异步上传
 **/
@Slf4j
@Service
public class BindCardEsignAsynUploadProcess extends AutoNameProcess<BindCardBo> {

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private ContractTransitService contractTransitService;

    @Autowired
    private CommonConfigs commonConfigs;

    private static String UPLOAD_INFO_COMMON_V2_KEY = "uploadInfoCommonV2";

    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> processContext, BindCardBo bindCardBo) {

        String serial = StringUtils.join(bindCardBo.getConfirmBindCardReq().getCardNo(), "_", bindCardBo.getConfirmBindCardReq().getVcode());
        LendForm lendForm = LendForm.builder().stageOrderNo(serial).debitCardNo(bindCardBo.getConfirmBindCardReq().getCardNo()).build();
        lendForm.setUid(bindCardBo.getConfirmBindCardReq().getUid());
        lendForm.setBank(bindCardBo.getConfirmBindCardReq().getBank());
        LendTransBo lendTransBo = LendTransBo.builder().bank(bindCardBo.getBank())
                .bizSupport(BizSupportEnum.CONFIRM_BIND_CARD)
                .lendForm(lendForm)
                .build();

        if(contractTransitService.contractMigrateFundSwitch(bindCardBo.getBank(),lendTransBo)){
            //commonV2标准协议生成及上传流程
            String bsKey = commonConfigs.getSyncBizFlowKeyConfig().get(UPLOAD_INFO_COMMON_V2_KEY);
            bizFlowFactory.createBizFlow(bsKey, serial, Maps.newHashMap(), lendTransBo);
        }else{
            String flowKey = "fundcore_esign_upload";
            bizFlowFactory.createBizFlow(flowKey, serial, Maps.newHashMap(), lendTransBo);
        }
        return next();
    }

}
