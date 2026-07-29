package cn.caijiajia.channelcoreapi.integration.loan.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.convertor.RepayMapping;
import cn.caijiajia.channelcoreapi.domain.loan.CertificateSyncBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.loan.ILoanDelegator;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loancore.common.req.FileIncomeNoticeReq.FileIncomeItem;

import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 调用loan应用相关接口委托类
 *
 * @author: wuqingwu
 * @create: 2025/02/12 19:20
 */
@Slf4j
@Component
public class HbLoanDelegator extends BaseHbDelegator implements ILoanDelegator {


    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;

    /**
     * 获取订单信息
     *
     * @param uid         用户id
     * @param orderNoList 订单号
     * @param statusList  状态列表
     * @param includePlan 是否查询分期
     * @return 订单信息
     */
    @Override
    public List<StageOrderBO> getOrdersInfo(String uid, List<String> orderNoList, List<String> statusList, Boolean includePlan) {
        return super.apply(() -> {
            StageOrdersResp stageOrders = loanFeignClientProxy.getOrdersInfo(uid, null, orderNoList, statusList, includePlan, false);
            if (stageOrders == null || CollectionUtils.isEmpty(stageOrders.getOrdersInfoList())) {
                return Lists.newArrayList();
            }
            return RepayMapping.INSTANCE.convertStageOrderBOList(stageOrders.getOrdersInfoList());
        });
    }
    
    @Override
    public boolean fileIncomeNotice(String batchNo, String bucketName, String source,
            List<FileIncomeItem> fileIncomeItems) {
        return false;
    }

    @Override
    public boolean certificateSync(List<CertificateSyncBO> certificateSyncList) {
        return false;
    }

    @Override
    protected String callError() {
        return CallError.CALL_LOAN_ERROR.getMsg();
    }


}
