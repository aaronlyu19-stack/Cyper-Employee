package cn.caijiajia.lendengine.service.impl.lend.resolver;

import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.lend.bo.*;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.lend.v4.service.LendBizBlockService;
import cn.caijiajia.loanutil.bo.CardBo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 预借款借款提交处理
 *
 * @author 付晓飞
 * @date 2023/4/27 2:31 下午
 */
@Service
public class PreloanLendResolver extends AbstractCommonLendResolver {

    @Autowired
    private LendBizBlockService lendBizBlockService;

    @Override
    protected BizTypeCode getBizType(String bizType) {
        return BizTypeCode.CASH;
    }

    @Override
    public UserLendData getUserLendData(UserLendDataInput userLendDataInput) {
        return null;
    }

    @Override
    public UserCardData getUserCardData(UserCardDataInput input) {
        return null;
    }

    @Override
    public LendApplyResult submitLendApply(LendApplyInput input) {
        LendApplyResult lr = new LendApplyResult();
        // 设置优惠券信息
        input.setCoupon(safetyRpc.getCoupon(input.getCouponId()));
        // 获取卡
        CardBo lendCard = safetyRpc.getCardByCardId(input.getLendCardId());
        // 预借款用户信息放置空信息
        lr.setUserInfo(new UserInfo());
        input.setLendCard(lendCard);
        lr.setLendCard(LendUtils.buildCardDom(input.getLendCard()));
        // 后置阻断 + 补件
        LendRiskBlockOutputForLendSubmit lendBlockOutputForSubmit = lendBizBlockService.bizBlockForLendSubmit(input);
        // 后置补件
        lr.setLendRiskBlockOutput(lendBlockOutputForSubmit);
        return lr;
    }
}
