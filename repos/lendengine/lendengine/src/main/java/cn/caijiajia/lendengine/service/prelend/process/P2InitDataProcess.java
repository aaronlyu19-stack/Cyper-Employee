package cn.caijiajia.lendengine.service.prelend.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.customercenter.sdk.GrayUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.preloan.*;
import cn.caijiajia.lendengine.domain.PendingLendRequest;
import cn.caijiajia.lendengine.lendcommonservice.service.cache.BizCacheService;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.prelend.BizFlowPreLendService;
import cn.caijiajia.lendengine.service.prelend.PendingLendRequestService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

/**
 * 预借款-初始化数据
 *
 * @author gyk
 * @date 2022/4/16 10:24 AM
 */
@Slf4j
@Service
public class P2InitDataProcess extends BizFlowPreLendService {

    @Autowired
    private CardFeignClient cardFeignClient;

    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    @Autowired
    private BizCacheService bizCacheService;

    @Autowired
    private PendingLendRequestService pendingLendRequestService;

    @Autowired
    private LendengineProducer lendengineProducer;

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public ProcessResult dealProcess(ProcessContext<PreLoanProcessContext> context) {
        // 异步消息流程PASS
        if (isAsyProcess(context)) {
            return createSuccessProcessResult();
        }
        //获取请求和授信状态
        PreLendExecutionReq req = context.getRequestParam().getPreLendExecutionReq();
        String auditStatus = context.getRequestParam().getAuditStatus();
        //缓存当前用户的cjjId(小程序渠道没设备号)-后续有可能走到接消息的异步放款流程里
        if (StringUtils.isNotEmpty(ParameterThreadLocal.getCjjId())) {
            bizCacheService.cachePreLendCjjId(req.getUid(), ParameterThreadLocal.getCjjId());
        }
        // 根据还款卡ID和借款卡ID查询对应的卡片信息
        CardVo repayCardInfo = queryCardByCardId(req.getRepayCardId(), req.getUid());
        CardVo lendCardInfo = queryCardByCardId(req.getLendCardId(), req.getUid());

        // 保存预借款请求
        savePreLoanRequest(req, auditStatus, repayCardInfo, lendCardInfo);

        // 保存预借款扩展信息
        savePreLoanRequestExtend(req, repayCardInfo, lendCardInfo);

        return createSuccessProcessResult();
    }


    /**
     * 根据cardId 获取 卡信息
     *
     * @param cardId 卡ID
     * @param uid
     * @return CardVo 卡信息
     */
    private CardVo queryCardByCardId(String cardId, String uid) {
        CardWrapper cardWrapper;
        if (GrayUtil.inGray(uid)) {
            cardWrapper = customerCardFeignClientProxy.getCardByCardId(uid, cardId);
        } else {
            cardWrapper = cardFeignClient.getCard(cardId);
        }
        if (null != cardWrapper && null != cardWrapper.getCard()) {
            return cardWrapper.getCard();
        }
        return null;
    }

    /**
     * 保存预借款请求信息
     *
     * @param req           包含预借款请求详情的PreSureReq对象
     * @param auditStatus   审核状态字符串
     * @param repayCardInfo 还款卡信息
     * @param lendCardInfo  借款卡信息
     */
    private void savePreLoanRequest(PreLendExecutionReq req, String auditStatus, CardVo repayCardInfo, CardVo lendCardInfo) {
        // 获取还款卡号和借款卡号
        String repayCardNo = null == repayCardInfo ? null : repayCardInfo.getCardNo();
        String lendCardNo = null == lendCardInfo ? null : lendCardInfo.getCardNo();

        // 初始化待借款请求对象
        PendingLendRequest request = new PendingLendRequest();
        // 填充请求详情
        request.setBusinessType(req.getBizType());
        request.setCouponId(req.getCouponId());
        request.setLendCardId(req.getLendCardId());
        request.setLendCardNo(lendCardNo);
        request.setRepayCardId(req.getRepayCardId());
        request.setRepayCardNo(repayCardNo);
        request.setLendToken(req.getLoanLifeToken());
        request.setLendType(req.getLendType());
        request.setPrincipalStrategy(req.isAllLoanFlag() ? PrincipalStrategy.FULL_EXPENDITURE.name() : PrincipalStrategy.USER_WILL.name());
        request.setRequestedPrincipal(req.getLendAmount());
        request.setStage(req.getStage());
        request.setUserStatus(auditStatus);
        request.setUid(req.getUid());
        request.setStatus(PreLoanStatus.INIT.name());
        request.setLendLocation(req.getLendLocationLabel());

        // 保存预借款请求
        pendingLendRequestService.savePendingLendRequest(request);

        // 发送预借款消息
        lendengineProducer.sendHeavyPreLoanMsg(request.getUid(), PreLoanMsgTypeEnum.PRE_LOAN_COMMIT);
    }

    /**
     * 缓存预借款扩展信息
     * <p>
     * 该方法用于将预借款请求的扩展信息缓存起来。它接收一个预借款需求对象、一张还款用的银行卡信息和一张借款用的银行卡信息，
     * 并将这些信息整理后缓存至系统中，以供后续流程使用。
     *
     * @param req           预借款需求对象，包含借款人的各种信息及借款详情。
     * @param repayCardInfo 还款用的银行卡信息，包含银行卡的各种详情。
     * @param lendCardInfo  借款用的银行卡信息，包含银行卡的各种详情。
     */
    private void savePreLoanRequestExtend(PreLendExecutionReq req, CardVo repayCardInfo, CardVo lendCardInfo) {
        PreLoanExtendParam extendParam = new PreLoanExtendParam();
        // 基本信息
        extendParam.setUid(req.getUid());
        extendParam.setPrinciple(req.getLendAmount());
        extendParam.setBizSerial(UUID.randomUUID().toString());
        extendParam.setBusinessType(req.getBizType());
        extendParam.setCouponId(req.getCouponId());
        extendParam.setCjjId(ParameterThreadLocal.getCjjId());
        extendParam.setStage(req.getStage());
        extendParam.setLendType(req.getLendType());
        extendParam.setLoanLifeToken(req.getLoanLifeToken());
        extendParam.setUserProfessionMap(req.getUserProfessionMap());
        extendParam.setCompany(req.getCompany());
        extendParam.setIncome(req.getIncome());
        extendParam.setMarriageStatus(req.getMarriageStatus());
        extendParam.setRepayWayType(req.getRepaymentWayType());
        extendParam.setProcessFlag(1);
        extendParam.setLendLocationLabel(req.getLendLocationLabel());

        // 借款用途信息
        if (MapUtils.isNotEmpty(req.getLendPurposeMap())) {
            String lendUse = null;
            for (Map.Entry<String, String> entry : req.getLendPurposeMap().entrySet()) {
                lendUse = entry.getValue();
            }
            extendParam.setLendUse(lendUse);
        }

        // 银行卡信息
        extendParam.setCreditCard(repayCardInfo);
        extendParam.setDebitCard(lendCardInfo);

        // 缓存预借款扩展信息
        PreLendExpireConfigBo preLendExpireConfig = configs.getPreLendExpireConfig();
        bizCacheService.cachePendingLendRequestExtend(req.getLoanLifeToken(), JSON.toJSONString(extendParam), preLendExpireConfig.getPreLoanExpireDay());
    }


}
