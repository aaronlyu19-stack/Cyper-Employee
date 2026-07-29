package cn.caijiajia.channelcoreapi.domain.trackaction;

import cn.caijiajia.channelcoreapi.constants.trackaction.UploadTdActionType;
import lombok.*;

import java.util.Date;

/**
 * @author wangtaotao
 */
@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UploadTdActionData {

    /**
     * 用户id
     */
    private String uid;
    /**
     * 时间
     */
    private Date actionTime;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 来源app
     */
    private String appName;
    /**
     * 行为数据
     */
    private UploadTdActionType action;


}
