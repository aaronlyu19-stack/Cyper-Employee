package cn.caijiajia.channelcore.difference.didi.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiCreditApplyResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 18501538437814289L;

    private String creditId;

    private String applicationId;

    private String extendsInfo;

    private List<RefusalReason> refusalReasons;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefusalReason {
        private String code;

        private String message;
    }


}
