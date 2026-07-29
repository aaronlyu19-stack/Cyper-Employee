package cn.caijiajia.user.common.req;

import lombok.Data;

/**
 * @author gaolong
 * @date 2020/2/26
 */
@Data
public class CleanWechatLogReq {

    private String type;

    private String uid;

    private String openId;

    private String fileUrl;
}
