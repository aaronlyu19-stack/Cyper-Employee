package cn.caijiajia.channelcore.difference.skzx.service.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.constants.lend.ResultStatusEnum;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.MemBenefits;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity.ServiceFeePlanInfo;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.SkzxLendResultNotify;
import cn.caijiajia.channelcore.difference.skzx.service.equity.SkzxEquityService;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendResultService;
import cn.caijiajia.lendengine.common.resp.GetLendResultV2Resp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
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
public class SkzxLendResultServiceImpl implements ILendResultService {

    @Resource
    private ILendBasicService lendBasicService;

    @Resource
    private CommonService commonService;

    @Autowired
    private BizFlowExeService bizFlowExeService;

    @Autowired
    private LendFeignClient lendFeignClient;

    @Autowired
    private SkzxLendOrderService skzxLendOrderService;

    @Autowired
    private ILendQueryService lendQueryService;

    @Autowired
    private SkzxAgreementService skzxAgreementService;

    @Autowired
    private EquityServiceProxy equityServiceProxy;

    @Autowired
    private SkzxEquityService skzxEquityService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.SKZX_ROUTENAME;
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

        LendQueryReq lendQueryReq = new LendQueryReq();
        lendQueryReq.setUid(lendOrder.getUid());
        lendQueryReq.setOrderNo(lendOrder.getOrderNo());
        OrdersInfo ordersInfo = lendQueryService.lendQuery(lendQueryReq);

        //直接调用借款结果查询接口返回消息体
        SkzxLendResultNotify skzxLendResultNotify = SkzxLendResultNotify.builder()
                .userId(lendOrder.getCuid())
                .loanApplyNo(lendOrder.getSerial())
                .partnerLoanNo(lendOrder.getSerial())
                .build();
        skzxLendOrderService.converLoanStatus(lendOrder,skzxLendResultNotify);
        skzxLendResultNotify.setAgreementList(skzxAgreementService.buildAgreementList(lendOrder, skzxLendResultNotify.getLoanStatus()));
        skzxLendResultNotify.setPlanInfoList(skzxLendOrderService.buildPlanInfoList(ordersInfo,skzxLendResultNotify.getLoanStatus()));
        skzxLendResultNotify.setLoanInfo(skzxLendOrderService.buildLoanInfo(ordersInfo,lendOrder,skzxLendResultNotify.getLoanStatus()));
        /**
         * 借款成功 推送 借款审核通知 借款结果通知 还款计划
         * 借款失败 推送 借款审核通知
         */
        if(ResultStatusEnum.SUCCESS.getCode().equals(skzxLendResultNotify.getLoanStatus()) || ResultStatusEnum.FAIL.getCode().equals(skzxLendResultNotify.getLoanStatus())){
            // 权益订单信息存在时，填充权益信息
            putEquityInfoIfNecessary(lendOrder, skzxLendResultNotify);
            //推送借款结果
            HttpReqContextLocal.creation();
            HttpReqContextLocal.getArgs().put(SkzxConstants.BIZ_REQUEST_METHOD, "noticeLoanResult");
            commonService.egressPost(lendOrder.getChannel(), "lendResultNotify", skzxLendResultNotify, null, null);
        }
    }

    private void putEquityInfoIfNecessary(LendOrder lendOrder, SkzxLendResultNotify skzxLendResultNotify) {
        if (!Objects.equals(skzxLendResultNotify.getLoanStatus(), ResultStatusEnum.SUCCESS.getCode())) {
            return;
        }
        LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel(lendOrder.getSerial(), lendOrder.getChannel());

        // 查询权益订单信息
        EquityOrderInfoVO equityOrderInfoVO = equityServiceProxy.queryEquityOrderInfo(lendOrderExt, lendOrder);
        // 如果没有权益订单信息，则返回
        if (equityOrderInfoVO == null) {
            return;
        }
        // 权益信息
        MemBenefits memBenefits = skzxEquityService.buildMemBenefits(lendOrderExt, equityOrderInfoVO);
        if (memBenefits != null) {
            skzxLendResultNotify.setMemBenefits(memBenefits);
        }

        // 权益扣费计划
        List<ServiceFeePlanInfo> serviceFeePlanInfoList = skzxEquityService.buildServiceFeePlanInfoList(lendOrder, equityOrderInfoVO);
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(serviceFeePlanInfoList)) {
            skzxLendResultNotify.setServiceFeePlanInfoList(serviceFeePlanInfoList);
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
       return;
    }








}
