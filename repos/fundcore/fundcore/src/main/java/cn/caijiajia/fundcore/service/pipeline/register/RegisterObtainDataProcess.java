package cn.caijiajia.fundcore.service.pipeline.register;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.UID;

@Slf4j
@Component
public class RegisterObtainDataProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private ObtainDataFlowService obtainDataFlowService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        Map<String, Object> params = Maps.newHashMap();
        params.put(UID, lendTransBo.getLendForm().getUid());
        JSONObject registerData;
        try {
            registerData = obtainDataFlowService.obtainData(lendTransBo.getBank(), ObtainTypeEnum.USER_REGISTER, params);
            return Optional.ofNullable(registerData).map(dataJson -> {
                lendTransBo.getDataJson().putAll(registerData);
                return createSuccessProcessResult();}).orElseGet(() -> createPausedProcessResult("用户注册体系化取数返回null"));
        } catch (Exception e) {
            log.warn("用户注册接口取数返回异常", e);
            return createPausedProcessResult("用户注册接口取数返回异常");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
