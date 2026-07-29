package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * <pre>
 * 授信pcr文件下载请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqDownImgRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -2937817567870354539L;
    /**
     * 文件id
     */
    private String fileId;

}
