package cn.caijiajia.channelcore.difference.yzf.entity.mqdto;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YzfOfflineRepayNotifyBo extends RestFulRequestBody {
    private static final long serialVersionUID = 2581838436543314468L;
    private String orderNo;
    private String couponNo;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer reductionAmount;
    private List<OffLineRepayOrderInfo> offLineRepayOrderInfoList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OffLineRepayOrderInfo {
        /**
         * 开始期数
         */
        private Integer period;
        /**
         * 结束期数
         */
        private Integer endPeriod;
        /**
         * 外部还款订单号
         */
        private String outRepayNo;
        /**
         * 还款类型
         */
        private String repayType;
        @JSONField(serializeUsing = MoneyParser.class)
        private int currentTotal;
        @JSONField(serializeUsing = MoneyParser.class)
        private int currentInstallPrincipal;
        @JSONField(serializeUsing = MoneyParser.class)
        private int currentInstallFee;
        @JSONField(serializeUsing = MoneyParser.class)
        private int currentInterest;
        @JSONField(serializeUsing = MoneyParser.class)
        private int currentServiceFee;
        @JSONField(serializeUsing = MoneyParser.class)
        private int currentAssuranceFee;
        @JSONField(serializeUsing = MoneyParser.class)
        private int CurrentGuarnteeFee;
        @JSONField(serializeUsing = MoneyParser.class)
        private int currentOverdueFineFee;
    }

}
