package cn.caijiajia.fundcore.service.pipeline.contract;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.ObtainContractIdResp;
import cn.caijiajia.fundcore.bo.contract.StandFlowContractElementBo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

/**
 * Created by zhanghao on 2019/8/12.
 */
@Slf4j
public class ObtainContractElementsProcess extends AutoNameProcess<LendTransBo> {
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        ObtainContractIdResp obtainContractIdResp = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.OBTAIN_CONTRACT_ELEMENTS, JSONObject.toJSONString(lendTransBo), ObtainContractIdResp.class);
        if (obtainContractIdResp != null && StatusEnum.SUCCESS == obtainContractIdResp.getStatus()) {
            lendTransBo.getDataJson().putAll(obtainContractIdResp.getRespJson());
            setCreditContractNo(lendTransBo,obtainContractIdResp);
            return next();
        }
        return pause();
    }

    private void setCreditContractNo(LendTransBo lendTransBo, ObtainContractIdResp obtainContractIdResp) {
        String contractNo = getContractNo(obtainContractIdResp.getRespJson());
        StandFlowContractElementBo standFlowContractElementBo = Optional.ofNullable(lendTransBo.getStandFlowContractElementBo()).orElse(new StandFlowContractElementBo());
        standFlowContractElementBo.setBankCreditContractNo(contractNo);
        lendTransBo.setStandFlowContractElementBo(standFlowContractElementBo);
    }

    private String getContractNo(JSONObject dataJson) {
        if (dataJson != null && dataJson.containsKey("applCode")) {
            return dataJson.getString("applCode");
        }
        return "";
    }
}
