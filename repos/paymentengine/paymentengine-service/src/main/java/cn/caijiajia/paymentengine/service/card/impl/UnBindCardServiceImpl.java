package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransStatus;
import cn.caijiajia.paymentengine.common.request.UnBindCardCheckReq;
import cn.caijiajia.paymentengine.common.request.UnBindCardReq;
import cn.caijiajia.paymentengine.common.response.TryBindCardResp;
import cn.caijiajia.paymentengine.common.response.UnBindCardCheckResp;
import cn.caijiajia.paymentengine.common.response.UnBindCardResp;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.context.UnBindCardContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.card.IUnBindCardService;
import cn.caijiajia.paymentengine.util.RespUtil;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 解绑卡服务
 *
 * @author: wuqingwu
 * @create: 2024/12/12 15:03
 */
@Service
@Slf4j
public class UnBindCardServiceImpl implements IUnBindCardService {



    @Autowired
    private PaymentEngineConfigFunctions configFunctions;
    @Autowired
    private ICardTransService cardTransService;
    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;

    /**
     * 解绑卡流程
     * @param unBindCardReq 解绑卡请求对象
     * @return 解绑卡结果
     */
    @Override
    public UnBindCardResp unBindCard(UnBindCardReq unBindCardReq) {
        CardTrans cardTrans = cardTransService.getByBizSerial(unBindCardReq.getBizSerial());
        if(cardTrans != null){
            return RespUtil.createResp(HBCode.CARD_APPLY_REDUNDANCY.getCode()
                    ,HBCode.CARD_APPLY_REDUNDANCY.getMsg(),UnBindCardResp.builder().build());
        }
        UnBindCardContext unBindCardContext = UnBindCardContext.builder()
                                                .bizSerial(unBindCardReq.getBizSerial())
                                                .uid(unBindCardReq.getUid())
                                                .unBindCardReq(unBindCardReq)
                                                .build();

        try {
            SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                    .bizKey(BizFlowConstants.UN_BIND_CARD_FLOW)
                    .bizSerial(unBindCardContext.getBizSerial())
                    .facts(Maps.newHashMap())
                    .build();
            BizflowResp bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
                return unBindCardContext;
            }).getBizflowResp();
            int hbCode = unBindCardContext.getHbCode() != null ? unBindCardContext.getHbCode().getCode() : HBCode.BIZ_FLOW_EXECUTE_ERROR.getCode();
            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                log.warn("银行卡解绑申请流程异常:{}",bizflowResp.getMessage());
                String resultDesc = bizflowResp.getMessage();
                cardTransService.initAbortByBizSerial(unBindCardReq.getBizSerial(), hbCode, resultDesc);
                return RespUtil.createResp(hbCode,StringUtils.isBlank(resultDesc) ? HBCode.BIZ_FLOW_EXECUTE_ERROR.getMsg() : resultDesc,UnBindCardResp.builder().build());
            }
            return RespUtil.createResp(hbCode,
                    StringUtils.isNotBlank(unBindCardContext.getDesc()) ? unBindCardContext.getDesc() : unBindCardContext.getHbCode().getMsg(),
                    UnBindCardResp.builder().build());
        } catch (Exception e){
            log.warn("银行卡解绑申请业务异常:{}",e.getMessage());
            return RespUtil.createDefalutErrorResp(e.getMessage(), UnBindCardResp.builder().build());
        }
    }

    /**
     * 解绑卡校验流程（不进行数据库操作）
     * 与 unBindCard 方法相比，此方法仅进行业务规则校验，不执行以下操作：
     * 1. 不检查数据库中是否存在重复申请
     * 2. 不记录失败信息到数据库
     *
     * @param unBindCardCheckReq 解绑卡校验请求对象
     * @return 解绑卡校验结果
     */
    @Override
    public UnBindCardCheckResp unBindCardCheck(UnBindCardCheckReq unBindCardCheckReq) {
        // 构建上下文对象，用于业务流程校验
        UnBindCardContext unBindCardContext = UnBindCardContext.builder()
                .bizSerial(unBindCardCheckReq.getBizSerial())
                .uid(unBindCardCheckReq.getUid())
                .unBindCardReq(convertToUnBindCardReq(unBindCardCheckReq))
                .build();

        try {
            // 构建系统计划执行对象
            // 注意：此处使用 UN_BIND_CARD_CHECK_FLOW 而非 UN_BIND_CARD_FLOW
            // 原因：校验流程与申请流程使用不同的业务规则配置，校验流程仅执行业务规则验证，不涉及数据持久化操作
            SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                    .bizKey(BizFlowConstants.UN_BIND_CARD_CHECK_FLOW)  // 使用解绑卡校验流程，区别于解绑卡申请流程
                    .bizSerial(IDUtils.genUUID())
                    .facts(Maps.newHashMap())
                    .build();

            // 执行业务流程校验（不涉及数据库操作）
            BizflowResp bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
                return unBindCardContext;
            }).getBizflowResp();

            // 获取业务错误码，用于返回结果
            int hbCode = unBindCardContext.getHbCode() != null ?
                    unBindCardContext.getHbCode().getCode() :
                    HBCode.BIZ_FLOW_EXECUTE_ERROR.getCode();

            // 处理业务流程校验失败的情况（不记录数据库）
            if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
                log.warn("银行卡解绑校验流程异常:{}",bizflowResp.getMessage());
                String resultDesc = bizflowResp.getMessage();
                // 注意：此处不调用 cardTransService.initAbortByBizSerial() 记录数据库
                return RespUtil.createResp(hbCode,
                        StringUtils.isBlank(resultDesc) ? HBCode.BIZ_FLOW_EXECUTE_ERROR.getMsg() : resultDesc,
                        UnBindCardCheckResp.builder().build());
            }

            // 返回校验成功结果
            return RespUtil.createResp(hbCode,
                    StringUtils.isNotBlank(unBindCardContext.getDesc()) ?
                            unBindCardContext.getDesc() :
                            unBindCardContext.getHbCode().getMsg(),
                    UnBindCardCheckResp.builder().build());
        } catch (Exception e){
            log.warn("银行卡解绑校验业务异常:{}",e.getMessage());
            return RespUtil.createDefalutErrorResp(e.getMessage(), UnBindCardCheckResp.builder().build());
        }
    }

    /**
     * 将 UnBindCardCheckReq 转换为 UnBindCardReq
     * 用于复用现有的业务流程校验逻辑
     *
     * @param checkReq 解绑卡校验请求对象
     * @return 解绑卡请求对象
     */
    private UnBindCardReq convertToUnBindCardReq(UnBindCardCheckReq checkReq) {
        return UnBindCardReq.builder()
                .bizSerial(checkReq.getBizSerial())
                .uid(checkReq.getUid())
                .cardId(checkReq.getCardId())
                .transType(checkReq.getTransType())
                .cardChannel(checkReq.getCardChannel())
                .requestSource(checkReq.getRequestSource())
                .checkDefaultCard(checkReq.getCheckDefaultCard())
                .reqExtInfo(checkReq.getReqExtInfo())
                .build();
    }


}
