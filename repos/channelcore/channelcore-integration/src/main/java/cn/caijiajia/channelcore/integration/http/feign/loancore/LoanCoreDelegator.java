package cn.caijiajia.channelcore.integration.http.feign.loancore;

import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * <pre>
 * 客户账新核心接口委托
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/14
 */
@Component("ChannelLoanCoreDelegator")
public class LoanCoreDelegator {

    /**
     * 订单维度
     */
    private static final String LOAN_RANGE = "L";
    /**
     * 分期维度
     */
    private static final String TERM_RANGE = "T";

    @Autowired
    private TnqBillClientV2 tnqBillClientV2;

    /**
     * 订单查询
     *
     * @param uid       用户ID
     * @param orderNo  订单号
     * @param queryPlan 是否查询分期
     * @return
     */
    public LoanInfoNewItemFeignV2 tnqBill(String uid, String orderNo, boolean queryPlan) {
        TnqBillRespFeignV2 tnqBillResp = this.tnqBill(uid, Lists.newArrayList(orderNo), queryPlan);
        if (tnqBillResp != null && CollectionUtils.isNotEmpty(tnqBillResp.getLoanList())) {
            return tnqBillResp.getLoanList().get(0);
        }
        return null;
    }

    /**
     * 订单查询
     *
     * @param uid       用户ID
     * @param orderNos  订单号
     * @param queryPlan 是否查询分期
     * @return
     */
    public TnqBillRespFeignV2 tnqBill(String uid, List<String> orderNos, boolean queryPlan) {
        TNQBillReqFeign req = new TNQBillReqFeign();
        req.setUid(uid);
        req.setBillNos(orderNos);
        req.setRange(queryPlan ? TERM_RANGE : LOAN_RANGE);
        return tnqBillClientV2.tnqBillV2(req);
    }
}
