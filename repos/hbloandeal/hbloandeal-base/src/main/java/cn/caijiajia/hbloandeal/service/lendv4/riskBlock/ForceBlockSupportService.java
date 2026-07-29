package cn.caijiajia.hbloandeal.service.lendv4.riskBlock;

import cn.caijiajia.hbloandeal.bo.RiskForceBlockAlertV2Info;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.common.AlertInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.lend.LoanAccountFunctionService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.resp.LendMatchV2Resp;
import cn.caijiajia.loanproduct.common.Resp.OrderInfoResp;
import cn.caijiajia.loanproduct.common.Resp.StageOrderInfoResp;
import cn.caijiajia.loanproduct.common.constant.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.service.lendv3.common.LendV3Constants.*;

/**
 * 借款4.0 强制阻断支持类
 *
 * @author: gyk
 **/
@Slf4j
@Service
public class ForceBlockSupportService {

    @Autowired
    private Configs configs;

    @Autowired
    private LoanAccountFunctionService loanAccountFunctionService;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private TnqBillClientV2 tnqBillClientV2;

    /**
     * 处理无阻断码
     *
     * @return TryLendV2Resp 借款第一步返回
     */
    public TryLendV2Resp defaultNoCode() {
        Map<String, String> defaultBlockedConfig = configs.getDefaultBlockedMessage();
        AlertInfo alertInfo = AlertInfo.builder()
                .message(defaultBlockedConfig.get(BLOCK_MESSAGE))
                .title(defaultBlockedConfig.get(BLOCK_TITLE))
                .trackName(TRACK_NAME_BLOCK).build();
        return TryLendV2Resp.builder()
                .nextStep(TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP)
                .alertInfo(alertInfo).build();
    }

    /**
     * 查询订单状态
     *
     * @param uid            用户id
     * @param blockAlertInfo 对客配置
     * @return String 订单状态
     */
    public String queryOrderStatusKey(String uid, Map<String, RiskForceBlockAlertV2Info> blockAlertInfo) {
        if (switchConfigService.timeBetterSwitch(SwitchConfigService.TB_TL_GET_STAGE_ORDERS)) {
            return queryOrderStatusNew(uid, blockAlertInfo);
        } else {
            return queryOrderStatusOld(uid, blockAlertInfo);
        }
    }

    /**
     * 获取用户订单状态 新 调用loancore
     *
     * @param uid            用户uid
     * @param blockAlertInfo 拦截弹窗信息
     * @return 订单状态
     */
    public String queryOrderStatusNew(String uid, Map<String, RiskForceBlockAlertV2Info> blockAlertInfo) {
        String orderStatusKey = RISK_BLOCK_DEFAULT;
        try {
            // 根据uid获取用户订单信息
            TNQBillReqFeign req = new TNQBillReqFeign();
            req.setUid(uid);
            req.setBusinessTypes(Lists.newArrayList(cn.caijiajia.loanutil.enums.BusinessTypeEnum.BALANCE_TRANSFER.toString(), cn.caijiajia.loanutil.enums.BusinessTypeEnum.CASH.toString(), cn.caijiajia.loanutil.enums.BusinessTypeEnum.CREDIT_TRANSACTION.toString(), BusinessTypeEnum.HB_IMPREST.toString()));
            req.setRange("L");
            req.setStatuses(Arrays.asList(LoanStatus.N.name(),LoanStatus.O.name(),LoanStatus.T.name()));
            TnqBillRespFeignV2 tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(req);
            if (Objects.isNull(tnqBillRespFeignV2) || CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList())) {
                return orderStatusKey;
            }
            List<String> status = tnqBillRespFeignV2.getLoanList().stream().map(LoanInfoNewItemFeignV2::getLendStatus).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(status)) {
                return orderStatusKey;
            }
            // 判断逾期
            if (status.contains(StageOrderStatus.EXCEED.toString()) && blockAlertInfo.containsKey(RISK_BLOCK_EXCEED)) {
                return RISK_BLOCK_EXCEED;
                // 判断在贷
            } else if (status.contains(StageOrderStatus.LENDING.toString()) && blockAlertInfo.containsKey(RISK_BLOCK_LENDING)) {
                return RISK_BLOCK_LENDING;
            }
            return orderStatusKey;
        } catch (Exception e) {
            log.warn("获取用户订单状态异常", e);
        }
        return orderStatusKey;
    }

    /**
     * 获取用户订单状态 旧 调用防腐层
     *
     * @param uid            用户uid
     * @param blockAlertInfo 拦截弹窗信息
     * @return 订单状态
     */
    private String queryOrderStatusOld(String uid, Map<String, RiskForceBlockAlertV2Info> blockAlertInfo) {
        Map<String, Object> orders = loanAccountFunctionService.getOrders(uid, null, null, RISK_BLOCK_FALSE);
        StageOrderInfoResp orderList = JSON.parseObject(JSON.toJSONString(orders), StageOrderInfoResp.class);
        List<String> status = Lists.newArrayList();
        for (OrderInfoResp stageOrder : orderList.getOrderInfoList()) {
            status.add(stageOrder.getLendStatus());
        }
        if (status.contains(StageOrderStatus.EXCEED.toString()) && blockAlertInfo.containsKey(RISK_BLOCK_EXCEED)) {
            return RISK_BLOCK_EXCEED;
        } else if (status.contains(StageOrderStatus.LENDING.toString()) && blockAlertInfo.containsKey(RISK_BLOCK_LENDING)) {
            return RISK_BLOCK_LENDING;
        } else {
            return RISK_BLOCK_DEFAULT;
        }
    }

    /**
     * 处理有禁申期的
     *
     * @param message           配置里的对客话术
     * @param lendRiskBlockResp 风险返回的贷中补件信息
     * @return TryLendV2Resp 借款第一步返回
     */
    public TryLendV2Resp haveNotApply(RiskForceBlockAlertV2Info message, LendMatchV2Resp.LendRiskBlockRespForLendMatch lendRiskBlockResp) {
        if (message.getBlockMessage().contains(RISK_BLOCK_SYMBOL)) {
            Integer rbDays = lendRiskBlockResp.getRbDays();
            Integer rbEdDays = lendRiskBlockResp.getRbEdDays();
            //由于策略问题，风险有可能不返回RBDays/RBendDays，此时默认禁申期30天
            Integer prohibitDay = 0;
            if (ObjectUtils.isEmpty(rbDays) || ObjectUtils.isEmpty(rbEdDays)) {
                prohibitDay = 30;
            } else {
                prohibitDay = rbDays - rbEdDays;
            }
            ConfirmInfo confirmInfo = ConfirmInfo.builder().message(String.format(message.getBlockMessage(), prohibitDay))
                    .title(message.getBlockTitle())
                    .positiveInfo(ConfirmInfo.PositiveInfo.builder().text(message.getBlockButton()).url(message.getButtonRedirect()).build())
                    .negativeInfo(ConfirmInfo.NegativeInfo.builder().text(NEGATIVE_TEXT).url("").build())
                    .trackName(TRACK_NAME_BLOCK)
                    .build();
            return TryLendV2Resp.builder()
                    .nextStep(TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                    .confirmInfo(confirmInfo).build();
        }
        return null;
    }

    /**
     * 处理确认框
     *
     * @param message 配置里的对客话术
     * @return TryLendV2Resp 借款第一步返回
     */
    public TryLendV2Resp confirmTip(RiskForceBlockAlertV2Info message) {
        if (StringUtil.isNotEmpty(message.getButtonRedirect()) && StringUtil.isNotEmpty(message.getBlockButton())) {
            ConfirmInfo confirmInfo = ConfirmInfo.builder().message(message.getBlockMessage())
                    .title(message.getBlockTitle())
                    .positiveInfo(ConfirmInfo.PositiveInfo.builder().text(message.getBlockButton()).url(message.getButtonRedirect()).build())
                    .negativeInfo(ConfirmInfo.NegativeInfo.builder().text(NEGATIVE_TEXT).url("").build())
                    .trackName(TRACK_NAME_BLOCK)
                    .build();
            return TryLendV2Resp.builder()
                    .nextStep(TryLendV2NextStep.NEXT_STEP_CONFIRM_TOOLTIP)
                    .confirmInfo(confirmInfo)
                    .build();
        }
        return null;
    }

    /**
     * 处理提示框
     *
     * @param message 配置里的对客话术
     * @return TryLendV2Resp 借款第一步返回
     */
    public TryLendV2Resp alertTip(RiskForceBlockAlertV2Info message) {
        AlertInfo alertInfo = AlertInfo.builder().message(message.getBlockMessage())
                .title(message.getBlockTitle())
                .trackName(TRACK_NAME_BLOCK).build();
        return TryLendV2Resp.builder()
                .nextStep(TryLendV2NextStep.NEXT_STEP_ALERT_TOOLTIP)
                .alertInfo(alertInfo).build();
    }
}
