package cn.caijiajia.payment.service.common.factory;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.ReconDiffHandlePlanEnum;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.common.recon.IReconDiffDealService;
import org.apache.http.util.Args;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 根据 eventType 映射对应的 event handler
 *
 * @date 2021-09-15 15:04
 */
@Service
public class ReconDiffHandleFactory {

    /**
     * 对账差异处理
     */
    private static final Map<ReconDiffHandlePlanEnum, IReconDiffDealService> RECON_DIFF_HANDLER_MAP = new HashMap<>();

    /**
     * 代收，修复数据
     */
    @Resource(name = "userPayDataRepairReconDiffDealServiceImpl")
    private IReconDiffDealService userPayDataRepairReconDiffDealServiceImpl;

    /**
     * 代收，退款
     */
    @Resource(name = "userPayRefundReconDiffDealServiceImpl")
    private IReconDiffDealService userPayRefundReconDiffDealServiceImpl;

    /**
     * 代付，修复数据
     */
    @Resource(name = "merchPayDataRepairReconDiffDealServiceImpl")
    private IReconDiffDealService merchPayDataRepairReconDiffDealServiceImpl;

    @PostConstruct
    public void start() {
        RECON_DIFF_HANDLER_MAP.put(ReconDiffHandlePlanEnum.USER_PAY_UDP_DB, userPayDataRepairReconDiffDealServiceImpl);
        RECON_DIFF_HANDLER_MAP.put(ReconDiffHandlePlanEnum.USER_PAY_REFUND, userPayRefundReconDiffDealServiceImpl);
        RECON_DIFF_HANDLER_MAP.put(ReconDiffHandlePlanEnum.MERCH_PAY_UDP_DB, merchPayDataRepairReconDiffDealServiceImpl);
    }

    public IReconDiffDealService getReconDiffDealService(ReconDiffHandlePlanEnum reconDiffHandlePlanEnum) {
        Args.notNull(reconDiffHandlePlanEnum, "reconDiffHandlePlanEnum");

        IReconDiffDealService reconDiffDealService = RECON_DIFF_HANDLER_MAP.get(reconDiffHandlePlanEnum);
        if (Objects.isNull(reconDiffDealService)) {
            throw new CjjServerException(ErrorRspCodeEnum.RECON_DIFF_REPAIR_HANDLE_PLAN_NOT_FOUND_ERROR.getCode(), ErrorRspCodeEnum.RECON_DIFF_REPAIR_HANDLE_PLAN_NOT_FOUND_ERROR.getMsg());
        }
        return reconDiffDealService;
    }

}
