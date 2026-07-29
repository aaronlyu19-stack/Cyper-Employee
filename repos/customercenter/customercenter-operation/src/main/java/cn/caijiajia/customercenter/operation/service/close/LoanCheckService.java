package cn.caijiajia.customercenter.operation.service.close;

import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import cn.caijiajia.loancore.common.resp.UserCancellationCheckResp;
import cn.caijiajia.loancoreapi.feignclient.xdloancore.LoanClient;
import cn.sunline.feignclient.UserCancellationCheckClient;
import cn.sunline.feignclient.model.tnq.UserCancellationCheckFeign;
import cn.sunline.feignclient.model.tnq.UserCancellationCheckReqFeign;
import de.danielbechler.util.Collections;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 功能描述：账务注销校验，需校验客户是否有在贷和待返现金额
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
@Service
@Slf4j
public class LoanCheckService implements CloseCheckServiceInterface {

    @Resource
    private LoanClient loanClient;

    @Resource
    private CommonConfigs commonConfigs;

    @Resource
    private UserCancellationCheckClient userCancellationCheckClient;

    // 小贷和中禾信主体
    public static final int XD_OR_ZHX = 1;

    @Override
    public SystemCheckResult checkClose(String uid) {
        SystemCheckResult checkResult = SystemCheckResult.builder()
                .systemType(getSystemType())
                .build();
        try {
            // 当前应用所在主体,判断是数禾主体还是小贷中禾信主体
            Integer systemType = commonConfigs.getIsCqxdOrZhx();
            if(systemType.equals(XD_OR_ZHX)){
                // 小贷中禾信账务注销校验
                cqxdOrZhxLoanCheck(uid, checkResult);
            }else{
                // 数禾账务注销校验
                shuHeLoanCheck(uid, checkResult);
            }
        } catch (Exception e) {
            LogUtil.warn("账务系统注销校验异常","checkClose",e,uid);
            checkResult.markAsFailed(e);
        }
        return checkResult;
    }

    /**
     * 数禾主体注销校验流程，调用远程服务获取校验结果并处理。
     *
     * @param uid 客户uid
     * @param checkResult 校验结果对象，用于记录校验状态和详情
     */
    private void shuHeLoanCheck(String uid, SystemCheckResult checkResult) {
        // 账务注销校验
        UserCancellationCheckReqFeign reqFeign = new UserCancellationCheckReqFeign();
        reqFeign.setUid(uid);
        UserCancellationCheckFeign loanCheckResp = userCancellationCheckClient.loanSummaryForCancellation(reqFeign);
        // 校验通过
        if(loanCheckResp.isCancelable()){
            checkResult.markAsPassed();
            return;
        }
        // 校验不通过
        CloseCheckDetail detail = buildShuHeLoanCheckDetail(loanCheckResp);
        LogUtil.info("账务注销校验不通过", "shuHeLoanCheck",uid,detail);
        checkResult.markAsNotPassed(detail);
    }

    /**
     * 小贷中禾信主体注销校验流程，调用远程服务获取校验结果并处理。
     *
     * @param uid 客户uid
     * @param checkResult 校验结果对象，用于记录校验状态和详情
     */
    private void cqxdOrZhxLoanCheck(String uid, SystemCheckResult checkResult) {
        // 账务注销校验
        UserCancellationCheckResp userCancellationCheckResp = loanClient.loanSummaryForCancellation(uid);
        // 校验通过
        if(userCancellationCheckResp.isCancelable()){
            checkResult.markAsPassed();
            return;
        }
        // 校验不通过
        CloseCheckDetail detail = buildLoanCheckDetail(userCancellationCheckResp);
        LogUtil.info("账务注销校验不通过", "cqxdOrZhxLoanCheck",uid,userCancellationCheckResp);
        checkResult.markAsNotPassed(detail);
    }

    /**
     * 构造数禾主体的账务注销校验详情信息。
     *
     * @param userCancellationCheckResp 数禾账务注销校验响应数据
     * @return 构造后的校验详情对象
     */
    private CloseCheckDetail buildLoanCheckDetail(UserCancellationCheckResp userCancellationCheckResp) {
        if(Objects.isNull(userCancellationCheckResp)){
            return null;
        }
        List<UserCancellationCheckResp.ActiveLoanDetail> activeLoanDetails = userCancellationCheckResp.getActiveLoanDetails();
        List<CloseCheckDetail.LoanOrderDetail> loanOrders = null;
        // 转换在贷订单详情
        if(!Collections.isEmpty(activeLoanDetails)){
            loanOrders = activeLoanDetails.stream().map(detail -> CloseCheckDetail.LoanOrderDetail.builder()
                            .orderNo(detail.getOrderNo())
                            .assetId(detail.getAssetId())
                            .pendingAmount((long) detail.getUnpaidAmount())
                            .build())
                    .collect(Collectors.toList());
        }
        // 转换退款订单详情
        List<UserCancellationCheckResp.RebateOrder> rebateOrders = userCancellationCheckResp.getRebateOrders();
        CloseCheckDetail.ReFundInfo refundInfo = null;
        if (!Collections.isEmpty(rebateOrders)) {
            List<String> orderNos = rebateOrders.stream()
                    .map(UserCancellationCheckResp.RebateOrder::getOrderNo)
                    .collect(Collectors.toList());
            Long totalRefundAmount = rebateOrders.stream()
                    .mapToLong(UserCancellationCheckResp.RebateOrder::getLeftRebateAmt)
                    .sum();
            refundInfo = CloseCheckDetail.ReFundInfo.builder()
                    .orderNos(orderNos)
                    .totalRefundAmount(totalRefundAmount)
                    .build();
        }
        // 构建校验详情
        return CloseCheckDetail.builder()
                .loanOrders(loanOrders)
                .refundInfo(refundInfo)
                .build();
    }

    /**
     * 构造小贷中禾信主体的账务注销校验详情信息。
     *
     * @param loanCheckResp 小贷中禾信账务注销校验响应数据
     * @return 构造后的校验详情对象
     */
    private CloseCheckDetail buildShuHeLoanCheckDetail(UserCancellationCheckFeign loanCheckResp) {
        if(Objects.isNull(loanCheckResp)){
            return null;
        }
        List<UserCancellationCheckFeign.ActiveLoanDetail> activeLoanDetails = loanCheckResp.getActiveLoanDetails();
        List<CloseCheckDetail.LoanOrderDetail> loanOrders = null;
        // 转换在贷订单详情
        if(!Collections.isEmpty(activeLoanDetails)){
            loanOrders = activeLoanDetails.stream().map(detail -> CloseCheckDetail.LoanOrderDetail.builder()
                            .orderNo(detail.getBillNo())
                            .assetId(detail.getAssetId())
                            .pendingAmount((long) detail.getUnpaidAmount())
                            .build())
                    .collect(Collectors.toList());
        }
        // 转换退款订单详情
        List<UserCancellationCheckFeign.RebateLoan> rebateOrders = loanCheckResp.getRebateLoans();
        CloseCheckDetail.ReFundInfo refundInfo = null;
        if (!Collections.isEmpty(rebateOrders)) {
            List<String> orderNos = rebateOrders.stream()
                    .map(UserCancellationCheckFeign.RebateLoan::getBillNo)
                    .collect(Collectors.toList());
            Long totalRefundAmount = rebateOrders.stream()
                    .mapToLong(UserCancellationCheckFeign.RebateLoan::getLeftRebateAmt)
                    .sum();
            refundInfo = CloseCheckDetail.ReFundInfo.builder()
                    .orderNos(orderNos)
                    .totalRefundAmount(totalRefundAmount)
                    .build();
        }
        // 构建校验详情
        return CloseCheckDetail.builder()
                .loanOrders(loanOrders)
                .refundInfo(refundInfo)
                .build();
    }

    /**
     * 获取当前系统对应的内部校验系统枚举值。
     *
     * @return 内部校验系统枚举值（LOAN）
     */
    @Override
    public InternalCheckSystemEnum getSystemType() {
        return InternalCheckSystemEnum.LOAN;
    }

}