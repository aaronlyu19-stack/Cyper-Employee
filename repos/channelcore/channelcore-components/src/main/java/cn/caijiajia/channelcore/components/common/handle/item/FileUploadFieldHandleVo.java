package cn.caijiajia.channelcore.components.common.handle.item;

import lombok.Getter;
import lombok.Setter;

/**
 * 文件上传字段处理
 * @author wuxiaoxing
 * @date 2024/5/17 18:22
 */
@Getter
@Setter
public class FileUploadFieldHandleVo {

    //图片
    private String picBase64;

    //请求号
    private String applyNo;

    //文件类型
    private String fileType;

    //渠道
    private String channel;
}
