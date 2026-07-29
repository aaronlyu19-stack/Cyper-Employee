package cn.caijiajia.lendengine.service.prelend.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.customercenter.sdk.GrayUtil;
import cn.caijiajia.lendengine.common.constant.PreLoanConstant;
import cn.caijiajia.lendengine.common.preloan.PendingLendRequestBo;
import cn.caijiajia.lendengine.common.preloan.PreLoanFailReason;
import cn.caijiajia.lendengine.common.preloan.PreLoanProcessContext;
import cn.caijiajia.lendengine.common.preloan.PreLendExecutionReq;
import cn.caijiajia.lendengine.service.prelend.BizFlowPreLendService;
import cn.caijiajia.lendengine.service.prelend.PreLoanManageService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.common.constant.ErrorRspCode.PRE_LOAN_CARD_UNREAL_NAME_ERROR;

/**
 * 预借款-授信成功后更新卡信息
 *
 * @author gyk
 * @date 2022/4/19 10:05 AM
 */
@Slf4j
@Service
public class P5UpdateCardProcess extends BizFlowPreLendService {

    @Autowired
    private CardFeignClient cardFeignClient;

    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    @Autowired
    private PreLoanManageService preLoanManageService;

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public ProcessResult dealProcess(ProcessContext<PreLoanProcessContext> context) {
        // 获取请求参数中的预确认信息和待处理的借款请求信息
        PreLendExecutionReq req = context.getRequestParam().getPreLendExecutionReq();
        PendingLendRequestBo pendingLendRequestBo = context.getRequestParam().getPendingLendRequestBo();

        // 根据借记卡号和用户ID获取借记卡信息
        CardVo lendCard = getCardByCardNo(pendingLendRequestBo.getLendCardNo(), req.getUid(), "P5UpdateCardProcess获取借记卡信息失败");
        // 根据还款卡号和用户ID获取还款卡信息
        CardVo repayCard = getCardByCardNo(pendingLendRequestBo.getRepayCardNo(), req.getUid(), "P5UpdateCardProcess获取还款卡信息失败");

        // 检查借记卡和还款卡信息是否都获取成功，任一为空则处理卡信息更新失败逻辑并抛出异常
        if (null == lendCard || null == repayCard) {
            preLoanManageService.preLoanFailedWithReason(req.getUid(), req.getLoanLifeToken(),
                    pendingLendRequestBo.getId(), null, PreLoanFailReason.FAILED_BY_UPDATE_CARD,
                    PreLoanConstant.PRE_LOAN_CARD_UNREAL_NAME_ERROR_CODE,
                    PreLoanConstant.PRE_LOAN_CARD_UNREAL_NAME_ERROR_MSG);
            throw ExceptionUtils.newClientException(PRE_LOAN_CARD_UNREAL_NAME_ERROR);
        }
        // 更新借款和还款卡信息
        preLoanManageService.updateCardInfo(context, pendingLendRequestBo, lendCard.getCardId(), repayCard.getCardId());
        // 返回成功处理结果
        return createSuccessProcessResult();
    }


    /**
     * 根据卡号获取卡片信息
     *
     * @param cardNo 卡号，用于查询卡片信息的关键标识
     * @param uid    用户ID，标识查询卡片信息的用户
     * @param logMsg 日志信息，当查询异常时记录的日志内容
     * @return CardVo 卡片信息对象。如果无法查询到卡片信息或发生异常，则返回null
     */
    private CardVo getCardByCardNo(String cardNo, String uid, String logMsg) {
        try {
            // 通过卡号、用户ID和是否需要记录访问日志，远程调用获取卡片包装对象
            CardWrapper cardWrapper;
            if (GrayUtil.inGray(uid)) {
                cardWrapper = customerCardFeignClientProxy.getCardByCardNo(cardNo, uid, true, false);
            } else {
                cardWrapper = cardFeignClient.getCardByCardNo(cardNo, uid, true);
            }
            if (null == cardWrapper) {
                // 如果获取的卡片包装对象为null，则直接返回null
                return null;
            }
            // 从卡片包装对象中获取卡片信息并返回
            return cardWrapper.getCard();
        } catch (Exception e) {
            // 捕获异常，记录日志，并返回null
            log.warn(logMsg);
            return null;
        }
    }
}
