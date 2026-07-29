package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditRealAccountResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditPreInfo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Auhtor wuhongwei
 * @Date 2021/11/8
 */
@Slf4j
@Component
public class QueryRealAccountInfoProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private CreditAccessService creditAccessService;
    /**
     * 账户状态正常
     */
    private static final String ACTIVE_STATUS = "ACTIVE";
    /**
     * 账户状态不正常
     */
    private static final String NOT_ACTIVE_STATUS = "NOT_ACTIVE";


    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        log.info("授信信息同步Process查询资方额度信息：{}", JSONObject.toJSONString(lendTransBo));
        CreditPreInfo creditPreInfo = creditAccessService.selectLatestRecord(lendTransBo.getUid(), lendTransBo.getBank(), TransType.CREDIT_ADMISSION.name());
        //调用资方实时额度查询接口
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(GwParamKeyConstant.UID,lendTransBo.getUid());
        jsonObject.put(GwParamKeyConstant.APPLY_NO,creditPreInfo.getApplyNo());
        CreditRealAccountResult result = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.QUERY_REAL_ACCOUNT, JSON.toJSONString(jsonObject), CreditRealAccountResult.class);
        if (result != null){
            lendTransBo.setDataJson(JSONObject.parseObject(JSON.toJSONString(result)));
        }
        return next();
    }
}
