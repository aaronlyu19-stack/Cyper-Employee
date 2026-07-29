package cn.caijiajia.channelcore.difference.fql.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * <pre>
 * 授信pcr文件下载请求
 * </pre>
 *
 * @author admin
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlDownImgRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -3741225934273126962L;
    /**
     * 文件id
     */
    private String fileId;

}
