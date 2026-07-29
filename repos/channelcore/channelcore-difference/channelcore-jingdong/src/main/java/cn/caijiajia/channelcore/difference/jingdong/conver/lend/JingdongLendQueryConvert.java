package cn.caijiajia.channelcore.difference.jingdong.conver.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRepaymentPlan;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.lend.JingdongLendQueryRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.lend.JingdongLendQueryResponse;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.InitializingBean;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@HttpHandlerConvertor(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "lendQuery")
public class JingdongLendQueryConvert extends JingdongGroovyHttpConvertor implements InitializingBean {
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private ConfigsUtil configsUtil;
    private Map<String, Object> assetBankMap = Maps.newHashMap();

    @Override
    public Request convertorToRequest(Object obj) {
        JingdongLendQueryRequest jingdongLendQuery = JSON
                .parseObject(obj.toString(), JingdongLendQueryRequest.class);
        ValidateUtil.validate(jingdongLendQuery);
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(jingdongLendQuery.getPaymentNo(),
                HttpReqContextLocal.getChannel());
        if (lendOrder == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
        }
        return LendQueryRequest.builder()
                .userId(lendOrder.getCuid())
                .thirdOrderNo(jingdongLendQuery.getPaymentNo())
                .build();
    }

    @Override
    public Response convertToDto(Object obj) {
        LendQueryResponse resp = (LendQueryResponse) obj;
        LendOrder lendOrder = (LendOrder) HttpReqContextLocal.getArgs().get("serviceDataOrder");
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(lendOrder.getUid(), lendOrder.getChannel());
        JingdongLendQueryResponse.JingdongLendQueryResponseBuilder builder = JingdongLendQueryResponse.builder();

        builder.paymentNo(lendOrder.getSerial());
        builder.applyNo(queryCreditResponse.getApplyNo());
        builder.paymentAmount(lendOrder.getAmount().intValue());
        builder.loanTotalAmount(queryCreditResponse.getLimit());
        builder.loanSurplusAmount(queryCreditResponse.getMaxAmount());
        if (resp.getResult().equals(RespChannelCoreCode.STATUS_P.getCode())) {
            builder.paymentStatus("PROCESSING");
        } else if (resp.getResult().equals(RespChannelCoreCode.STATUS_F.getCode())) {
            builder.paymentStatus("FAILURE");
        } else {
            builder.paymentStatus("SUCCESS");
            builder.mhtPaymentNo(lendOrder.getOrderNo());
            builder.paymentTime(Optional.ofNullable(lendOrder.getLentTime()).map(DateUtil::convertSimpleTimeString).orElse(null));
            //解析还款计划
            OrdersInfo ordersInfo = (OrdersInfo) HttpReqContextLocal.getArgs().get("serviceData");
            List<JingdongRepaymentPlan> planslist = new ArrayList<>();
            builder.repaymentPlanList(planslist);
            for (OrdersInfo.PlanInfo planResp : ordersInfo.getPlanInfoList()) {
                planslist.add(JingdongRepaymentPlan.builder()
                        .paymentPeriod(String.valueOf(planResp.getStageNo()))
                        //第一期起息日为借款时间，第二期开始起息日为前一期的应还日期+1天
                        .interestStartTime(planResp.getStageNo() == 1 ? DateUtil.convertSimpleTimeString(lendOrder.getLentTime()) : DateUtil.convertSimpleTimeString(new Date(ordersInfo.getPlanInfoList().get(planResp.getStageNo() - 2).getRepaymentDate().getTime() + 86400000)))
                        .interestEndTime(DateUtil.convertSimpleTimeString(planResp.getRepaymentDate()))
                        .repaymentDate(DateUtil.convertSimpleTimeString(planResp.getRepaymentDate()))
                        .totalAmount(planResp.getAmount())
                        .principalAmount(planResp.getPrincipal())
                        .interestAmount(planResp.getFee())
                        .guaranteeAmt(planResp.getWarrantyFee())
                        .build());
            }
            // 实际出资方信息优化
            JSONObject channelParam = configsUtil.getChannelParam(HttpReqContextLocal.getChannel());
            JSONObject assetBankMapJson = channelParam.getJSONObject("assetBankMap");
            if (assetBankMapJson != null && !assetBankMapJson.isEmpty()) {
                assetBankMap.putAll(assetBankMapJson.getInnerMap());
            }
            builder.realLenderInfo(ImmutableMap.of("realLenderId", (assetBankMap.get(ordersInfo.getBank()) != null ?
                    assetBankMap.get(ordersInfo.getBank()) : "")));

            final BigDecimal annualFeeRate = ordersInfo.getAnnualFeeRate();
            final BigDecimal capitalIRR = ordersInfo.getCapitalIRR();
            if (annualFeeRate != null && capitalIRR != null) {
                // 融担费率
                builder.guaranteeAnnualRate(String.format("%.6f", BigDecimal.valueOf(ordersInfo.getAnnualFeeRate().doubleValue() / 100).subtract(capitalIRR).doubleValue()));
                // 年化利率（单利）
                builder.annualRateSingle(String.format("%.6f", capitalIRR.doubleValue()));
            }
        }
        JingdongLendQueryResponse jingdongLendQueryResponse = builder.build();
        jingdongLendQueryResponse.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        jingdongLendQueryResponse.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        return jingdongLendQueryResponse;

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        assetBankMap.put("FOCUS_LOAN", "huanbei_001_fz01");
        assetBankMap.put("HTBANK", "huanbei_001_ht01");
        assetBankMap.put("AIBANK","huanbei_001_bx01");
        assetBankMap.put("NJBANK","huanbei_001_nj01");
    }

}
