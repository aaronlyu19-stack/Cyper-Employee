package cn.caijiajia.customercenter.base.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author 黄士民
 * @date 2024/5/10 16:39
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ContactInfoMsg {

    /**
     * 消息类型 SAVE、DELETE
     */
    private String msgType;

    /**
     * 变更时间
     */
    private Date uploadTime;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 手机号md5
     */
    private String mobileMd5;
    /**
     * 手机号sha256
     */
    private String mobileSha256;

    /**
     * 来源场景
     */
    private String sourceScene;

    /**
     * 号码类型
     */
    private String phoneType;

}
