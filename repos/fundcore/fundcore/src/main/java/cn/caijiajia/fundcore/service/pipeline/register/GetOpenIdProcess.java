package cn.caijiajia.fundcore.service.pipeline.register;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.UserRegisterResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
public class GetOpenIdProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditInfoService creditInfoService;

    /**
     * 换取openID
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        JSONObject dataJson = new JSONObject();
        //获取code
        String code = Optional.ofNullable(lendTransBo.getCode()).orElse("");
        dataJson.put("code", code);

        try {
            UserRegisterResult result = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.GET_OPENID,
                    JSONObject.toJSONString(dataJson), UserRegisterResult.class);

            if (result == null){
                log.info("获取openId null");
                return createPausedProcessResult("获取openId null");
            }else if (StatusEnum.SUCCESS == result.getStatus()) {
                String openId = result.getOpenId();
                //更新openId字段
                CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
                creditInfo.setBankAccountNo(openId);
                creditInfoService.updateByPrimaryKey(creditInfo);
                //将openId的值放入上下文
                lendTransBo.getLendProcess().setOpenId(openId);
                return createSuccessProcessResult();
            }else {
                return createPausedProcessResult("获取openId失败");
            }
        }catch (Exception e){
            log.warn("获取openId异常，lendTransBo={}",JSONObject.toJSONString(lendTransBo), e);
            return createPausedProcessResult("获取openId失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
