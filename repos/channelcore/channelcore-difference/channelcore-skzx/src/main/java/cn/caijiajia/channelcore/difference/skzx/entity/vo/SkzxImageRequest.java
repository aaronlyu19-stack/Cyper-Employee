package cn.caijiajia.channelcore.difference.skzx.entity.vo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import lombok.*;

/**
 * 360数科智信文件下载
 *
 * @author wangtaotao
 */
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SkzxImageRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -2098341687507237787L;

    private String imgKey;

    private String imgId;

    private PhotoTypeEnum photoTypeEnum;

}
