package cn.caijiajia.channelcore.difference.aqy.service.lend;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.aqy.entity.notify.AqyLendResultNotify;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendAuditStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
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
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * @author wuxiaoxing
 * @date 2022/11/2 15:05
 */
@Slf4j
@Service
public class AqyLendResultService implements ILendResultService {

    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Autowired
    private LendFeignClient lendFeignClient;
    @Resource
    private ILendQueryService lendQueryService;
    @Resource
    private CommonService commonService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.AQY_ROUTENAME;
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
            log.warn("没有借款提交记录,innerSerial: {}", request.getInnerSerial());
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
        }
        //借款审核通知
        LendQueryReq lendQueryReq = new LendQueryReq();
        lendQueryReq.setUid(lendOrder.getUid());
        lendQueryReq.setOrderNo(lendOrder.getOrderNo());
        OrdersInfo ordersInfo = lendQueryService.lendQuery(lendQueryReq);
        auditResultNotify(lendOrder, ordersInfo);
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
        LendQueryReq lendQueryReq = new LendQueryReq();
        lendQueryReq.setUid(lendOrder.getUid());
        lendQueryReq.setOrderNo(lendOrder.getOrderNo());
        OrdersInfo ordersInfo = lendQueryService.lendQuery(lendQueryReq);
        auditResultNotify(lendOrder, ordersInfo);
    }

    private void auditResultNotify(LendOrder lendOrder, OrdersInfo ordersInfo) {
        if (LendOrderStatusEnum.CREATED.name().equals(lendOrder.getLoanStatus())
                || LendOrderStatusEnum.PROCESSING.name().equals(lendOrder.getLoanStatus())
                || LendOrderStatusEnum.SUBMIT_FAIL.name().equals(lendOrder.getLoanStatus())) {
            return;
        }
        BigDecimal interestRate = Optional.ofNullable(ordersInfo).map(OrdersInfo::getAnnualFeeRate).map(rate -> rate.setScale(2, RoundingMode.DOWN)).orElse(null);
        AqyLendResultNotify aqyLendResultNotify = AqyLendResultNotify.builder()
                .thirdOrderNo(lendOrder.getSerial())
                .userId(lendOrder.getCuid())
                .result(convertAuditStatus(lendOrder))
                .reasonMsg(lendOrder.getMessage())
                .assetBank("还呗合作持牌机构")
                .annulFeeRate(interestRate)
                .resultTime(lendOrder.getUpdatedAt().getTime())
                .build();
        commonService.egressPost(SystemConstant.AQY_ROUTENAME,"lendAuditNotify", aqyLendResultNotify, null, null);
    }

    public String convertAuditStatus(LendOrder lendOrder) {
        if (LendAuditStatusEnum.AUDITED.getCode().equals(lendOrder.getAuditStatus())) {
            LendOrderStatusEnum lendOrderStatus = LendOrderStatusEnum.valueOf(lendOrder.getLoanStatus());
            switch (lendOrderStatus) {
                case SUBMIT_FAIL:
                case LEND_FAIL:
                    return "F";
                case PAY_OFF:
                case LEND_SUCCESS:
                case EXCEED:
                    return "S";
                default:
                    return null;
            }
        } else if (LendAuditStatusEnum.REJECTED.getCode().equals(lendOrder.getAuditStatus())) {
            return "F";
        } else {
            return null;
        }
    }

}
