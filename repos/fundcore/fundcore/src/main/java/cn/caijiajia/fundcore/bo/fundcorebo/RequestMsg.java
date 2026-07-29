package cn.caijiajia.fundcore.bo.fundcorebo;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RequestMsg {
    private MsgHdr msgHdr;
    private CommonBody commonBody;

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MsgHdr {
        private String uid;
        private String sendSystem;
        private String receiveSystem;
        private String requestMsgId;
        private String version;
        private String msgDirect;
    }

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CommonBody {
        private String bizSerial;
        private String group;
        private String param;
        private String transCode;
    }
}
