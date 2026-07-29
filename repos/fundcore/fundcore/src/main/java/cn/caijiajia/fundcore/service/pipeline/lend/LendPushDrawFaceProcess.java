package cn.caijiajia.fundcore.service.pipeline.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.impl.QihuOperatorDataBaseService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * @Description TODO
 * @Author zhuangyusong
 * @Date 2020/8/21 2:14 下午
 **/

@Slf4j
public class LendPushDrawFaceProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    protected FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private QihuOperatorDataBaseService qihuOperatorDataBaseService;


    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        QuotaHandleResult quotaHandleResult;
        try {
            if (BankEnum.QHJT.name().equals(lendTransBo.getBank())) {
                lendTransBo.getDataJson().putIfAbsent("imageUrl", qihuOperatorDataBaseService.genImageUrls(lendTransBo.getUid()));
            }

            // 脚本所需参数
            JSONObject dataJson = new JSONObject();
            dataJson.put(GwParamKeyConstant.LEND_FORM, lendTransBo.getLendForm());
            dataJson.put(GwParamKeyConstant.APPLY_NO, lendTransBo.getLendProcess().getApplyNo());
            dataJson.put(GwParamKeyConstant.DATA, lendTransBo.getDataJson());
            // 请求网关
            quotaHandleResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.LEND_PUSH_LIVE_PHOTO,
                    JSONObject.toJSONString(dataJson), QuotaHandleResult.class);
            return Optional.ofNullable(quotaHandleResult).map(result -> {
                if (StatusEnum.SUCCESS == result.getStatus()) {
                    processContext.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, StatusEnum.SUCCESS);
                    return next();
                } else if (StatusEnum.FAIL == result.getStatus()) {
                    processContext.addFact(DecisionInputConstant.FACT_PRE_LEND_CHECK_STATUS, StatusEnum.FAIL);
                    lendTransBo.getLendProcess().setLendResult(result);
                    return next();
                }
                return pause();
            }).orElseGet(() -> pause());
        } catch (Exception e) {
            log.warn(String.format("用户%s借款推送二次活体信息异常", lendTransBo.getLendForm().getUid()), e);
        }
        return pause();
    }
}
