package cn.caijiajia.channelcore.difference.defaults.bizflow.process.lend.submit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RejectReasonEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcoreapi.domain.lend.LendCheckResultBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendCheckService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.sunline.common.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;


/**
 * @author wuxiaoxing
 * @date 2022/10/31 17:18
 */
@Slf4j
@Component("lendSubmitCheckProcess001")
public class LendSubmitCheckProcess001 extends BaseChannelProcess {

    @Resource
    private IUserService userService;

    @Resource
    private ILendBasicService lendBasicService;

    @Resource
    private LoanDelegator loanDelegator;

    @Autowired
    private RiskAccountService riskAccountService;

    @Autowired
    private ConfigsUtil configsUtil;

    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;

    @Autowired
    private LendCheckService lendCheckService;

    @Autowired
    private ChannelConfigService channelConfigService;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        String channel = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CHANNEL.getCode());
        LendSubmitRequest request = bizContext.getLendSubmitRequest();
        UserInfo userInfo = userService.queryByCuidAndChannel(request.getUserId(), channel);
        if (userInfo == null) {
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode(),
                    ChannelBusinessErrorEnum.USER_NOT_EXIST.getMsg());
        }
        processContext.addFact(BizFact.UID.getCode(), userInfo.getUid());
        processContext.getRequestParam().setUserInfo(userInfo);
        List<LendOrder> orders = lendBasicService.queryLendingOrdersByUid(userInfo.getUid());
        do {
            if (CollectionUtils.isEmpty(orders)) continue;
            ///// 重复的订单
            for (LendOrder lendOrder : orders) {
                if (lendOrder.getSerial()
                        .equals(request.getThirdOrderNo())
                        && lendOrder.getChannel().equals(channel)) {
                    //判断重新路由
                    if(BooleanUtils.isTrue(configsUtil.judgeAgainRoute(lendOrder.getExtInfo(), channel))){
                        log.info("此订单失败,可重新路由. serial:{} channel:{}", request.getThirdOrderNo(), channel);
                        continue;
                    }

                    ////提交失败的订单可重复提交
                    if (LendOrderStatusEnum.SUBMIT_FAIL.name().equals(lendOrder.getLoanStatus())) {
                        log.info("此订单提交失败,可重新提交. serial:{} channel:{}", request.getThirdOrderNo(), channel);
                        continue;
                    }

                    log.info("重复的借款请求 serial:{} , channel:{} ", request.getThirdOrderNo(), channel);
                    throw new ServiceException(ChannelBusinessErrorEnum.REPEAT_ORDER.getCode(),
                            ChannelBusinessErrorEnum.REPEAT_ORDER.getMsg());
                }
                if (lendOrder.getLoanStatus().equals(LendOrderStatusEnum.PROCESSING.name()) || lendOrder.getLoanStatus().equals(LendOrderStatusEnum.CREATED.name())) {
                    log.info("有借款处理中的订单  uid:{} ", lendOrder.getUid());
                    throw new ServiceException(ChannelBusinessErrorEnum.REPEAT_SUBMIT_ERROR.getCode(),
                            ChannelBusinessErrorEnum.REPEAT_SUBMIT_ERROR.getMsg());
                }
            }
        } while (false);

        // 判断是否有管制码
        List<RiskAccountBlockCodeBO> blockCodeBOList = riskAccountService.queryRiskAccountBlockCodeList(userInfo.getUid());
        if (!CollectionUtils.isEmpty(blockCodeBOList)) {
            log.info("用户被管制  uid:{} ", userInfo.getUid());
            throw new ServiceException(String.valueOf(RejectReasonEnum.BLOCKED.getCode()),
                    RejectReasonEnum.BLOCKED.getDescribe());
        }
        //查询该用户是否存在未还清订单
        StageOrdersResp stageOrderInfoResp = loanDelegator.getOrdersInfo(userInfo.getUid(), null, null, false);
        if (stageOrderInfoResp != null && !CollectionUtils.isEmpty(stageOrderInfoResp.getOrdersInfoList())) {
            stageOrderInfoResp.getOrdersInfoList().sort((o1, o2) -> o1.getCreatedAt().before(o2.getCreatedAt()) ? -1 : 1);
            for (OrdersInfo orderInfoResp : stageOrderInfoResp.getOrdersInfoList()) {
                String status = orderInfoResp.getLendStatus();
                if (status.equalsIgnoreCase(StageOrderStatus.EXCEED.name())) {
                    log.info("有逾期的订单  uid:{} ", userInfo.getUid());
                    throw new ServiceException(ChannelBusinessErrorEnum.EXCEED_EXIST.getCode(),
                            ChannelBusinessErrorEnum.EXCEED_EXIST.getMsg());
                }
            }
        }

        // 获取权益token和权益code
        if (Indicator.isTrue(request.getChooseEquityLend())) {
            LendTrailLog lendTrailLog = null;
            if (StringUtils.isNotBlank(request.getLendToken())){
                lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogBySerialAndChannelLatest(request.getLendToken(), channel);
            } else {
                lendTrailLog = lendTrailLogWrapMapper.getEquityLendTrailLogByCuidAndChannelLatest(request.getUserId(), channel);
            }
            if (lendTrailLog ==  null || StringUtils.isBlank(lendTrailLog.getProductCode()) || StringUtils.isBlank(lendTrailLog.getEquityToken())) {
                throw new ServiceException(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode(),
                        "权益方案不存在，请重新试算");
            }
            bizContext.setProductCode(lendTrailLog.getProductCode());
            bizContext.setEquityToken(lendTrailLog.getEquityToken());
            bizContext.setEquityCode(lendTrailLog.getEquityCode());
            bizContext.setLendToken(request.getLendToken());

        }

        // 借款模式判断
        final LendCheckResultBO lendCheckResultBO = lendCheckService.checkLendMode(channel, userInfo.getUid(), request.getStage(),
                channelConfigService.getLendConfig(channel), Indicator.isTrue(request.getChooseEquityLend()));
        if (!lendCheckResultBO.isPass()) {
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode(), lendCheckResultBO.getMsg());
        }
        processContext.getFacts().put(BizFact.PROCESS_HANDLE_SOURCE.getCode(),"BIZFLOW");
        return createSuccessProcessResult();
    }



    @Override
    public String getName() {
        return "借款校验";
    }
}
