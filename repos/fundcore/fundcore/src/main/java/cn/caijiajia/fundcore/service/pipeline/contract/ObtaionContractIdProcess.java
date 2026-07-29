package cn.caijiajia.fundcore.service.pipeline.contract;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.ObtainContractIdResp;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.ContractConstant.CONTRACT_NO;

@Slf4j
public class ObtaionContractIdProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private ContractLogService contractLogService;

    @Autowired
    private ESignConfigs eSignConfigs;
    @Autowired
    private StageOrderService stageOrderService;


    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        EsignConfig.BankEsignMapping bankEsignMapping = Optional.ofNullable(eSignConfigs.getESignMappings()).map(configs -> configs.get(lendTransBo.getBank())).orElse(null);
        List<String> interfaceIds = Optional.ofNullable(bankEsignMapping).map(EsignConfig.BankEsignMapping::getInterfaceId).orElseGet(() -> Lists.newArrayList());
        for (String interfaceId : interfaceIds) {
            EsignConfig.BankEsignInfo esignInfo = Optional.ofNullable(eSignConfigs.getESignInfos()).map(infos -> infos.get(interfaceId)).orElse(null);
            boolean needRecharge = Optional.ofNullable(esignInfo).map(EsignConfig.BankEsignInfo::getNeedRecharge).orElse(false);
            if (needRecharge) {
                ObtainContractIdResp obtainContractIdResp = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.OBTAIN_CONTRACT_FILEID, JSONObject.toJSONString(lendTransBo), ObtainContractIdResp.class);
                if (StatusEnum.SUCCESS.toString().equals(obtainContractIdResp.getStatus().toString())) {
                    lendTransBo.getDataJson().put(esignInfo.getTemplateCode(), obtainContractIdResp.getRespJson());
                    // 保存合同号到stageOrder
                    saveContractNo(obtainContractIdResp.getRespJson(), lendTransBo.getLendForm().getStageOrderNo());
                    lendTransBo.getDataJson().put(CONTRACT_NO, obtainContractIdResp.getRespJson().getString(CONTRACT_NO));
                    contractLogService.insertContractLog(lendTransBo, esignInfo.getTemplateCode());
                } else {
                    return createPausedProcessResult("获取合同id异常");
                }
            }
        }
        return createSuccessProcessResult();
    }

    private void saveContractNo(JSONObject respJson, String orderNo) {
        if (StringUtils.isNotBlank(respJson.getString(CONTRACT_NO))) {
            StageOrder updateOrder = new StageOrder();
            updateOrder.setFundAccountNo(respJson.getString(CONTRACT_NO));
            stageOrderService.updateOrderByOrderNo(updateOrder, orderNo);
        }
    }
}
