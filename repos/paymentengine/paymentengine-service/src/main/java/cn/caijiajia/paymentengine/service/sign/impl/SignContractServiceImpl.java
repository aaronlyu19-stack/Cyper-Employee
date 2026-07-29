package cn.caijiajia.paymentengine.service.sign.impl;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.*;
import cn.caijiajia.paymentengine.common.request.ComfirmSignContractReq;
import cn.caijiajia.paymentengine.common.request.RefreshSignCardReq;
import cn.caijiajia.paymentengine.common.request.TrySignContractReq;
import cn.caijiajia.paymentengine.common.response.ComfirmSignContractResp;
import cn.caijiajia.paymentengine.common.response.RefreshSignCardResp;
import cn.caijiajia.paymentengine.common.response.TrySignContractResp;
import cn.caijiajia.paymentengine.common.vo.SignCardVo;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardResult;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.TryBindCardParams;
import cn.caijiajia.paymentengine.domain.context.RefreshSignCardContext;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.performer.impl.PaymentBindCardPerformerImpl;
import cn.caijiajia.paymentengine.service.sign.ISignContractService;
import cn.caijiajia.paymentengine.util.DateUtil;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import cn.caijiajia.paymentengine.util.RespUtil;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 协议签约实现
 *
 * @author: wuqingwu
 * @create: 2025/04/10 15:23
 */
@Service
@Slf4j
public class SignContractServiceImpl implements ISignContractService {

    @Autowired
    private ICardTransService cardTransService;
    @Autowired
    private PaymentEngineConfigFunctions configFunctions;
    @Autowired
    private PaymentBindCardPerformerImpl paymentBindCardPerformer;
    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;
    /**
     * 发起协议签约
     * 1、保存数据库
     * 2、调用渠道发码
     * 3、响应处理，更新数据库
     * 4、返回对象
     * @param trySignContractReq 发起协议签约请求对象
     * @return 发起协议签约结果
     */
    @Override
    public TrySignContractResp trySignContract(TrySignContractReq trySignContractReq) {
        //幂等校验
        CardTrans byBizSerial = cardTransService.getByBizSerial(trySignContractReq.getBizSerial());
        if(byBizSerial != null){
            return RespUtil.createResp(HBCode.CARD_APPLY_REDUNDANCY,TrySignContractResp.builder().bizSerial(trySignContractReq.getBizSerial()).build());
        }
        //1、保存数据库
        CardTrans cardTrans = buildCardTrans(trySignContractReq);
        cardTransService.insert(cardTrans);

        //2、调用渠道发码
        BindCardResult bindCardResult = paymentBindCardPerformer.tryBindCard(TryBindCardParams.builder()
                        .cardNo(cardTrans.getCardNo())
                .cardType(cardTrans.getCardType())
                .certificateNo(cardTrans.getCertificateNo())
                .bankMobile(cardTrans.getBankMobile())
                .userName(cardTrans.getUserName())
                .sceneCode(cardTrans.getSceneCode())
                .cardChannel(cardTrans.getSystemNo().name())
                .build());

        //3、响应处理，更新数据库
        CardTrans updCardTrans = CardTrans.builder().transSerial(cardTrans.getTransSerial()).outerOrderNo(bindCardResult.getVerifyToken()).build();
        //成功
        if(bindCardResult.getResult().isSuccessStatus()){
            updCardTrans.setTransStatus(TransStatus.PROCESSING);
            updCardTrans.setStatusDesc(TransStatus.PROCESSING.getCaption());
            updCardTrans.setHbCode(HBCode.HBCODE_SUCCESS_CODE.getCode());
            cardTransService.updateByTransSerial(updCardTrans);
            //4、返回对象
            return RespUtil.createSuccessResp(TrySignContractResp.builder().bizSerial(trySignContractReq.getBizSerial()).transSerial(cardTrans.getTransSerial()).transStatus(updCardTrans.getTransStatus().name()).build());
        //失败
        }else {
            Integer hbCode = configFunctions.convert2HBCode(StringUtils.isBlank(bindCardResult.getChannelCode()) ? null : Integer.parseInt(bindCardResult.getChannelCode()), bindCardResult.getMessage(), HBCodeType.PAYMENT_COMMON_BIND_CARD);
            updCardTrans.setTransStatus(TransStatus.ABORT);
            updCardTrans.setStatusDesc(bindCardResult.getMessage());
            updCardTrans.setHbCode(hbCode);
            cardTransService.updateByTransSerial(updCardTrans);
            //4、返回对象
            return RespUtil.createResp(hbCode,bindCardResult.getMessage(),TrySignContractResp.builder().bizSerial(trySignContractReq.getBizSerial()).transStatus(updCardTrans.getTransStatus().name()).build());
        }
    }


    /**
     * 确认协议签约
     * 1、查询记录，校验是否存在
     * 2、渠道验证
     * 3、更新数据状态
     * 4、返回处理。
     * @param comfirmSignContract 确认协议签约请求
     * @return 确认协议签约结果
     */
    @Override
    public ComfirmSignContractResp comfirmSignContract(ComfirmSignContractReq comfirmSignContract) {
        //1、查询记录，校验是否存在
        CardTrans cardTrans = cardTransService.getByBizSerial(comfirmSignContract.getBizSerial());
        if(cardTrans == null){
            //流水号不存在
            return RespUtil.createResp(HBCode.SERIAL_NOT_EXIST_ERROR,ComfirmSignContractResp.builder().build());
        }
        //2、渠道验证
        BindCardResult bindCardResult = paymentBindCardPerformer.confirmBindCard(TryBindCardParams.builder()
                .userName(cardTrans.getUserName())
                .cardNo(cardTrans.getCardNo())
                .cardType(cardTrans.getCardType())
                .certificateNo(cardTrans.getCertificateNo())
                .bankMobile(cardTrans.getBankMobile())
                .verifyToken(cardTrans.getOuterOrderNo())
                .verifyValue(comfirmSignContract.getVerifyValue())
                .build());

        //3、响应处理，更新数据库
        CardTrans updCardTrans = CardTrans.builder().transSerial(cardTrans.getTransSerial()).finishedAt(DateUtil.getNowDate()).build();
        if(bindCardResult.getResult().isSuccessStatus()){
            //支持重复验证，前次验证失败后再成功需要更新状态为处理中
            updCardTrans.setTransStatus(TransStatus.PROCESSING);
            updCardTrans.setStatusDesc(TransStatus.PROCESSING.getCaption());
            updCardTrans.setTransTag(TransTagEnum.SIGN_SUCCESS);
            updCardTrans.setHbCode(HBCode.HBCODE_SUCCESS_CODE.getCode());
            cardTransService.updateByTransSerial(updCardTrans);
            //4、返回对象
            return RespUtil.createSuccessResp(ComfirmSignContractResp.builder().bizSerial(cardTrans.getBizSerial()).verifyStatus(VerifyStatusEnum.VERIFIED_SUCCESS.name()).build());
        }else {
            Integer hbCode = configFunctions.convert2HBCode(StringUtils.isBlank(bindCardResult.getChannelCode()) ? null : Integer.parseInt(bindCardResult.getChannelCode()), bindCardResult.getMessage(), HBCodeType.PAYMENT_COMMON_BIND_CARD);
            updCardTrans.setTransStatus(TransStatus.FAILURE);
            updCardTrans.setTransTag(TransTagEnum.SIGN_FAILED);
            updCardTrans.setStatusDesc(bindCardResult.getMessage());
            updCardTrans.setHbCode(hbCode);
            cardTransService.updateByTransSerial(updCardTrans);
            //4、返回对象
            return RespUtil.createResp(hbCode,bindCardResult.getMessage(),ComfirmSignContractResp.builder().bizSerial(cardTrans.getBizSerial()).verifyStatus(VerifyStatusEnum.VERIFIED_FAIL.name()).build());
        }
    }

    /**
     * 更新签约卡
     * 1、已是终态时直接返回结果
     * 2、执行bf流程
     * 3、流程执行成功直接返回成功
     * 4、流程执行失败
     *      如已完成绑卡按照成功返回
     *          （无论后续调用payment更新数据。
     *          生成协议是否异常，异常会重试，不影响主流程）
     *      未完成绑卡按照失败返回
     * @param refreshSignCardReq 更新签约卡请求
     * @return 更新签约卡结果
     */
    @Override
    public RefreshSignCardResp refreshSignCard(RefreshSignCardReq refreshSignCardReq) {

        List<CardTrans> cardTransList = cardTransService.getByBizSerialList(refreshSignCardReq.getBizSerialList());
        if(CollectionUtils.isEmpty(cardTransList)){
            //流水号不存在
            return RespUtil.createResp(HBCode.SERIAL_NOT_EXIST_ERROR,RefreshSignCardResp.builder().build());
        }
        //已是终态时直接返回结果
        if(cardTransList.stream().allMatch(item -> item.getTransStatus().isFinishedStatus())){
            if(cardTransList.stream().noneMatch(item -> item.getTransStatus().isSuccessStatus())){
                //流水号不存在
                CardTrans failedCardTrans = cardTransList.get(0);
                return RespUtil.createResp(failedCardTrans.getHbCode(),failedCardTrans.getStatusDesc(),RefreshSignCardResp.builder().build());
            }
            //返回对象处理
            List<SignCardVo> signCardVoList = cardTransList.stream().filter(item -> item.getTransStatus().isSuccessStatus())
                    .map(cardTrans -> {
                        return SignCardVo.builder()
                                .bizSerial(cardTrans.getBizSerial())
                                .cardNo(cardTrans.getCardNo())
                                .cardId(cardTrans.getCardId())
                                .build();
                    }).collect(Collectors.toList());
            //返回成功结果
            return RespUtil.createSuccessResp(RefreshSignCardResp.builder().signCardVoList(signCardVoList).build());
        }

        //未验码成功返回失败
        if(cardTransList.stream().anyMatch(item -> !TransTagEnum.SIGN_SUCCESS.equals(item.getTransTag()))){
            return RespUtil.createResp(HBCode.CONFIRM_BIND_CARD_DATA_ERROR,RefreshSignCardResp.builder().build());
        }

        //执行流程
        RefreshSignCardContext refreshSignCardContext = RefreshSignCardContext.builder().bizSerial(IDUtils.genUUID())
                .uid(refreshSignCardReq.getUid()).refreshSignCardReq(refreshSignCardReq).build();
        SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                .bizKey(BizFlowConstants.PAYMENTENGINE_REFRESH_SIGN_CARD_FLOW)
                .bizSerial(refreshSignCardContext.getBizSerial())
                .facts(Maps.newHashMap())
                .build();
        BizflowResp bizflowResp = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
            return refreshSignCardContext;
        }).getBizflowResp();
        //流程执行异常时
        if (!BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
            log.warn("更新签约卡流程异常:{}",bizflowResp.getMessage());
            //如果绑卡已完成则返回成功
            if(CollectionUtils.isNotEmpty(refreshSignCardContext.getSignCardVoList())){
                return RespUtil.createSuccessResp(RefreshSignCardResp.builder().signCardVoList(refreshSignCardContext.getSignCardVoList()).build());
            }
            //绑卡未完成
            String resultDesc = configFunctions.mappingResultDesc(bizflowResp.getMessage());
            int hbCode = refreshSignCardContext.getHbCode() != null ? refreshSignCardContext.getHbCode() : HBCode.BIZ_FLOW_EXECUTE_ERROR.getCode();
            return RespUtil.createResp(hbCode,resultDesc,
                    RefreshSignCardResp.builder().signCardVoList(refreshSignCardContext.getSignCardVoList()).build());

        }
        //流程执行成功，返回对象一定有值，否则异常
        if(CollectionUtils.isEmpty(refreshSignCardContext.getSignCardVoList())){
            throw PEExceptionUtils.newServerException(HBCode.BIZ_FLOW_EXECUTE_ERROR);
        }
        //返回处理
        return RespUtil.createSuccessResp(RefreshSignCardResp.builder().signCardVoList(refreshSignCardContext.getSignCardVoList()).build());
    }

    /**
     * 构建交易信息
     * @param trySignContractReq 协议签约请求对象
     * @return 交易信息
     */
    private CardTrans buildCardTrans(TrySignContractReq trySignContractReq) {
        return CardTrans.builder()
                .bizSerial(trySignContractReq.getBizSerial())
                .uid(StringUtils.EMPTY)
                .cardNo(trySignContractReq.getCardNo())
                .certificateType(trySignContractReq.getCertificateType())
                .certificateNo(trySignContractReq.getCertificateNo())
                .userName(trySignContractReq.getUserName())
                .bankMobile(trySignContractReq.getBankMobile())
                .sceneCode(trySignContractReq.getSceneCode())
                .subSceneCode(CommonConst.SIGN_CONTRACT)
                .systemNo(Function.valueOf(trySignContractReq.getCardChannel()))
                .busiType(trySignContractReq.getBusiType())
                .requestSource(trySignContractReq.getRequestSource())
                .extInfo(trySignContractReq.getReqExtInfo())
                .cardType(CardTypeEnum.DEBIT)
                .transSerial(IDUtils.genUUID())
                .transType(TransTypeEnum.BIND_CARD)
                .transStatus(TransStatus.INIT)
                .submitAt(DateUtil.getNowDate())
                .build();
    }
}
