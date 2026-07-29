package cn.caijiajia.channelcore.difference.tcfq.conver.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.lend.TcfqLendTrialRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.lend.TcfqLendTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialPlanResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "lendTrial")
public class TcfqLendTrialConvert extends TcfqGroovyHttpConvertor {

    @Autowired
    private UserInfoLocalService userInfoLocalService;
    @Resource
    private ICreditQueryService creditQueryService;


    @Override
    public Request convertorToRequest(Object obj) {
        TcfqLendTrialRequest yzfLendTrial = JSONObject
                .parseObject(obj.toString(), TcfqLendTrialRequest.class);
        long beginTime = System.currentTimeMillis();
        ValidateUtil.validate(yzfLendTrial);
        logger.info("试算静态验证成功,cost:{}", System.currentTimeMillis() - beginTime);
        /////////翼支付对接参照数禾标准文档，所以不需要转换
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
        List<TcfqLendTrialResponse.TcfqLendTrialPlanSubClass> plans = new ArrayList<>();
        for (LendTrialPlanResponse trialPlan : reponse.getRepayPlans()) {
            plans.add(TcfqLendTrialResponse.TcfqLendTrialPlanSubClass.tcfqLendTrialPlanSubClassBuilder()
                    .periodNo(trialPlan.getPeriodNo())
                    .dueTime(trialPlan.getDueTime())
                    .amount(trialPlan.getAmount())
                    .principal(trialPlan.getPrincipal())
                    .fee(trialPlan.getFee())
                    .warrantyFee(trialPlan.getWarrantyFee())
                    .build());
        }
        ;
        /////// 获取IRR用户定价
        LendTrialResp resp = (LendTrialResp) HttpReqContextLocal.getArgs().get("serviceData");
        BigDecimal customerIrr = (resp.getCustomerIRR() == null) ? new BigDecimal(0) : resp.getCustomerIRR();
        ////// 账户可用额度
        UserInfo userInfo = userInfoLocalService.getUserByCuidAndChannel(reponse.getUserId(), HttpReqContextLocal.getChannel());
        //查询授信账户信息
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(userInfo.getUid(), HttpReqContextLocal.getChannel());
        return TcfqLendTrialResponse.tcfqLendTrialResponseBuilder()
                .userId(reponse.getUserId())
                .requestNo(reponse.getRequestNo())
                .actualAmount(reponse.getActualAmount())
                .repayAmount(reponse.getRepayAmount())
                .remark(reponse.getRemark())
                .rateDesc(reponse.getRateDesc())
                .availableAmount(queryCreditResponse.getMaxAmount())
                .annulFeeRate(customerIrr.setScale(2, RoundingMode.DOWN).floatValue())
                .repayPlans(plans)
                .bankAreas(reponse.getBankAreas())
                .result(reponse.getResult())
                .reasonCode(reponse.getReasonCode())
                .reasonMsg(reponse.getReasonMsg())
                .build();
    }

    ;

}
