package cn.caijiajia.channelcore.difference.aqy.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import java.io.Serializable;

/**
 * @description: 查询渠道放图片请求对象
 * @author: xiajiyun
 * @createDate: 2023-02-14 7:13 下午
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyPicQueryReq extends RestFulRequestBody {

    private static final long serialVersionUID = 2302839411114322897L;

    /**
     * 渠道方的图片url地址
     */
    private String url;

    /**
     * 图片类型，参考 ImgTypeEnum
     */
    private String type;

    /**
     * 渠道方在授信时传的cuid
     */
    private String userId;
}
