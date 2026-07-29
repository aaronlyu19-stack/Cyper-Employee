package cn.caijiajia.channelcore.difference.liantong.entity.mqdto;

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
public class LiantongRepayResultNotifyBo extends RestFulRequestBody {
    private static final long serialVersionUID = 2581838436543314468L;
    private String repayNo;
    private String hzfRepayNo;
    private String status;
    private String resultMsg;
    private String repayTime;
    private String repayMode;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer sumAmount;
    private List<RepayInfo> repayInfoList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayInfo {
        private String loanNo;
        private List<Info> info;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Info {
        private String installmentNo;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer amount;
    }
}
