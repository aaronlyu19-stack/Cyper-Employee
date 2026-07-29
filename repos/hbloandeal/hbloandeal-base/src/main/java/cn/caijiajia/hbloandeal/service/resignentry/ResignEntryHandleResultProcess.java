package cn.caijiajia.hbloandeal.service.resignentry;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.bo.ResignButtonInfo;
import cn.caijiajia.hbloandeal.common.constant.ReSignChannelEnums;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.common.enums.ResignSceneEnums;
import cn.caijiajia.hbloandeal.common.req.ResignEntryHandleReq;
import cn.caijiajia.hbloandeal.common.resp.ResignEntryHandleResp;
import cn.caijiajia.hbloandeal.common.resp.ResignHandleContext;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.LogMonitorService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;


/**
 * 重签约结果处理process
 *
 * @author hh～～
 * @date 2022/6/30 3:32 PM
 */
@Slf4j
@Service
public class ResignEntryHandleResultProcess extends BaseBizFlowProcess<ResignHandleContext> {

    @Autowired
    private Configs configs;

    @Autowired
    private LogMonitorService logMonitorService;

    @Override
    protected ProcessResult doProcess(ProcessContext<ResignHandleContext> processContext, ResignHandleContext resignHandleContext) {

        // 当前一次执行所走的渠道 & 当前走过产品策略的次数
        String currentChannelStr = (String) processContext.getFacts().get(HbLoandealConstants.RESIGN_CHANNEL);
        Integer strategyExecuteTimes = Objects.isNull(processContext.getFacts().get(HbLoandealConstants.STRATEGY_EXECUTE_TIMES)) ? 1 : (Integer) processContext.getFacts().get(HbLoandealConstants.STRATEGY_EXECUTE_TIMES) + 1;
        processContext.getFacts().put(HbLoandealConstants.STRATEGY_EXECUTE_TIMES, strategyExecuteTimes);

        // 打印重签约结果
        logMonitorService.parseResignResult(resignHandleContext, currentChannelStr, strategyExecuteTimes);

        ReSignChannelEnums currentChannel = StringUtils.isBlank(currentChannelStr)
                ? ReSignChannelEnums.NULL : ReSignChannelEnums.valueOf(currentChannelStr);
        processContext.getFacts().put(HbLoandealConstants.STRATEGY_EXECUTE_TIMES, strategyExecuteTimes);
        // 策略执行超过配置次数强制结束（因为只可能有四种结果）
        ResignEntryHandleResp resignEntryHandleResp = new ResignEntryHandleResp();
        if (configs.getResignFlowExecuteParamBo().getExecuteTimes() <= strategyExecuteTimes) {
            // 执行此处超限，按照逻辑应该能走到这里，log一下，避免后续查询问题无信息
            log.info("重签约策略执行次数超限:{},times:{}", JSON.toJSONString(processContext), strategyExecuteTimes);
            processContext.getFacts().put(HbLoandealConstants.RESIGN_FLOW_END_TAG, true);
            return createSuccessProcessResult();
        }

        // 根据输出的签约渠道组装签约信息
        if (Objects.nonNull(processContext.getFacts().get(HbLoandealConstants.RESIGN_CHANNEL))) {
            buildResignInfoByChannel(processContext, currentChannel, resignEntryHandleResp);
            return createSuccessProcessResult();
        } else {
            // bf流程输出签约渠道为空，如果次数没超限，继续循环调用产品策略
            processContext.getFacts().put(HbLoandealConstants.RESIGN_FLOW_END_TAG, false);
        }
        return createSuccessProcessResult();
    }

    /**
     * 组装签约信息
     *
     * @param processContext
     * @param currentChannel
     * @param resignEntryHandleResp
     */
    private void buildResignInfoByChannel(ProcessContext<ResignHandleContext> processContext, ReSignChannelEnums currentChannel, ResignEntryHandleResp resignEntryHandleResp) {
        ResignEntryHandleReq req = JSON.parseObject(JSON.toJSONString(processContext.getRequestParam().getResignEntryHandleReq()), ResignEntryHandleReq.class);

        // 获取配置相关数据
        ResignButtonInfo resignButtonInfo = buildResignButtonInfo(processContext);

        switch (currentChannel) {
            case ASSET_SIGN:
                // 资方签约信息组装
                handleAssetSign(processContext, resignEntryHandleResp, resignButtonInfo, req);
                break;
            case ALI_PAY_SIGN:
                // 支付宝签约处理
                handleAliPaySign(processContext, resignEntryHandleResp, resignButtonInfo, req);
                break;
            case HB_SIGN:
                // 还呗签约处理
                handleHbSign(processContext, resignEntryHandleResp, resignButtonInfo, req);
                break;
            case NONE:
                // 不需要露出签约入口
                handleNone(processContext, resignEntryHandleResp);
                break;
            default:
                // 非以上四种渠道，重新跑策略
                handleUnknown(processContext, resignEntryHandleResp);
                break;
        }
    }

    /**
     * 非以上四种渠道，重新跑策略
     *
     * @param processContext
     * @param resignEntryHandleResp
     */
    private void handleUnknown(ProcessContext<ResignHandleContext> processContext, ResignEntryHandleResp resignEntryHandleResp) {
        processContext.getFacts().put(HbLoandealConstants.RESIGN_FLOW_END_TAG, true);
    }


    /**
     * 构建页面配置信息
     *
     * @param processContext
     * @return
     */
    private ResignButtonInfo buildResignButtonInfo(ProcessContext<ResignHandleContext> processContext) {
        ResignButtonInfo resignButtonInfo = null;
        try {
            resignButtonInfo = Objects.nonNull(processContext.getFacts().get(HbLoandealConstants.RESIGN_BUTTON_INFO)) ? JSON.parseObject(JSON.toJSONString(processContext.getFacts().get(HbLoandealConstants.RESIGN_BUTTON_INFO)), ResignButtonInfo.class) : null;
        } catch (Exception e) {
            log.info("产品策略输出配置信息异常:{}", ParameterThreadLocal.getUid(), e);
        }
        if (Objects.isNull(resignButtonInfo)) {
            resignButtonInfo = configs.getResignPaymentText();
        }
        return resignButtonInfo;
    }

    /**
     * 还呗签约
     *
     * @param processContext
     * @param resignEntryHandleResp
     * @param resignButtonInfo
     */
    private void handleHbSign(ProcessContext<ResignHandleContext> processContext, ResignEntryHandleResp resignEntryHandleResp, ResignButtonInfo resignButtonInfo, ResignEntryHandleReq req) {
        resignEntryHandleResp.setShowEntry(true);
        processContext.getFacts().put(HbLoandealConstants.RESIGN_FLOW_END_TAG, true);
        if (ResignSceneEnums.REPAY_PAGE.name().equals(req.getScene())) {
            String resignUrl = resignButtonInfo.getReSignButtonBo().getUrl()
                    + "&reSignType=" + ReSignChannelEnums.HB_SIGN.name()
                    + "&reSignScene=" + req.getScene();

            if (StringUtils.isNotBlank(req.getCardId())) {
                resignUrl += "&cardId=" + req.getCardId();
            }
            if (StringUtils.isNotBlank(req.getAccountType())) {
                resignUrl += "&accountType=" + req.getAccountType();
            }
            resignButtonInfo.getReSignButtonBo().setUrl(resignUrl);
            resignButtonInfo.setResignSubmitTopText(null);
            resignButtonInfo.setButtonInfo(null);
        } else {
            String resignUrl = resignButtonInfo.getButtonInfo().getPositiveInfo().getUrl()
                    + "&reSignType=" + ReSignChannelEnums.HB_SIGN.name()
                    + "&reSignScene=" + req.getScene();
            if (StringUtils.isNotBlank(req.getCardId())) {
                resignUrl += "&cardId=" + req.getCardId();
            }
            if (StringUtils.isNotBlank(req.getAccountType())) {
                resignUrl += "&accountType=" + req.getAccountType();
            }
            resignButtonInfo.getButtonInfo().getPositiveInfo().setUrl(resignUrl);
        }
        resignEntryHandleResp.setResignButtonInfo(resignButtonInfo);
        processContext.getRequestParam().setResignEntryHandleResp(resignEntryHandleResp);
    }


    /**
     * 还呗签约处理
     *
     * @param processContext
     * @param resignEntryHandleResp
     */
    private void handleAliPaySign(ProcessContext<ResignHandleContext> processContext, ResignEntryHandleResp resignEntryHandleResp, ResignButtonInfo resignButtonInfo, ResignEntryHandleReq req) {

        Boolean supportSignAliPay = Objects.nonNull(processContext.getFacts().get(HbLoandealConstants.SUPPORT_SIGN_ALI_PAY)) ? (Boolean) processContext.getFacts().get(HbLoandealConstants.SUPPORT_SIGN_ALI_PAY) : false;

        if (supportSignAliPay) {
            // 注意这里对于待还页和其他页面处理不同，历史遗留
            if (ResignSceneEnums.REPAY_PAGE.name().equals(req.getScene())) {
                resignButtonInfo.setReSignText(resignButtonInfo.getAlipySignBillText());
                resignButtonInfo.getReSignButtonBo().setText(resignButtonInfo.getAlipySignButtonText());
                resignButtonInfo.getReSignButtonBo().setUrl(resignButtonInfo.getAlipaySignButtonUrl() + "&type=alipay" + "&reSignScene=" + req.getScene() + "&reSignType=" + ReSignChannelEnums.ALI_PAY_SIGN.name());
                resignButtonInfo.setResignSubmitTopText(null);
                resignButtonInfo.setButtonInfo(null);
            } else {
                resignButtonInfo.setResignSubmitTopText(resignButtonInfo.getAlipySignText());
                resignButtonInfo.getButtonInfo().getPositiveInfo().setText(resignButtonInfo.getAlipySignButtonText());
                resignButtonInfo.getButtonInfo().getPositiveInfo().setUrl(resignButtonInfo.getAlipaySignButtonUrl()
                        + "&type=alipay"
                        + "&reSignScene=" + req.getScene()
                        + "&reSignType=" + ReSignChannelEnums.ALI_PAY_SIGN.name());
            }
            resignEntryHandleResp.setShowEntry(true);
            resignEntryHandleResp.setResignButtonInfo(resignButtonInfo);
            processContext.getFacts().put(HbLoandealConstants.RESIGN_FLOW_END_TAG, true);
            processContext.getRequestParam().setResignEntryHandleResp(resignEntryHandleResp);
        } else {
            resignEntryHandleResp.setShowEntry(false);
            processContext.getFacts().put(HbLoandealConstants.RESIGN_FLOW_END_TAG, false);
        }
    }

    /**
     * 资方签约处理
     *
     * @param processContext
     * @param resignEntryHandleResp
     */
    private void handleAssetSign(ProcessContext<ResignHandleContext> processContext, ResignEntryHandleResp resignEntryHandleResp, ResignButtonInfo resignButtonInfo, ResignEntryHandleReq req) {
        processContext.getFacts().put(HbLoandealConstants.HAD_ASSET_SIGN_JUDGE, true);
        Boolean assetSign = Objects.nonNull(processContext.getFacts().get(HbLoandealConstants.IS_REQ_SIGN)) ? (Boolean) processContext.getFacts().get(HbLoandealConstants.IS_REQ_SIGN) : false;
        String assetBank = (String) processContext.getFacts().get(HbLoandealConstants.PAYMENT_SIGN_BANK);
        String assetId = (String) processContext.getFacts().get(HbLoandealConstants.PAYMENT_SIGN_ASSET_ID);
        if (StringUtils.isNotBlank(assetBank) && StringUtils.isNotBlank(assetId) && assetSign) {
            String resignUrl = resignButtonInfo.getButtonInfo().getPositiveInfo().getUrl()
                    + "&assetBank=" + assetBank
                    + "&assetProductId=" + assetId
                    + "&reSignType=" + ReSignChannelEnums.ASSET_SIGN.name()
                    + "&reSignScene=" + req.getScene();
            if (StringUtils.isNotBlank(req.getCardId())) {
                resignUrl += "&cardId=" + req.getCardId();
            }
            if (StringUtils.isNotBlank(req.getAccountType())) {
                resignUrl += "&accountType=" + req.getAccountType();
            }
            resignButtonInfo.getButtonInfo().getPositiveInfo().setUrl(resignUrl);
            resignEntryHandleResp.setShowEntry(true);
            resignEntryHandleResp.setResignButtonInfo(resignButtonInfo);
            processContext.getFacts().put(HbLoandealConstants.RESIGN_FLOW_END_TAG, true);
            processContext.getRequestParam().setResignEntryHandleResp(resignEntryHandleResp);
        } else {
            processContext.getFacts().put(HbLoandealConstants.RESIGN_FLOW_END_TAG, false);
            processContext.getRequestParam().setResignEntryHandleResp(resignEntryHandleResp);
        }
    }

    /**
     * 处理不需要露出签约入口
     *
     * @param processContext
     * @param resignEntryHandleResp
     */
    private void handleNone(ProcessContext<ResignHandleContext> processContext, ResignEntryHandleResp resignEntryHandleResp) {
        resignEntryHandleResp.setShowEntry(false);
        processContext.getFacts().put(HbLoandealConstants.RESIGN_FLOW_END_TAG, true);
        processContext.getRequestParam().setResignEntryHandleResp(resignEntryHandleResp);
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
