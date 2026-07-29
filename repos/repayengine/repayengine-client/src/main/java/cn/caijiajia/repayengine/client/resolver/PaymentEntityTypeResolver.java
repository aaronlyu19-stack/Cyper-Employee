package cn.caijiajia.repayengine.client.resolver;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.config.XdUnsecuredPayChannelResolver;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Payment 交易主体解析器。
 *
 * <p>统一处理小贷无担保场景的 XD/SH 主体选择，确保支付、查询和拉起支付使用相同规则。</p>
 */
@Component
public class PaymentEntityTypeResolver {

    @Autowired
    private GrayApiConfigs grayApiConfigs;
    @Autowired
    private XdUnsecuredPayChannelResolver xdUnsecuredPayChannelResolver;

    /**
     * 根据扣款单的资金包和业务码解析 Payment 交易主体。
     *
     * @param deductBill 扣款单
     * @return 同时命中小贷无担保资金包和 DOCKING 业务码时返回 XD，否则返回 SH
     */
    public EntityTypeEnum resolveEntityType(BaseDeductBill deductBill) {
        DeductBillExtInfo extInfo = deductBill.fetchExtInfo();
        List<String> unsecuredAssetList = grayApiConfigs.getXdUnsecuredAssetList();
        // 支付参数在扣款单落表前生成，此时 payChannel 还是原值，必须使用已确定的 bizCode 路由。
        boolean useXdEntity = unsecuredAssetList != null
                && unsecuredAssetList.contains(extInfo.getAssetId())
                && PayChannel.DOCKING == xdUnsecuredPayChannelResolver.resolvePayChannel(extInfo.getBizCode());
        return useXdEntity ? EntityTypeEnum.XD : EntityTypeEnum.SH;
    }
}
