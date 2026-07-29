package cn.caijiajia.channelcore.components.service.repay;


import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.UserCardInfoBo;
import cn.caijiajia.channelcore.components.domain.common.RepayOrderInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.UserLendInfoBO;
import cn.caijiajia.channelcore.components.domain.repay.RepayApplyBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayResultBo;
import cn.caijiajia.channelcore.components.domain.repay.RepayTrialBo;
import cn.caijiajia.channelcore.components.integration.loancore.LoanCoreProxy;
import cn.caijiajia.channelcore.components.integration.repayengine.RepayEngineProxy;
import cn.caijiajia.channelcore.components.service.card.CardIntegrationService;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.components.service.notify.NotifyIntegrationService;
import cn.caijiajia.channelcore.constants.channelfront.FunctionCodeEnum;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.repository.entity.LendOrderExt;
import cn.caijiajia.channelcore.resp.RepayIncomeOrderVo;
import com.alibaba.fastjson.JSON;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


/**
 * 还款动作-外部服务调用相关操作
 */
@Service
public class RepayService {

    @Autowired
    private CardIntegrationService cardIntegrationService;

    @Autowired
    private LoanCoreProxy loanCoreProxy;

    @Autowired
    private RepayEngineProxy repayengineProxy;


    @Autowired
    private NotifyIntegrationService notifyIntegrationService;

    @Autowired
    private RepayResultBoConvert repayResultBoConvert;

    @Autowired
    private LendDbService lendDbService;


    /**
     * 还款试算
     *
     * @param repayTrialBo
     */
    public RepayTrialBo repayTrial(RepayTrialBo repayTrialBo) {
        // 1.填充订单信息
        loanCoreProxy.getOrdersInfo(repayTrialBo);

        // 2.还款试算
        repayengineProxy.repayTrial(repayTrialBo);

        return repayTrialBo;
    }

    /**
     * 还款申请
     *
     * @param repayApplyBo
     */
    public RepayResultBo repayApply(RepayApplyBo repayApplyBo, RepayTrialBo repayTrialBo) {

        return repayengineProxy.repayApply(repayApplyBo, repayTrialBo);
    }

    /**
     * 还款结果同步
     *
     * @param repayResultBo
     */
    public void repayResultSync(RepayResultBo repayResultBo) {
        repayengineProxy.repayResult(repayResultBo);
    }

    /**
     * 还款结果通知
     *
     * @param repayApplyBo
     * @param configBo
     */
    public void repayResultNotify(RepayApplyBo repayApplyBo, ChannelConfigBo configBo) {
        notifyIntegrationService.notifyChannelMessage(repayApplyBo, configBo, FunctionCodeEnum.REPAY_RESULT.getCode(), (RepayApplyBo k) -> repayResultBoConvert.convertNotify(k));

    }

    /**
     * 还款绑卡
     *
     * @param repayApplyBo
     */
    public void repayBindCard(RepayApplyBo repayApplyBo) {
        UserCardInfoBo userCardInfoBo = repayApplyBo.getUserCardInfoBo();
        if (userCardInfoBo != null) {
            fullParamBindCardReq(userCardInfoBo, repayApplyBo);
            cardIntegrationService.bindCard(repayApplyBo.getChannel(), userCardInfoBo.getUid(), Lists.newArrayList(userCardInfoBo));
        }
    }

    private void fullParamBindCardReq(UserCardInfoBo userCardInfoBo, RepayApplyBo repayApplyBo) {
        userCardInfoBo.setUid(repayApplyBo.getUid());
        if (userCardInfoBo.getSceneCode() == null) {
            userCardInfoBo.setSceneCode(BizSceneEnum.REPAY);
        }
    }

    public List<RepayIncomeOrderVo> getRepayIncomeInfo(String bizSerial, String uid) {
        return loanCoreProxy.repayIncomeQuery(bizSerial, uid);
    }

    /**
     * 订单信息增强
     * @param repayApplyBo 订单信息
     */
    public void enhanceOrderInfo(RepayApplyBo repayApplyBo) {
        String order = repayApplyBo.getRepayOrderInfoBoList().stream().map(RepayOrderInfoBo::getOrderNo).findFirst().orElse(null);
        LendOrderExt lendOrder = lendDbService.findOneByOrderNo(order);
        UserLendInfoBO userLendInfoBO = Optional.ofNullable(lendOrder).map(LendOrderExt::getRequestInfo).map(e -> JSON.parseObject(e, LendApplyInfoBo.class)).map(LendApplyInfoBo::getUserLendInfo).orElse(null);
        if (userLendInfoBO != null) {
            repayApplyBo.getRepayResultBo().setJointLoan(userLendInfoBO.getJointLoan());
            repayApplyBo.getRepayResultBo().setAssetBank(userLendInfoBO.getAssetBank());
            repayApplyBo.getRepayResultBo().setAssetId(userLendInfoBO.getAssetId());
        }
    }
}
