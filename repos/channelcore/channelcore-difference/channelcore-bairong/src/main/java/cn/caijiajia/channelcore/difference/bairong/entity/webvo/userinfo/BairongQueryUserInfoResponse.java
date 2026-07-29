package cn.caijiajia.channelcore.difference.bairong.entity.webvo.userinfo;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class BairongQueryUserInfoResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 18501538437814289L;

    private List<AmountOption> amountOption;//可选金额周期

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer totalAmount;//授信总金额

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer surplusAmount;//剩余可用金额

    private String yearRate;//年利率

    private Long creditEndTime;//额度失效时间

    private Long creditUnfrozenTime;//额度冻结结束时间

    private String remark;//描述

    @Data
    @NoArgsConstructor
    public static class AmountOption {
        private Integer min;//最小借款金额

        private Integer max;//最大借款金额

        private Integer step;//金额步长

        private List<Integer> periods;//可选借款周期
    }

}
