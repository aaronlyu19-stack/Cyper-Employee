package cn.caijiajia.repayengine.service.repay.lightasset.impl;

import cn.caijiajia.bankgateway.common.req.RepayCancelReq;
import cn.caijiajia.bankgateway.common.req.VerifyCodeReq;
import cn.caijiajia.bankgateway.common.resp.RepayCancelResp;
import cn.caijiajia.bankgateway.common.resp.VerifyCodeResp;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.enums.ExpireResultEnum;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.VerifyResultEnum;
import cn.caijiajia.repayengine.common.req.LightAssetSyncExpireReq;
import cn.caijiajia.repayengine.common.req.LightAssetSyncVerifyReq;
import cn.caijiajia.repayengine.common.resp.LightAssetSyncExpireResp;
import cn.caijiajia.repayengine.common.resp.LightAssetSyncVerifyResp;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.repay.lightasset.LightAssetSyncRepayService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 轻资产同步还款服务实现
 * Vl3.2.0 先提交再验码模式
 *
 * @author RepayEngine
 */
@Slf4j
@Service
public class LightAssetSyncRepayServiceImpl implements LightAssetSyncRepayService {

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public LightAssetSyncVerifyResp verify(LightAssetSyncVerifyReq req) {
        RepayApply repayApply = validateAndGetRepayApply(req.getBizSerial(), req.getUid());

        // 获取非终态的扣款单列表
        List<DeductBill> deductBillList = getNonFinishedDeductBills(repayApply.getRepayApplyNo());
        if (CollectionUtils.isEmpty(deductBillList)) {
            throw REExceptionUtils.newClientException(ErrorCode.LIGHT_ASSET_SYNC_STATUS_ERROR, "未找到可用的扣款单");
        }

        // 遍历所有非终态扣款单进行验码,只要有一个失败就返回失败
        int validCount = 0;
        String firstFailReason = null;

        for (DeductBill deductBill : deductBillList) {
            if (StringUtils.isBlank(deductBill.getIncomeSerialNo())) {
                log.warn("扣款单 {} 的 incomeSerialNo 为空，跳过", deductBill.getDeductBillNo());
                continue;
            }

            validCount++;

            // 使用 incomeSerialNo 作为 bizSerial 调用BG验码接口
            VerifyCodeReq verifyCodeReq = VerifyCodeReq.builder()
                    .bizSerial(deductBill.getIncomeSerialNo())
                    .uid(req.getUid())
                    .vCode(req.getVerifyCode())
                    .bank(deductBill.getAssetBank().name())
                    .build();

            VerifyCodeResp verifyCodeResp = bankGateWayClient.verifySmsCode(verifyCodeReq);

            if (verifyCodeResp != null && StringUtils.equalsIgnoreCase("SUCCESS", verifyCodeResp.getVerifyResult())) {
                log.info("扣款单 {} 验码成功", deductBill.getDeductBillNo());
            } else {
                // 有一个失败就记录并返回失败
                String failReason = verifyCodeResp != null ? verifyCodeResp.getFailReason() : "验码失败";
                log.warn("扣款单 {} 验码失败: {}", deductBill.getDeductBillNo(), failReason);

                if (firstFailReason == null) {
                    firstFailReason = failReason;
                }

                // 立即返回失败,让上游重试
                return LightAssetSyncVerifyResp.builder()
                        .repayApplyNo(repayApply.getRepayApplyNo())
                        .verifyResult(VerifyResultEnum.FAIL)
                        .desc(firstFailReason)
                        .build();
            }
        }

        // 所有扣款单都验码成功
        if (validCount > 0) {
            // 验码成功，设置 verifyCompleted 标记
            // P026000 验码网关节点读取此标记判断是否跳过验码等待
            repayApplyService.addExtInfoKV(repayApply.getRepayApplyNo(), Constant.EXT_VERIFY_COMPLETED, Boolean.TRUE.toString());

            return LightAssetSyncVerifyResp.builder()
                    .repayApplyNo(repayApply.getRepayApplyNo())
                    .verifyResult(VerifyResultEnum.SUCCESS)
                    .desc("验码成功")
                    .build();
        }

        // 没有有效的扣款单
        return LightAssetSyncVerifyResp.builder()
                .repayApplyNo(repayApply.getRepayApplyNo())
                .verifyResult(VerifyResultEnum.FAIL)
                .desc("没有有效的扣款单可验码")
                .build();
    }

    @Override
    public LightAssetSyncExpireResp expire(LightAssetSyncExpireReq req) {
        RepayApply repayApply = validateAndGetRepayApply(req.getBizSerial(), req.getUid());

        // 获取非终态的扣款单列表
        List<DeductBill> deductBillList = getNonFinishedDeductBills(repayApply.getRepayApplyNo());
        if (CollectionUtils.isEmpty(deductBillList)) {
            throw REExceptionUtils.newClientException(ErrorCode.LIGHT_ASSET_SYNC_STATUS_ERROR, "未找到可用的扣款单");
        }

        // 遍历所有非终态扣款单进行取消还款,只要有一个失败就返回失败
        int validCount = 0;

        for (DeductBill deductBill : deductBillList) {
            if (StringUtils.isBlank(deductBill.getIncomeSerialNo())) {
                log.warn("扣款单 {} 的 incomeSerialNo 为空，跳过", deductBill.getDeductBillNo());
                continue;
            }

            validCount++;

            // 使用 incomeSerialNo 作为 bizSerial 调用BG取消还款接口
            RepayCancelReq repayCancelReq = RepayCancelReq.builder()
                    .bank(deductBill.getAssetBank().name())
                    .uid(req.getUid())
                    .bizSerial(deductBill.getIncomeSerialNo())
                    .build();

            RepayCancelResp repayCancelResp = bankGateWayClient.cancelRepay(repayCancelReq);

            // 根据资金返回的cancelResult匹配状��，只要不是SUCCESS都算失败
            boolean success = repayCancelResp != null
                    && StringUtils.equalsIgnoreCase("SUCCESS", repayCancelResp.getCancelResult());

            if (success) {
                log.info("扣款单 {} 取消还款成功", deductBill.getDeductBillNo());
            } else {
                // 有一个失败就立即返回失败,让上游重试
                log.warn("扣款单 {} 取消还款失败", deductBill.getDeductBillNo());
                return LightAssetSyncExpireResp.builder()
                        .repayApplyNo(repayApply.getRepayApplyNo())
                        .expireResult(ExpireResultEnum.FAIL)
                        .desc("取消失败")
                        .build();
            }
        }

        // 所有扣款单都取消成功
        if (validCount > 0) {
            return LightAssetSyncExpireResp.builder()
                    .repayApplyNo(repayApply.getRepayApplyNo())
                    .expireResult(ExpireResultEnum.SUCCESS)
                    .desc("取消成功")
                    .build();
        }

        // 没有有效的扣款单
        return LightAssetSyncExpireResp.builder()
                .repayApplyNo(repayApply.getRepayApplyNo())
                .expireResult(ExpireResultEnum.FAIL)
                .desc("没有有效的扣款单可取消")
                .build();
    }

    /**
     * 公共前置校验：
     * 1. 还款申请必须存在
     * 2. uid 必须与还款申请的 uid 一致（权限校验）
     * 3. 还款单状态必须为 PROCESSING
     * 4. 扩展字段 verifyRequired 必须为 true（资方要求验码的单子才允许验码/失效操作）
     *
     * @param bizSerial 业务流水号
     * @param uid 请求用户uid
     * @return 校验通过的还款申请
     */
    private RepayApply validateAndGetRepayApply(String bizSerial, String uid) {
        RepayApply repayApply = repayApplyService.getByBizSerial(bizSerial, false);
        if (repayApply == null) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_APPLY_NOT_FOUND);
        }

        if (!StringUtils.equals(uid, repayApply.getUid())) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_APPLY_NOT_FOUND);
        }

        if (!RepayStatus.PROCESSING.equals(repayApply.getRepayStatus())) {
            throw REExceptionUtils.newClientException(ErrorCode.LIGHT_ASSET_SYNC_STATUS_ERROR,
                    "还款单状态不正确，当前状态: " + repayApply.getRepayStatus().getCaption());
        }

        // 校验扩展字段中 verifyRequired=true
        boolean verifyRequired = false;
        if (StringUtils.isNotBlank(repayApply.getExtField())) {
            JSONObject extInfo = JSONObject.parseObject(repayApply.getExtField());
            verifyRequired = BooleanUtils.toBoolean(extInfo.getString(Constant.EXT_VERIFY_REQUIRED));
        }
        if (!verifyRequired) {
            throw REExceptionUtils.newClientException(ErrorCode.LIGHT_ASSET_SYNC_STATUS_ERROR, "该还款单不需要验码");
        }

        return repayApply;
    }

    /**
     * 获取非终态的扣款单列表
     * 终态包括: DEDUCT_SUCCESS, DEDUCT_FAILED, RECORD_SUCCESS, RECORD_FAILED, ABORTED
     */
    private List<DeductBill> getNonFinishedDeductBills(String repayApplyNo) {
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApplyNo);
        if (CollectionUtils.isEmpty(deductBillList)) {
            return null;
        }

        return deductBillList.stream()
                .filter(deductBill -> !deductBill.getDeductStatus().isFinishedStatus())
                .collect(Collectors.toList());
    }
}