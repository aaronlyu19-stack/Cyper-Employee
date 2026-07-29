package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.access;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ZhonganAccessResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 312121233313221100L;

    private String certiNo;

    private String phone;

    /** 是否允许授信 */
    @JSONField(name = "isAllowCredit")
    private boolean isAllowCredit;

}
