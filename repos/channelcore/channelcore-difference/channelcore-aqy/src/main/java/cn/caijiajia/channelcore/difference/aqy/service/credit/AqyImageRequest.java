package cn.caijiajia.channelcore.difference.aqy.service.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import lombok.*;

/**
 * 文件下载
 *
 * @author wangtaotao
 */
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AqyImageRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -7091200035695079740L;

    private String imgKey;

    private String url;

    private PhotoTypeEnum photoTypeEnum;

}
