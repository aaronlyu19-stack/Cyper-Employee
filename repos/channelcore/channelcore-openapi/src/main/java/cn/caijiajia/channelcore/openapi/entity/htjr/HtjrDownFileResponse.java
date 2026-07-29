package cn.caijiajia.channelcore.openapi.entity.htjr;

import cn.caijiajia.channelcore.facade.Response;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * 文件下载返回
 * @author xiayu
 * @date 2024/7/3 15:38
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HtjrDownFileResponse implements Serializable, Response {
    private static final long serialVersionUID = -7582676464473518023L;

    private List<HtjrFileInfo> fileInfos;


}
