package cn.caijiajia.channelcore.difference.aqy.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * <pre>
 * 授信pcr文件下载请求
 * </pre>
 *
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyDownImgRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -2954000611963380976L;

    /**
     * 文件id
     */
    private String fileId;

}
