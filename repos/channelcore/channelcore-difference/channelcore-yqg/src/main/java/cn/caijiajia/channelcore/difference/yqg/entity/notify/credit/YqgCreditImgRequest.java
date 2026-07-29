package cn.caijiajia.channelcore.difference.yqg.entity.notify.credit;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;


/**
 * <pre>
 * 洋钱罐授信图片获取
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class YqgCreditImgRequest extends RestFulResponseBody {

    private static final long serialVersionUID = -3630766800976198083L;
    /**
     * 授信编号
     */
    @JSONField(name = "credit_no")
    private String creditNo;
    /**
     * 图片token
     */
    @JSONField(name = "token")
    private String token;

}
