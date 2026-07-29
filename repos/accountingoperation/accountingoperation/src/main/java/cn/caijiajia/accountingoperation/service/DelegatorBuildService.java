package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.bo.offlinerepay.DealWithTaskBo;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.defaultcard.DefaultDebitCardQueryReq;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.order.*;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.tradecommon.tradebase.enums.BizTypeCode;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

/**
 * date 2019/6/24
 * time 下午4:48
 *
 * @author lilongsheng
 */
@Component
@Slf4j
public class DelegatorBuildService {

    @Autowired
    private LoanCustomerFeignClientProxy loanCustomerFeignClientProxy;

    @Autowired
    private LoanFeignClient loanFeignClient;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;
    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;

    @Autowired
    private CardCommonService cardCommonService;

    private static final String ORDER_INFO_LIST = "orderInfoList";
    private static final String BUSINESS_TYPES = "businessTypes";
    private static final String THIRD_ORDER_NO = "thirdOrderNo";

//    public DealWithTaskBo buildSubmitDelegator(SubmitTaskReq submitTaskReq) throws UnsupportedEncodingException {
//        JSONObject userInfo = getUserName(submitTaskReq.getStarter());
//        Map<String, Object> result = flowEngineFeignDelegator.completeTask(submitTaskReq.getTaskId(), submitTaskReq.getStarter(), URLEncoder.encode(userInfo.getJSONObject("data").getString("employeeName"), "UTF-8"), submitTaskReq);
//        return setDealWithTaskBo(result, submitTaskReq.getOrderNo(), submitTaskReq.getTaskId());
//    }

    private DealWithTaskBo setDealWithTaskBo(Map<String, Object> resultMap, String orderNo, String taskId) {
        DealWithTaskBo dealWithTaskBo = new DealWithTaskBo();
        if (Objects.isNull(resultMap)) {
            log.error("工单系统返回异常，请查看详情，工单号：{},工单任务id:{}", orderNo, taskId);
            throw new CjjClientException(12002, "工单系统返回异常，请查看详情");
        }
        dealWithTaskBo.setCode((Integer) resultMap.get("code"));
        dealWithTaskBo.setStatus((Integer) resultMap.get("status"));
        dealWithTaskBo.setMessage(resultMap.get("message").toString());
        dealWithTaskBo.setErrorLevel(resultMap.get("errorLevel").toString());
        return dealWithTaskBo;
    }

//    public void buildCloseTaskDelegator(CloseTaskReq closeTaskReq) throws UnsupportedEncodingException {
//        JSONObject userInfo = getUserName(closeTaskReq.getOperator());
//        flowEngineFeignDelegator.closeTask(closeTaskReq.getTaskId(), closeTaskReq.getOperator(), URLEncoder.encode(userInfo.getJSONObject("data").getString("employeeName"), "UTF-8"), closeTaskReq);
//    }

//    private JSONObject getUserName(String operator) {
//        Map<String, String> params = Maps.newHashMap();
//        params.put("userName", operator);
//        return innerssoFeignDelegator.getUserInfo(params);
//    }

//    public DealWithTaskBo buildRejectDelegator(RejectTaskReq rejectTaskReq) throws UnsupportedEncodingException {
//        JSONObject userInfo = getUserName(rejectTaskReq.getStarter());
//        Map<String, Object> resultMap = flowEngineFeignDelegator.rejectTask(rejectTaskReq.getTaskId(), rejectTaskReq.getStarter(), URLEncoder.encode(userInfo.getJSONObject("data").getString("employeeName"), "UTF-8"), rejectTaskReq);
//        return setDealWithTaskBo(resultMap, rejectTaskReq.getOrderNo(), rejectTaskReq.getTaskId());
//    }

//    @Deprecated
//    public CreateProcessResp createProcess(CreateProcessReq req) {
//        JSONObject userInfo = getJsonObject(req);
//
//        Map<String, Object> resultMap;
//        Map<String, Integer> timeout = configs.getFlowEngineCreateProcessHttpTimeout();
//        //
////        if (timeout != null) {
////            Integer connectTimeout = timeout.get("connectTimeout");
////            Integer socketTimeout = timeout.get("socketTimeout");
////            if (connectTimeout != null && socketTimeout != null) {
////                httpClient.setTimeoutOnce(connectTimeout, socketTimeout);
////            }
////        }
//        try {
//            resultMap = flowEngineFeignDelegator.createProcess(req.getStarter(), URLEncoder.encode(userInfo.getJSONObject("data").getString("employeeName"), "UTF-8"), req);
//            CreateProcessResp createProcessResp = new CreateProcessResp();
//            BeanUtils.copyProperties(resultMap, createProcessResp);
//            return createProcessResp;
//        } catch (Exception e) {
//            throw new CjjServerException(e);
//        }
//    }

//    private JSONObject getJsonObject(CreateProcessReq req) {
//        Map<String, Object> variables = req.getVariables();
//
//        if (variables == null) {
//            variables = new HashMap<>();
//            req.setVariables(variables);
//        }
//
//        variables.put("dueDate", req.getDueDate());
//        variables.put("loopCount", "0");
//        variables.put("needLoop", req.getNeedLoop());
//        variables.put("orderAt", req.getOrderAt());
//        variables.put("orderNo", req.getOrderNo());
//        variables.put("orderType", req.getOrderType());
//
//
//        JSONObject userInfo = getUserName(req.getStarter());
//        if (userInfo == null || userInfo.getJSONObject("data") == null || userInfo.getJSONObject("data").getString("employeeName") == null) {
//            throw new CjjClientException(ErrorResponseConstants.EMPLOYEE_NOT_EXIST_CODE, ErrorResponseConstants.EMPLOYEE_NOT_EXIST_MSG);
//        }
//        variables.put("starter", req.getStarter() + "_" + userInfo.getJSONObject("data").getString("employeeName"));
//        if (WorkOrderTypeEnum.ACCOUNT_ADJUST.toString().equals(req.getOrderType())
//                || WorkOrderTypeEnum.OFFLINE_REPAY.toString().equals(req.getOrderType())) {
//            variables.put("departmentId", userInfo.getJSONObject("data").getInteger("departmentId").toString());
//        }
//        return userInfo;
//    }

//    public String getWorkOrderDetail(String workOrderNo) {
//        Map<String, Object> workOrderDetail = flowEngineFeignDelegator.getWorkOrderDetail(workOrderNo);
//        if (workOrderDetail.containsKey(THIRD_ORDER_NO)) {
//            return workOrderDetail.get(THIRD_ORDER_NO).toString();
//        } else {
//            return StringUtils.EMPTY;
//        }
//    }

    public CustomerResp getCustomerByCustomerNo(String customerNo) {
//        return loanFeignDelegator.getCustomerByCustomerNo(customerNo);
        return loanCustomerFeignClientProxy.get(customerNo);
    }

    public GetStageOrdersResp getOrders(GetStageOrdersReq getStageOrdersReq) {

        Map<String, Object> map = loanFeignClientProxy.getStageOrders(
                getStageOrdersReq.getUid(),
                getStageOrdersReq.getOrderNo(),
                getStageOrdersReq.getBusinessTypes(),
                getStageOrdersReq.getCreationSerial(),
                getStageOrdersReq.getIncludePlan(),
                getStageOrdersReq.getAccountNo(),
                getStageOrdersReq.getStatuses(),
                getStageOrdersReq.getIncludeCardNo(),
                getStageOrdersReq.getChannel()
        );
        log.info("getOrders result is {}", JSONObject.toJSONString(map));
        List<OrderInfo> orderInfos = JSON.parseArray(JSONObject.toJSONString(map.get(ORDER_INFO_LIST)), OrderInfo.class);
        return GetStageOrdersResp.builder().orderInfoList(orderInfos).build();
//
//        Map<String, String> param = JSON.parseObject(JSON.toJSONString(getStageOrdersReq), new TypeReference<Map<String, String>>() {
//        });
//        if (getStageOrdersReq.getBusinessTypes() != null) {
//            param.put(BUSINESS_TYPES, Joiner.on(",").join(getStageOrdersReq.getBusinessTypes()));
//        }
//        Map<String, Object> stageOrders = loanFeignDelegator.getStageOrders(param);
//        List<OrderInfo> orderInfos = JSON.parseArray(stageOrders.get(ORDER_INFO_LIST).toString(), OrderInfo.class);
//        return GetStageOrdersResp.builder().orderInfoList(orderInfos).build();
    }

    public String getUserInfoByMobileWithAllStatus(String mobile) {
//        UserVo infoByMobile = userFeignDelegator.getUserInfoByMobileWithAllStatus(mobile);
        UserVo infoByMobile = userFeignClient.getUserInfoByMobileWithAllStatus(mobile);
        if (Objects.isNull(infoByMobile)) {
            throw new CjjClientException(12101, "根据手机号查不到用户信息");
        }
        return infoByMobile.getUid();
    }

    public StageOrdersResp getOrdersInfo(StageOrdersReq stageOrdersReq) {
        StageOrdersResp stageOrdersResp = loanFeignClientProxy.getOrdersInfo(stageOrdersReq.getUid(),
                                                                             stageOrdersReq.getBusinessTypes(),
                                                                             stageOrdersReq.getOrderNo(),
                                                                             stageOrdersReq.getStatuses(),
                                                                             stageOrdersReq.getIncludePlan(),
                                                                             stageOrdersReq.getQueryArchivedData(), false);
        return stageOrdersResp;
    }

    public TransResultStatus cancelCreateOrder(CancelOrderReq cancelOrderReq) {
//        Map<String, String> params = new HashMap<>();
//        params.put("couponId", cancelOrderReq.getCouponId());
//        params.put("loanStatus", cancelOrderReq.getLoanStatus());
//        params.put("merchSerial", cancelOrderReq.getMerchSerial());
//        params.put("shouldRestoreLimit", cancelOrderReq.getShouldRestoreLimit() == null ? "true" : String.valueOf(cancelOrderReq.getShouldRestoreLimit()));
//        params.put("isLoanPay", cancelOrderReq.getIsLoanPay() == null ? "true" : String.valueOf(cancelOrderReq.getIsLoanPay()));
//
//        if (cancelOrderReq.getOrderType() != null) {
//            params.put("orderType", cancelOrderReq.getOrderType().toString());
//        }
//        if (cancelOrderReq.getPrincipal() != null) {
//            params.put("principal", cancelOrderReq.getPrincipal().toString());
//        }
//        return loanFeignDelegator.cancelCreateOrder(cancelOrderReq.getCreationSerial(), params);
        return loanFeignClient.cancelCreateOrder(
                cancelOrderReq.getCreationSerial(),
                cancelOrderReq.getCouponId(),
                cancelOrderReq.getLoanStatus(),
                cancelOrderReq.getMerchSerial(),
                cancelOrderReq.getShouldRestoreLimit(),
                cancelOrderReq.getIsLoanPay(),
                cancelOrderReq.getOrderType(),
                cancelOrderReq.getPrincipal(),
                cancelOrderReq.getIsIgnore()
        );

    }

    public DefaultDebitCardResp getDefaultDebitCard(String uid, String businessType, String bank, String channel) {
        try {
            Set<String> bizTypes = Arrays.stream(cn.caijiajia.cardengine.common.constant.BizTypeCode.values()
            ).map(it -> it.name()).collect(Collectors.toSet());
            if (!bizTypes.contains(businessType)) {
                return null;
            }
            DefaultDebitCardQueryReq req = new DefaultDebitCardQueryReq();
            if (BizTypeCode.isJxd(businessType)) {
                req.setSystemNo(SystemNoCode.LANSHAN);
            } else {
                cardCommonService.convertSystemNoAndBizType(channel, req);
            }
            req.setBizType(cn.caijiajia.cardengine.common.constant.BizTypeCode.valueOf(businessType));
            req.setRequestSource(Constants.REQUEST_SOURCE);
            req.setUid(uid);
            req.setAssetBank(BankEnum.valueOf(bank));
            return signDebitCardFeignClient.fetchDefaultDebitCard(TradeUtils.toMap(JSON.toJSONString(req)));
        }catch (Exception ex){
            log.warn("fetchDefaultDebitCard error",ex);
            return null;
        }
    }

    public DefaultDebitCardResp fetchDefaultDebitCard(@Valid DefaultDebitCardQueryReq req) {
//        return cardengineFeignDelegator.fetchDefaultDebitCard(toMap(JSON.toJSONString(req)));
        return signDebitCardFeignClient.fetchDefaultDebitCard(toMap(JSON.toJSONString(req)));
    }

    public static Map<String, String> toMap(String jsonStr) {
        if (jsonStr == null) {
            return null;
        } else {
            JSONObject jo = JSON.parseObject(jsonStr);
            Map<String, String> map = Maps.newHashMap();
            Iterator var3 = jo.entrySet().iterator();

            while (var3.hasNext()) {
                Map.Entry entry = (Map.Entry) var3.next();
                map.put(String.valueOf(entry.getKey()), String.valueOf(entry.getValue()));
            }

            return map;
        }
    }

}
