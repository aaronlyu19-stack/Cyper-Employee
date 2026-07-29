package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DecisionChoseInfoReq {

    private String uid;

    private String identificationNo;

    private String mobile;

    private String city;

    private String channel;

    private String lawId;

    private String auditMobile;

    private String academic;

    private String bizType;

    private String bindCardType;

    private String fromApp;

    private String spreadUrl;

    private String focusBuildLevel;

    private String osType;

    private String innerVersion;

    private String lv1ChannelCode;

    private String lv2ChannelCode;

    private String lv3ChannelCode;


}
