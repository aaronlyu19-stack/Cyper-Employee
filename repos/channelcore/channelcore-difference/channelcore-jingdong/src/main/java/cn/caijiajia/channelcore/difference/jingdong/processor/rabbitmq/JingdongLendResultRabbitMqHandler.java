package cn.caijiajia.channelcore.difference.jingdong.processor.rabbitmq;

import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.jingdong.absfactory.service.AbsFactoryNotifyService;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.entity.mqdto.JingdongLendResultNotifyBo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRepaymentPlan;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@RabbitMqHandler(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "channelcore.queue.lendResult", describe = "【消息】借款结果消息")
public class JingdongLendResultRabbitMqHandler extends AbsRabbitmqHandlerService<LendResultRabbitMqRequest, RabbitMqProcessResponse> implements InitializingBean {

    /**
     * 是否通知京东云工厂
     */
    private static final String CREDIT_NOTIFY_ABS_FACTORY = "creditNotifyAbsFactory";

    @Resource
    private IUserService userService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private CommonService commonService;
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private ILendQueryService lendQueryService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private AbsFactoryNotifyService absFactoryNotifyService;
    private Map<String, Object> assetBankMap = Maps.newHashMap();

    @Override
    public void verifyParameter(LendResultRabbitMqRequest request) throws BizException {
        UserInfo userInfo = userService.queryByUid(request.getUid());
        if (userInfo == null) {
            logger.warn("非api渠道用户，拒绝处理....");
            throw new BizException("非api渠道用户，拒绝处理....");
        }
    }

    @Override
    public RabbitMqProcessResponse handle(LendResultRabbitMqRequest request) throws ServiceException {
        logger.info("京东接收借款结果消息 : {}", JSON.toJSON(request));
        String channel = HttpReqContextLocal.getChannel();
        //调用公共借款结果处理逻辑
        LendOrder lendOrder = lendBasicService.dealLendResult(request);
        if (lendOrder == null) {
            logger.warn("API用户在还呗APP借款或已经处理完毕的放款消息");
            return RabbitMqProcessResponse.builder().build();
        }
        //判断是不是channelcore授信通过用户，如果是推送额度变更通知
        QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(lendOrder.getUid(), lendOrder.getChannel());
        JingdongLendResultNotifyBo.JingdongLendResultNotifyBoBuilder requestBody =
                JingdongLendResultNotifyBo.builder();
        requestBody.bizCode(RespJingdongSysCode.SUCCESS.getCode());
        requestBody.bizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        requestBody.paymentNo(lendOrder.getSerial());
        requestBody.applyNo(queryCreditResponse.getApplyNo());
        requestBody.paymentAmount(lendOrder.getAmount().intValue());
        requestBody.loanTotalAmount(queryCreditResponse.getLimit());
        requestBody.loanSurplusAmount(queryCreditResponse.getMaxAmount());
        if (request.getLendStatus() == LendStatusCode.lent) {
            requestBody.paymentStatus("SUCCESS");
            requestBody.mhtPaymentNo(lendOrder.getOrderNo());
            requestBody.paymentTime(Optional.ofNullable(lendOrder.getLentTime()).map(DateUtil::convertSimpleTimeString).orElse(null));
            //解析还款计划
            LendQueryReq lendQueryReq = new LendQueryReq();
            lendQueryReq.setUid(lendOrder.getUid());
            lendQueryReq.setOrderNo(lendOrder.getOrderNo());
            OrdersInfo ordersInfo = lendQueryService.lendQuery(lendQueryReq);
            List<JingdongRepaymentPlan> planslist = new ArrayList<>();
            requestBody.repaymentPlanList(planslist);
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
            requestBody.realLenderInfo(ImmutableMap.of("realLenderId", (assetBankMap.get(ordersInfo.getBank()) != null ?
                    assetBankMap.get(ordersInfo.getBank()) : "")));
            final BigDecimal annualFeeRate = ordersInfo.getAnnualFeeRate();
            final BigDecimal capitalIRR = ordersInfo.getCapitalIRR();
            if (annualFeeRate != null && capitalIRR != null) {
                // 融担费率
                requestBody.guaranteeAnnualRate(String.format("%.6f", BigDecimal.valueOf(ordersInfo.getAnnualFeeRate().doubleValue() / 100).subtract(capitalIRR).doubleValue()));
                // 年化利率（单利）
                requestBody.annualRateSingle(String.format("%.6f", capitalIRR.doubleValue()));
            }
            // 推送京东云工厂
            final String creditNotifyAbsFactory = channelParam.getString(CREDIT_NOTIFY_ABS_FACTORY);
            if (Indicator.Y.name().equals(creditNotifyAbsFactory)) {
                // 授信通过后通知京东云工厂,发生异常暂时忽略,不影响正常流程
                try {
                    // 授信申请
                    absFactoryNotifyService.creditApplyNotify(lendOrder);
                } catch (Exception e) {
                    logger.error("absFactoryNotify error", e);
                }
            }
        } else if (request.getLendStatus() == LendStatusCode.rejected || request.getLendStatus() == LendStatusCode.lendFailed) {
            requestBody.paymentStatus("FAILURE");
        } else {
            logger.info("状态非法 {} {}", request.getLendStatus(), request.getOrderNo());
            return RabbitMqProcessResponse.builder().build();
        }
        //推送借款结果
        JingdongResponseBody notifOut = commonService.egressPost(channel, "lendResultNotify",
                requestBody.build(), JingdongResponseBody.class);
        if (notifOut.getBizInfo() == null || ! RespJingdongSysCode.SUCCESS.getCode().equals(notifOut.getBizInfo().getBizCode())) {
            throw new ServiceException(new RuntimeException(notifOut.getBizInfo().getBizMsg()));
        }
        return convertToDto(null);
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public RabbitMqProcessResponse convertToDto(Object value) {
        return RabbitMqProcessResponse.builder().build();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        assetBankMap.put("FOCUS_LOAN", "huanbei_001_fz01");
        assetBankMap.put("HTBANK", "huanbei_001_ht01");
        assetBankMap.put("AIBANK","huanbei_001_bx01");
        assetBankMap.put("NJBANK","huanbei_001_nj01");
    }

}
