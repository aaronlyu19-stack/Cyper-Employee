package cn.caijiajia.channelcore.difference.bairong.entity.mqdto;

import cn.caijiajia.channelcore.difference.bairong.entity.webvo.credit.BairongQueryCreditResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.util.List;

@Setter
@Getter
@Builder
public class BairongCreditResultNotifyBo extends RestFulRequestBody {

    private static final long serialVersionUID = 8648405618655943861L;

    private Integer applyId;

    private Integer status;//业务状态码

    private Integer rejectReason;//拒绝原因(拒绝时必传)

    private String remark;//描述

    private List<BairongQueryCreditResponse.AmountOption> amountOption;//可选金额周期(授信成功必传)

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer totalAmount;//授信总金额(授信成功必传)

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer surplusAmount;//剩余可用金额(授信成功必传)

    private String yearRate;//年利率(授信成功必传)

    private Long creditEndTime;//额度失效时间

    private Long creditUnfrozenTime;//额度冻结结束时间

    @Data
    @NoArgsConstructor
    public static class AmountOption {
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer min;//最小借款金额

        @JSONField(serializeUsing = MoneyParser.class)
        private Integer max;//最大借款金额

        private Integer step;//金额步长

        private List<Integer> periods;//可选借款周期
    }
}
