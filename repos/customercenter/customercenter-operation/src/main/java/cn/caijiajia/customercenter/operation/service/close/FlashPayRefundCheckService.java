package cn.caijiajia.customercenter.operation.service.close;

import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import cn.caijiajia.tradeorder.common.resp.refund.RefundCheckResp;
import cn.caijiajia.tradeorder.feignclient.RefundOrderFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 功能描述：还享花退款注销校验,需校验是否有流程中的退款
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
@Service
@Slf4j
public class FlashPayRefundCheckService implements CloseCheckServiceInterface {

    @Resource
    private RefundOrderFeignClient refundOrderFeignClient;

    @Override
    public SystemCheckResult checkClose(String uid) {
        SystemCheckResult checkResult = SystemCheckResult.builder()
                .systemType(getSystemType())
                .build();
        try {
            //还享花退款注销校验
            RefundCheckResp refundCheckResp = refundOrderFeignClient.dcpRefundCheck(uid);
            Boolean refundCheckPassed = refundCheckResp.getPassed();
            //校验通过
            if (refundCheckPassed.equals(Boolean.TRUE)) {
                checkResult.markAsPassed();
                return checkResult;
            }
            //校验未通过
            CloseCheckDetail closeCheckDetail = buildRefundCheckDetail(refundCheckResp);
            LogUtil.info("还享花退款注销校验未通过", "checkClose", uid, closeCheckDetail);
            checkResult.markAsNotPassed(closeCheckDetail);
        } catch (Exception e) {
            LogUtil.warn("还享花退款注销校验异常", "checkClose", e, uid);
            checkResult.markAsFailed(e);
        }
        return checkResult;
    }

    /**
     * 构造还享花退款注销校验详情
     *
     * @param refundCheckResp 退款注销校验结果
     * @return 退款注销校验详情
     */
    private CloseCheckDetail buildRefundCheckDetail(RefundCheckResp refundCheckResp) {
        return CloseCheckDetail.builder()
                .refundInfo(CloseCheckDetail.ReFundInfo.builder()
                        .orderNos(refundCheckResp.getRefundOrderNos())
                        .totalRefundAmount(refundCheckResp.getRefundAmount())
                        .build())
                .build();
    }

    /**
     * 获取系统类型
     *
     * @return 系统枚举
     */
    @Override
    public InternalCheckSystemEnum getSystemType() {
        return InternalCheckSystemEnum.FLASH_PAY_REFUND;
    }
}
