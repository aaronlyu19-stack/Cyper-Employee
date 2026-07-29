package cn.caijiajia.channelcoreapi.processor.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.domain.lend.LeLendConfirmResultBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendCheckResultBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.service.lend.LendCheckService;
import cn.caijiajia.channelcoreapi.service.lend.LendSubmitService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 借款提交
 *
 * @author liuchenglong
 * @date 2025-02-20 11:08
 */
@Slf4j
@Service
public class LendSubmitProcess extends BaseLendSubmitAsyncProcess {

    @Autowired
    private LendCheckService lendCheckService;
    @Autowired
    private LendSubmitService lendSubmitService;

    @Override
    public ProcessResult process(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext) {
        super.loadIfAbsent(lendSubmitContext);
        LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
        final String channel = lendSubmitBO.getChannel();
        final String lendSerial = lendSubmitBO.getLendSerial();
        final String uid = lendSubmitBO.getUid();
        final String couponId = lendSubmitBO.getCouponId();
        // 优惠券id校验
        this.checkCouponId(channel, couponId, uid).ifPresent(lendSubmitBO::setUsableCouponId);
        // 借款前用户信息校验
        this.checkUserInfo(lendSubmitBO);
        // 借款提交 专递权益参数
        final LeLendConfirmResultBO leLendConfirmResultBO = lendSubmitService.lendSubmit(lendSubmitBO);
        // 更新订单号
        if (leLendConfirmResultBO != null && StringUtils.isNotBlank(leLendConfirmResultBO.getOrderNo())) {
            lendSubmitBO.setOrderNo(leLendConfirmResultBO.getOrderNo());
        }
        super.updateLendRecord(channel, lendSerial, lendSubmitBO);
        return createSuccessProcessResult();
    }


    /**
     * 借款前用户信息校验
     *
     * @param lendSubmitBO 借款对象
     */
    private void checkUserInfo(LendSubmitBO lendSubmitBO) {
        // todo 用户信息校验
    }

    /**
     * 校验优惠券id
     *
     * @param channel  渠道
     * @param couponId 优惠券id
     * @param uid      用户id
     * @return 可用的优惠券id
     */
    private Optional<String> checkCouponId(String channel, String couponId, String uid) {
        LendCheckResultBO lendCheckResultBO = lendCheckService.checkCouponId(channel, couponId, uid);
        if (lendCheckResultBO.isPass()) {
            return Optional.ofNullable(couponId);
        }
        return Optional.empty();
    }

    @Override
    public String getName() {
        return "借款提交";
    }
}
