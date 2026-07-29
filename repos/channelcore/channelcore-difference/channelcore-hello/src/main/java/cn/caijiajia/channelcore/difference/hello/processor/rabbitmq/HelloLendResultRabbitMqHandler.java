//package cn.caijiajia.channelcore.difference.hello.processor.rabbitmq;
//
//import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
//import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
//import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
//import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
//import cn.caijiajia.channelcore.difference.hello.entity.webvo.credit.HelloCreditResultNotifyBo;
//import cn.caijiajia.channelcore.difference.hello.entity.webvo.lend.HelloLendResultPush;
//import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
//import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
//import cn.caijiajia.channelcore.entity.webvo.defaults.LendResultPush;
//import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
//import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
//import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
//import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
//import cn.caijiajia.channelcore.exception.BizException;
//import cn.caijiajia.channelcore.facade.Request;
//import cn.caijiajia.channelcore.facade.Response;
//import cn.caijiajia.channelcore.module.remoting.AbsRabbitmqHandlerService;
//import cn.caijiajia.channelcore.module.remoting.annotation.RabbitMqHandler;
//import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
//import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
//import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
//import cn.caijiajia.channelcore.service.common.CommonService;
//import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
//import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
//import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
//import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
//import cn.caijiajia.channelcore.service.common.user.IUserService;
//import cn.caijiajia.channelcore.service.config.ConfigsUtil;
//import cn.caijiajia.channelcore.utils.DateUtil;
//import cn.caijiajia.channelcore.utils.NumberUtil;
//import cn.caijiajia.lendengine.common.constant.LendStatusCode;
//import cn.caijiajia.loan.common.bo.OrdersInfo;
//import com.alibaba.fastjson.JSON;
//import com.alibaba.fastjson.JSONObject;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//
//import javax.annotation.Resource;
//import java.math.BigDecimal;
//import java.util.Date;
//import java.util.List;
//import java.util.Map;
//
///**
// * 借款结果推送处理器
// */
//@Slf4j
//@RabbitMqHandler(routeName = HelloSystemConstant.RouteName_Code, routeKey = "channelcore.queue.lendResult", describe = "【消息】借款结果消息")
//public class HelloLendResultRabbitMqHandler extends AbsRabbitmqHandlerService<LendResultRabbitMqRequest, RabbitMqProcessResponse> {
//
//    @Resource
//    private IUserService userService;
//    @Resource
//    private ILendBasicService lendBasicService;
//    @Resource
//    private CommonService commonService;
//    @Resource
//    private ICardBasicService cardBasicService;
//    @Resource
//    private ILendQueryService lendQueryService;
//    @Resource
//    private ConfigsUtil configsUtil;
//    @Resource
//    private ICreditQueryService creditQueryService;
//
//    @Override
//    public void verifyParameter(LendResultRabbitMqRequest request) throws BizException {
//        LendResultRabbitMqRequest req = (LendResultRabbitMqRequest) request;
//        UserInfo userInfo = userService.queryByUid(req.getUid());
//        if (userInfo == null) {
//            logger.warn("非api渠道用户，拒绝处理....");
//            throw new BizException("非api渠道用户，拒绝处理....");
//        }
//    }
//
//    @Override
//    public RabbitMqProcessResponse handle(LendResultRabbitMqRequest request) {
//        logger.info("接收借款结果消息={}",JSON.toJSON(request));
//        String channel=HttpReqContextLocal.getChannel();
//        //判断是不是channelcore授信通过用户，如果是推送额度变更通知
//        UserApply ua=creditQueryService.getUserApplyPass(request.getUid(),channel);
//        if(null==ua){
//            log.info("哈啰借款成功推送额度变更授信成功记录不存在.uid:{}",request.getUid());
//            return RabbitMqProcessResponse.builder().build();
//        }
//        //调用公共借款结果处理逻辑
//        LendOrder lendOrder = lendBasicService.dealLendResult(request);
//        if (lendOrder == null) {
//            logger.warn("API用户在还呗APP借款或已经处理完毕的放款消息");
//            return null;
//        }
//        //放款成功且是本渠道授信通过用户推送额度
//        if (request.getLendStatus() == LendStatusCode.lent) {
//            QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(ua.getUid(), ua.getChannel());
//            JSONObject channelParam = configsUtil.getChannelParam(ua.getChannel());
//            if (null == channelParam) {
//                log.warn("哈啰授信结果通知->非api渠道:{}..", ua.getChannel());
//                return RabbitMqProcessResponse.builder().build();
//            }
//
//            HelloCreditResultNotifyBo notifyBo = new HelloCreditResultNotifyBo();
//            notifyBo.setResult(HelloCreditResultRabbitMqHandler.creditStatus.get(queryCreditResponse.getResult()));
//            notifyBo.setCreditApplyId(ua.getSerial());
//
//            if (StringUtils.equals(RespChannelCoreCode.STATUS_F.getCode(), queryCreditResponse.getResult())) {
//                //授信拒绝
//                notifyBo.setInValidateTime(HelloCreditResultRabbitMqHandler.VALIDATE_TIME);
//                notifyBo.setMsg(queryCreditResponse.getReasonMsg());
//            } else if (StringUtils.equals(RespChannelCoreCode.STATUS_S.getCode(), queryCreditResponse.getResult())) {
//                //授信成功
//                Map<String, Object> args = HttpReqContextLocal.getArgs();
//                AccountsResp accountResp = (AccountsResp) args.get("account");
//                List<Float> loanRate = queryCreditResponse.getLoanRate();
//                BigDecimal intRate = NumberUtil.multiply(loanRate.get(0), 10000);
//
//                notifyBo.setValidateTime(HelloCreditResultRabbitMqHandler.VALIDATE_TIME);
//                notifyBo.setIntRate(intRate.intValue());
//                notifyBo.setCreditQuota(accountResp.getLimit());
//                notifyBo.setAvailableQuota(accountResp.getAvailableLimit());
//                notifyBo.setPeriod(queryCreditResponse.getLoanTerm());
//            }
//
//            //通知第三方
//            commonService.egressPost(ua.getChannel(), "creditResultNotify", notifyBo, null);
//        }
//
//        //直接调用借款结果查询接口返回消息体
//        LendResultPush lendResultPush = getOrderInfo(lendOrder.getSerial(), lendOrder.getCuid());
//        OrdersInfo ordersInfo = (OrdersInfo) HttpReqContextLocal.get().getArguments().get("serviceData");
//        HelloLendResultPush helloLendResultPush;
//        if (RespChannelCoreCode.STATUS_S.getCode().equals(lendResultPush.getResult())) {
//            helloLendResultPush = HelloLendResultPush.builder()
//                    .result(0)
//                    .errMsg(lendResultPush.getReasonMsg())
//                    .payCard(cardBasicService.getCardByCardId(ordersInfo.getLendCardId()).getCard().getCardNo())
//                    .payAmount(ordersInfo.getOrderAmount())
//                    .payDate(DateUtil.convert2Str(new Date(lendResultPush.getResultTime()), DateUtil.STANDARD_DATE_TIME_FORMAT))
//                    .loanApplyId(lendOrder.getSerial())
//                    .build();
//
//        } else if (RespChannelCoreCode.STATUS_F.getCode().equals(lendResultPush.getResult())) {
//            helloLendResultPush = HelloLendResultPush.builder()
//                    .result(1)
//                    .errMsg(lendResultPush.getReasonMsg())
//                    .build();
//        } else if (RespChannelCoreCode.STATUS_P.getCode().equals(lendResultPush.getResult())) {
//            helloLendResultPush = HelloLendResultPush.builder()
//                    .result(2)
//                    .errMsg(lendResultPush.getReasonMsg())
//                    .loanApplyId(lendOrder.getSerial())
//                    .build();
//        } else {
//            helloLendResultPush = HelloLendResultPush.builder()
//                    .result(3)
//                    .errMsg(lendResultPush.getReasonMsg())
//                    .loanApplyId(lendOrder.getSerial())
//                    .build();
//        }
//
//        //推送借款结果
//        commonService.egressPost(lendOrder.getChannel(), "lendResultNotify", helloLendResultPush, null);
//        return (RabbitMqProcessResponse) convertToDto(null);
//    }
//
//    private LendResultPush getOrderInfo(String thirdOrderNo, String userId) {
//        String channel = HttpReqContextLocal.getChannel();
//
//
//        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(thirdOrderNo, channel);
//        if (lendOrder == null) {
//            throw new BizException(ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode(),
//                    ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getMsg());
//        }
//
//        LendResultPush lendResultPush = LendResultPush.builder()
//                .userId(userId)
//                .thirdOrderNo(thirdOrderNo)
//                .build();
//
//        convertResult(lendOrder, lendResultPush);
//        lendResultPush.setResultTime(lendOrder.getUpdatedAt().getTime());
//        //调用公共查询订单逻辑
//        OrdersInfo ordersInfo = null;
//        try {
//            LendQueryReq lendQueryReq = new LendQueryReq();
//            lendQueryReq.setUid(lendOrder.getUid());
//            lendQueryReq.setOrderNo(lendOrder.getOrderNo());
//            ordersInfo = lendQueryService.lendQuery(lendQueryReq);
//            //将公共service响应放入threadLocal方便convert层取值
//            HttpReqContextLocal.get().getArguments().put("serviceData", ordersInfo);
//        } catch (Exception e) {
//            logger.warn("借款订单查询失败", e);
//        }
//        return lendResultPush;
//    }
//
//    private void convertResult(LendOrder lendOrder, LendResultPush response) {
//        LendOrderStatusEnum status = LendOrderStatusEnum.valueOf(lendOrder.getLoanStatus());
//        switch (status) {
//            case SUBMIT_FAIL:
//                response.setResult(RespChannelCoreCode.STATUS_F.getCode());
//                response.setReasonCode(ChannelBusinessErrorEnum.SUBMIT_FAIL.getCode());
//                response.setReasonMsg(ChannelBusinessErrorEnum.SUBMIT_FAIL.getMsg());
//                break;
//            case LEND_FAIL: {
//                response.setResult(RespChannelCoreCode.STATUS_F.getCode());
//                response.setReasonCode(ChannelBusinessErrorEnum.LEND_FAIL.getCode());
//                response.setReasonMsg(ChannelBusinessErrorEnum.LEND_FAIL.getMsg());
//                break;
//            }
//            case LEND_SUCCESS:
//            case PAY_OFF:
//                response.setResult(RespChannelCoreCode.STATUS_S.getCode());
//                break;
//            case PROCESSING:
//                response.setResult(RespChannelCoreCode.STATUS_P.getCode());
//                break;
//            case CREATED:
//                response.setResult(RespChannelCoreCode.STATUS_U.getCode());
//                break;
//            default:
//                response.setResult(RespChannelCoreCode.STATUS_U.getCode());
//        }
//
//    }
//
//    @Override
//    public Object convertToDo(Request request) {
//        return null;
//    }
//
//    @Override
//    public Response convertToDto(Object value) {
//        return RabbitMqProcessResponse.builder().build();
//    }
//
//}
