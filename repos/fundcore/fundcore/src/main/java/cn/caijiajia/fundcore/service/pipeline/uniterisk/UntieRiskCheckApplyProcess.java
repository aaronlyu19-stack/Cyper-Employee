package cn.caijiajia.fundcore.service.pipeline.uniterisk;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Created by huangshimin on 2019-10-14.
 */
@Slf4j
@Component
public class UntieRiskCheckApplyProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    protected ObtainDataFlowService obtainDataFlowService;
    @Autowired
    protected FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        String bank = lendTransBo.getBank();

        JSONObject dataJson = new JSONObject();
        Optional.ofNullable(lendTransBo.getAccessToken()).ifPresent(token -> dataJson.put(GwParamKeyConstant.TOKEN, token));
        lendTransBo.getDataJson().put("isHbNewUser", true);
        dataJson.put(GwParamKeyConstant.DATA,lendTransBo.getDataJson());
        dataJson.put(GwParamKeyConstant.APPLY_NO,lendTransBo.getLendProcess().getCreditApplyNo());
        dataJson.put(GwParamKeyConstant.LEND_FORM,JSONObject.toJSON(lendTransBo.getLendForm()));

        UserRegisterResult userRegisterResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.UNITE_RISK_CHECK_APPLY, JSONObject.toJSONString(dataJson), UserRegisterResult.class);

        //始终去查询
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
