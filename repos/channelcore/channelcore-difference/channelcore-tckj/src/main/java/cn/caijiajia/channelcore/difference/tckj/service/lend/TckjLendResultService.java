package cn.caijiajia.channelcore.difference.tckj.service.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.tckj.constants.http.LendStatusEnum;
import cn.caijiajia.channelcore.difference.tckj.constants.http.TckjLendAuditStatusEnum;
import cn.caijiajia.channelcore.difference.tckj.entity.vo.LendOrderExtInfo;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend.TckjLendAuditNotify;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend.TckjLendResultNotify;
import cn.caijiajia.channelcore.difference.tckj.service.repay.TckjRepayPlanService;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendAuditStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendResultService;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayPlanServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.lendengine.common.resp.GetLendResultV2Resp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author wuxiaoxing
 * @date 2022/11/2 15:05
 */
@Slf4j
@Service
public class TckjLendResultService implements ILendResultService {

    @Resource
    private ILendBasicService lendBasicService;

    @Resource
    private CommonService commonService;

    @Autowired
    private ConfigsUtil configsUtil;

    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Autowired
    private BizFlowExeService bizFlowExeService;

    @Autowired
    private TckjRepayPlanService tckjRepayPlanService;

    @Autowired
    private LendFeignClient lendFeignClient;

    @Autowired
    private RepayPlanServiceImpl repayPlanService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.TCKJ_ROUTENAME;
    }


    @Override
    public void dealLendResult(LendResultRabbitMqRequest request) {
        String logJsonStr = JSON.toJSONString(request);
        log.info("接收借款结果消息 : {}", logJsonStr);

        //调用公共借款结果处理逻辑
        LendOrder lendOrder = lendBasicService.dealLendResult(request);
        if (lendOrder == null) {
            log.warn("API用户在还呗APP借款或已经处理完毕的放款消息");
            return;
        }

        Map<String, String> req = new HashMap<>();
        //此处用le的bizSerial获取状态
        req.put("bizSerial", request.getBizSerial());
        req.put("submitBizSerial", request.getBizSerial());
        GetLendResultV2Resp getLendResultResp = lendFeignClient.getLendResultV2(req);
        if (null == getLendResultResp) {
            log.warn("没有借款提交记录, {} ,innerSerial: {}", request.getInnerSerial());
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
        }

        //直接调用借款结果查询接口返回消息体
        TckjLendResultNotify tckjLendResultNotify = getTckjLendResultNotify(lendOrder);

        if ("lendFailed".equals(getLendResultResp.getRealLendStatus())) {
            LendOrderExtInfo extInfo = StringUtils.isNotBlank(lendOrder.getExtInfo()) ?
                    JSON.parseObject(lendOrder.getExtInfo(), LendOrderExtInfo.class) : new LendOrderExtInfo();
            int submitTimes = Objects.isNull(extInfo.getSubmitTimes()) ? 0 : extInfo.getSubmitTimes();
            extInfo.setSubmitTimes(submitTimes + 1);
            lendOrder.setExtInfo(JSON.toJSONString(extInfo));
            lendOrderWrapMapper.updateExtInfoByOrderNo(lendOrder.getOrderNo(), JSON.toJSONString(extInfo));
        }

        /**
         * 借款成功 推送 借款审核通知 借款结果通知 还款计划
         * 借款失败 推送 借款审核通知
         */

        if(LendStatusEnum.SUCCESS.getCode().equals(tckjLendResultNotify.getStatus())){
            //借款审核通知
            auditResultNotify(lendOrder);
            //推送借款结果
            commonService.egressPostForm(lendOrder.getChannel(), "lendResultNotify", tckjLendResultNotify, null, null);
            // 推送还款计划
            tckjRepayPlanService.convertRepayPlanAndNotify(lendOrder, null);
        }else {
            //借款审核通知
            auditResultNotify(lendOrder);
        }
    }


    @Override
    public void getAndDealLendResult(ResultHandleJobParams params) {
        if (CollectionUtils.isNotEmpty(params.getOrderNos())) {
            List<LendOrderExt> lendOrderExtList = lendBasicService.queryLendOrderExtsByOrderNos(params.getOrderNos());
            if (CollectionUtils.isNotEmpty(lendOrderExtList)) {
                for (LendOrderExt lendOrderExt : lendOrderExtList) {
                    dealResult(lendOrderExt);
                }
            }
        } else {
            queryAndDeal(params, 0L, params.getStartTime(), params.getEndTime());
        }

    }

    private void dealResult(LendOrderExt lendOrderExt) {
        bizFlowExeService.dealLendByBizFlow(lendOrderExt);
    }

    private void queryAndDeal(ResultHandleJobParams params, Long startId, Date startTime, Date endTime) {
        List<LendOrderExt> lendOrderExtList = lendBasicService.queryLendOrderExts(params.getChannel(),
                LendOrderExtStatusEnum.valueOf(params.getStatus()).name(), startTime, endTime, startId, params.getLimits());
        if (CollectionUtils.isNotEmpty(lendOrderExtList)) {
            for (LendOrderExt lendOrderExt : lendOrderExtList) {
                dealResult(lendOrderExt);
            }
            queryAndDeal(params, lendOrderExtList.get(lendOrderExtList.size() - 1).getId(), startTime, endTime);
        }
    }

    @Override
    public void lendAuditResultNotify(String serial, String channel) {
        LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(serial, channel);
        auditResultNotify(lendOrder);
    }

    private void auditResultNotify(LendOrder lendOrder){
        TckjLendAuditNotify tckjLendNotify = TckjLendAuditNotify.builder()
                .orderId(Long.valueOf(lendOrder.getSerial()))
                .amount(lendOrder.getAmount().intValue())
                .actualAmount(lendOrder.getAmount().intValue())
                .term(lendOrder.getStage())
                .status(convertAuditStatus(lendOrder))
                .reason(lendOrder.getMessage())
                .build();
        commonService.egressPostForm(lendOrder.getChannel(), "lendAuditResultNotify", tckjLendNotify, null, null);
    }

    public Integer convertAuditStatus(LendOrder lendOrder){
        if (LendAuditStatusEnum.AUDITED.getCode().equals(lendOrder.getAuditStatus())) {
            LendOrderStatusEnum lendOrderStatus = LendOrderStatusEnum.valueOf(lendOrder.getLoanStatus());
            switch (lendOrderStatus) {
                case SUBMIT_FAIL:
                    return TckjLendAuditStatusEnum.FAIL.getCode();
                case PAY_OFF:
                case LEND_SUCCESS:
                case EXCEED:
                    return TckjLendAuditStatusEnum.SUCCESS.getCode();
                case LEND_FAIL:
                    LendOrderExtInfo extInfo = StringUtils.isNotBlank(lendOrder.getExtInfo()) ?
                            JSON.parseObject(lendOrder.getExtInfo(), LendOrderExtInfo.class) : new LendOrderExtInfo();
                    int submitTimes = Objects.isNull(extInfo.getSubmitTimes()) ? 0 : extInfo.getSubmitTimes();
                    JSONObject channelParam = configsUtil.getChannelParam(lendOrder.getChannel());
                    Integer againRouteMaxTimes = channelParam.getInteger("againRouteMaxTimes");
                    Boolean againRoute = channelParam.getBoolean("againRoute");
                    if (BooleanUtils.isTrue(againRoute) && submitTimes < againRouteMaxTimes) {
                        return TckjLendAuditStatusEnum.AGAIN_ROUTE.getCode();
                    }else{
                        return TckjLendAuditStatusEnum.FAIL.getCode();
                    }
                default:
                    return TckjLendAuditStatusEnum.PROCESSING.getCode();
            }
        } else if (LendAuditStatusEnum.REJECTED.getCode().equals(lendOrder.getAuditStatus())) {
            return TckjLendAuditStatusEnum.FAIL.getCode();
        } else {
            return TckjLendAuditStatusEnum.PROCESSING.getCode();
        }
    }


    private TckjLendResultNotify getTckjLendResultNotify(LendOrder lendOrder) {

        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());

        return TckjLendResultNotify.builder()
                .orderId(Long.valueOf(lendOrder.getSerial()))
                .status(convertStatus(lendOrder))
                .annualInterestRateValue(String.format("%.4f", orderInfoResp.getAnnualFeeRate().doubleValue())+"%")
                .updateTime(Objects.nonNull(lendOrder.getLentTime())?lendOrder.getLentTime().getTime():lendOrder.getUpdatedAt().getTime())
                .desc(lendOrder.getMessage())
                .build();
    }


    public Integer convertStatus(LendOrder lendOrder) {
        LendOrderStatusEnum lendOrderStatusEnum=LendOrderStatusEnum.valueOf(lendOrder.getLoanStatus());
        switch (lendOrderStatusEnum){
            case LEND_SUCCESS:
            case PAY_OFF:
            case EXCEED:
                return LendStatusEnum.SUCCESS.getCode();
            case LEND_FAIL:
            case SUBMIT_FAIL:
                return LendStatusEnum.FAIL.getCode();
            default:
                return LendStatusEnum.PROCESSING.getCode();
        }
    }
}
