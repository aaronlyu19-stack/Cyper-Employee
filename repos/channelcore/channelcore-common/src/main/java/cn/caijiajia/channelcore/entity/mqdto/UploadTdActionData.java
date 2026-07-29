package cn.caijiajia.channelcore.entity.mqdto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadTdActionData {

    private String uid;

    private Date actionTime;

    private String channel;

    private String mobile;

    private String appName;

    // 行为数据
    private Type action;


    @AllArgsConstructor
    public enum Type {
        FIRST_LOGIN_COUNTS,
        AFR_COUNTS,
        IDENTITY_AUTH_COUNTS,
        CARD_COUNTS,
        PEOPLE_INFO_COUNTS,
        AUTO_AUDIT_COUNTS;
    }

}
