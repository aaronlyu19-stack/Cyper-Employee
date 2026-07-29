package cn.caijiajia.channelcore.difference.yzf.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.difference.yzf.conver.YzfGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.lend.YzfLendTrialRequest;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.lend.YzfLendTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@HttpHandlerConvertor(routeName = YzfSystemConstant.RouteName_Code, routeKey = "lendTrial")
public class YzfLendTrialConvert extends YzfGroovyHttpConvertor {
    @Autowired
    private Validator validator;
    @Autowired
    private UserInfoLocalService userInfoLocalService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private Configs configs;

    @Override
    public Request convertorToRequest(Object obj) {
        YzfLendTrialRequest yzfLendTrial = JSONObject
                .parseObject(obj.toString(), YzfLendTrialRequest.class);
        Long beginTime = System.currentTimeMillis();
        ValidateUtil.validate(validator, yzfLendTrial);
        logger.info("试算静态验证成功,cost:{}", new Object[]{System.currentTimeMillis() - beginTime});
        //翼支付对接参照数禾标准文档，所以不需要转换
        return LendTrialRequest.builder()
                .userId(yzfLendTrial.getUserId())
                .requestNo(yzfLendTrial.getRequestNo())
                .productId(null)
                .amount(yzfLendTrial.getAmount())
                .stage(yzfLendTrial.getStage())
                .termUnit(yzfLendTrial.getTermUnit())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        LendTrialResponse reponse = (LendTrialResponse) obj;
        List<YzfLendTrialResponse.YzfLendTrialPlanSubClass> plans =
                new ArrayList<>();
        for (LendTrialPlanResponse trialPlan : reponse.getRepayPlans()) {
            plans.add(YzfLendTrialResponse.YzfLendTrialPlanSubClass.yzfLendTrialPlanSubClassBuilder()
                    .periodNo(trialPlan.getPeriodNo())
                    .dueTime(trialPlan.getDueTime())
                    .amount(trialPlan.getAmount())
                    .principal(trialPlan.getPrincipal())
                    .fee(trialPlan.getFee())
                    .warrantyFee(trialPlan.getWarrantyFee())
                    .build());
        }
        // 获取IRR用户定价
        LendTrialResp resp = (LendTrialResp) HttpReqContextLocal
                .getArgs().get("serviceData");
        BigDecimal customerIrr = (resp.getCustomerIRR() == null) ? new BigDecimal(0) : resp.getCustomerIRR();
        // 账户可用额度
        UserInfo userInfo = userInfoLocalService.getUserByCuidAndChannel(reponse.getUserId(), HttpReqContextLocal.getChannel());
        //查询授信账户信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(userInfo.getUid(), HttpReqContextLocal.getChannel());

        JSONObject channelParams = configs.getChannelParams().get(HttpReqContextLocal.getChannel());
        JSONArray supportBanks = channelParams.containsKey("supportBanks") ? channelParams.getJSONArray("supportBanks") : new JSONArray();

        return YzfLendTrialResponse.yzfLendTrialResponseBuilder()
                .userId(reponse.getUserId())
                .requestNo(reponse.getRequestNo())
                .actualAmount(reponse.getActualAmount())
                .repayAmount(reponse.getRepayAmount())
                .remark(reponse.getRemark())
                .rateDesc(reponse.getRateDesc())
                .availableAmount(queryCreditResponse.getMaxAmount())
                .annulFeeRate(customerIrr.setScale(2, BigDecimal.ROUND_DOWN).floatValue())
                .repayPlans(plans)
                .bankAreas(reponse.getBankAreas())
                .result(reponse.getResult())
                .reasonCode(reponse.getReasonCode())
                .reasonMsg(reponse.getReasonMsg())
                .banks(!supportBanks.isEmpty() ? supportBanks.toJavaList(String.class) : Lists.newArrayList())
                .build();
    }

}
