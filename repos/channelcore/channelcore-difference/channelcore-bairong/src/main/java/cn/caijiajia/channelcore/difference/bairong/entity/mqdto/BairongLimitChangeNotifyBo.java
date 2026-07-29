package cn.caijiajia.channelcore.difference.bairong.entity.mqdto;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
public class BairongLimitChangeNotifyBo extends RestFulRequestBody {

    private static final long serialVersionUID = 2586405618655943861L;

    private Integer applyId;

    private String adjustType;

    private String adjustReason;

    private Long adjustDate;

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer totalAmount;

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer orginTotalAmount;

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer surplusAmount;

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer orginSurplusAmount;

    private String yearRate;

    private String orginYearRate;

    private Long creditEndTime;

    private Long orginCreditEndTime;

    private Long creditUnfrozenTime;

    private Long orginCreditUnfrozenTime;

    private List<AmountOption> amountOption;

    private String remark;

    @Data
    @NoArgsConstructor
    public static class AmountOption {
        private Integer min;//最小借款金额

        private Integer max;//最大借款金额

        private Integer step;//金额步长

        private List<Integer> periods;//可选借款周期
    }

}

