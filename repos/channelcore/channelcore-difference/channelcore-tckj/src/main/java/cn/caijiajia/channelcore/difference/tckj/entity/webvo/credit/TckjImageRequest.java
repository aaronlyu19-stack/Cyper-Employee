package cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.tckj.constants.credit.ImgTypeEnum;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import lombok.*;

/**
 * 58同城文件下载
 *
 * @author wangtaotao
 */
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TckjImageRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 3419020802633331285L;

    private String imgKey;

    private String url;

    private PhotoTypeEnum photoTypeEnum;

    private ImgTypeEnum imgTypeEnum;

}
