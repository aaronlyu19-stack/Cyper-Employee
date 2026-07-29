package cn.caijiajia.customercenter.operation.service.close;

import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import cn.caijiajia.fundwall.common.resp.fundcore.CheckLightAssetUserCanDeregisterResp;
import cn.caijiajia.fundwall.feignclient.FundWallFeignClient;
import com.alibaba.fastjson.JSON;
import de.danielbechler.util.Collections;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 功能描述：轻资产注销校验，需校验客户是否有在贷及在途件
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
@Service
@Slf4j
public class LightLoanCheckService implements CloseCheckServiceInterface {

    @Resource
    private FundWallFeignClient fundWallFeignClient;

    @Override
    public SystemCheckResult checkClose(String uid) {
        SystemCheckResult checkResult = SystemCheckResult.builder()
                .systemType(getSystemType())
                .build();
        try {
            //轻资产注销校验
            CheckLightAssetUserCanDeregisterResp lightAssetCheckResp = fundWallFeignClient.checkLightAssetUserCanDeregister(uid);
            Boolean passed = lightAssetCheckResp.getCanDeregister();
            //可注销
            if (passed.equals(Boolean.TRUE)) {
                checkResult.markAsPassed();
                return checkResult;
            }
            //处理异常资方
            dealWithExceptionFunds(lightAssetCheckResp);
            // 将阻塞订单映射为在贷订单详情列表
            List<CheckLightAssetUserCanDeregisterResp.BlockingStageOrder> blockingStageOrders = lightAssetCheckResp.getBlockingStageOrders();
            CloseCheckDetail detail = getCloseCheckDetail(blockingStageOrders);
            LogUtil.info("轻资产注销校验未通过: {}", "checkClose", uid, detail);
            checkResult.markAsNotPassed(detail);
        } catch (Exception e) {
            LogUtil.warn("轻资产注销校验异常", "checkClose", e, uid);
            checkResult.markAsFailed(e);
        }
        return checkResult;
    }

    /**
     * 获取轻资产在贷注销校验详情
     *
     * @param blockingStageOrders 阻塞注销订单列表
     * @return 轻资产在贷注销校验详情
     */
    private CloseCheckDetail getCloseCheckDetail(List<CheckLightAssetUserCanDeregisterResp.BlockingStageOrder> blockingStageOrders) {
        List<CloseCheckDetail.LoanOrderDetail> loanOrders = blockingStageOrders.stream()
                .map(order -> CloseCheckDetail.LoanOrderDetail.builder()
                        .orderNo(order.getStageOrderNo())
                        .assetId(order.getAssetId())
                        .pendingAmount(Long.valueOf(order.getRemainAmount()))
                        .build())
                .collect(Collectors.toList());
        return CloseCheckDetail.builder()
                .loanOrders(loanOrders) // 设置在贷订单列表
                .build();
    }

    /**
     * 处理轻资产校验异常资方
     *
     * @param lightAssetCheckResp 轻资产注销校验结果
     */
    private void dealWithExceptionFunds(CheckLightAssetUserCanDeregisterResp lightAssetCheckResp) {
        // 获取订单异常资方
        List<String> exceptionFunds = lightAssetCheckResp.getExceptionFunds();
        if(!Collections.isEmpty(exceptionFunds)){
            LogUtil.warn("存在获取订单异常资方", "dealWithExceptionFunds",exceptionFunds);
        }
    }

    /**
     * 获取系统类型
     *
     * @return 系统枚举
     */
    @Override
    public InternalCheckSystemEnum getSystemType() {
        return InternalCheckSystemEnum.LIGHT_LOAN;
    }
}
