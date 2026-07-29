package cn.caijiajia.channelcore.components.domain.file;


import lombok.*;

/**
 * 文件信息
 * @Author: Xia Yu
 * @Date:Create: in 2024/8/30 16:11
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FileInfoExtBo {


    /**
     * 渠道
     */
    private String channel;

    /**
     * 用户openId
     */
    private String openId;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 业务流水号
     */
    private String lawId;

}
