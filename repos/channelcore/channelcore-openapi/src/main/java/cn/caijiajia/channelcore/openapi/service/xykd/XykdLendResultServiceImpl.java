package cn.caijiajia.channelcore.openapi.service.xykd;

import cn.caijiajia.channelcore.config.service.handle.item.LendFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.LendOrderExtStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.constant.xykd.LoanFundMode;
import cn.caijiajia.channelcore.openapi.entity.xykd.XykdLendResultNotify;
import cn.caijiajia.channelcore.openapi.filedhandle.xykd.LendFieldHandleServiceImpl;
import cn.caijiajia.channelcore.service.bo.lend.LendQueryReq;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.channelcore.service.common.lend.ILendResultService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SwitchEnum;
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
public class XykdLendResultServiceImpl implements ILendResultService {

    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Autowired
    private LendFeignClient lendFeignClient;
    @Resource
    private ILendQueryService lendQueryService;
    @Autowired
    private XykdNotifyService notifyService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private LendFieldHandleServiceImpl lendFieldHandleService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.XYKD_ROUTENAME;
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

        notify(lendOrder);

    }

    /**
     * 放款成功回调
     *
     * @param lendOrder
     */
    private void notify(LendOrder lendOrder) {
        if (LendOrderStatusEnum.CREATED.name().equals(lendOrder.getLoanStatus()) ||
                LendOrderStatusEnum.PROCESSING.name().equals(lendOrder.getLoanStatus())) {
            return;
        }
        LendQueryReq lendQueryReq = new LendQueryReq();
        lendQueryReq.setUid(lendOrder.getUid());
        lendQueryReq.setOrderNo(lendOrder.getOrderNo());
        OrdersInfo ordersInfo = lendQueryService.lendQuery(lendQueryReq);
        // 是否amc放款
        String whetherAmc = Optional.ofNullable(ordersInfo).map(OrdersInfo::getWhetherAmc).orElse("");
        // 订单实际年化费率
        BigDecimal annualFeeRate = Optional.ofNullable(ordersInfo).map(OrdersInfo::getAnnualFeeRate)
                .map(rate -> rate.divide(new BigDecimal(100), 4, RoundingMode.HALF_UP))
                .orElse(null);
        LendFieldHandleVo lendFieldHandleVo = new LendFieldHandleVo();
        lendFieldHandleVo.setLoanStatus(lendOrder.getLoanStatus());
        XykdLendResultNotify lendResultNotify = XykdLendResultNotify.builder()
                .xyUserId(lendOrder.getCuid())
                .loanOrderId(lendOrder.getSerial())
                .orderNo(lendOrder.getSerial())
                .loanAmount(lendOrder.getAmount().intValue())
                .loanSuccessTime(Objects.nonNull(lendOrder.getLentTime()) ? (int) (lendOrder.getLentTime().getTime() / 1000) : null)
                .yearRate(annualFeeRate)
                .status(lendFieldHandleService.lendStatusConvert(lendFieldHandleVo))
                .msg(lendOrder.getMessage())
                .build();

        String channel = lendOrder.getChannel();
        // 是否为AMC订单
        boolean isAmcOrder = Objects.equals(whetherAmc, Indicator.Y.name());
        // 是否使用固定利率
        boolean useFixedRate = configsUtil.getChannelCoreSwitch(channel, SwitchEnum.CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE);
        if (isAmcOrder) {
            // AMC订单
            lendResultNotify.setLoanFundMode(LoanFundMode.AMC.name());
        }
        // AMC订单且AMC使用固定利率
        if (isAmcOrder && useFixedRate) {
            lendResultNotify.setYearRate(new BigDecimal("0.2399"));
        }

        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        notifyService.notify(channel, channelConfig.getChannelBaseConfig().getEgressAlias(), "lendResultNotify",
                channelConfig.getLendConfig().getLendResultNotify(), channelConfig.getChannelBaseConfig().getAppId(),
                lendResultNotify);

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
        notify(lendOrder);
    }

}
