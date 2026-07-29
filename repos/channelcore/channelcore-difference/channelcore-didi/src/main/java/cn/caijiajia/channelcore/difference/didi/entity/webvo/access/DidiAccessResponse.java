package cn.caijiajia.channelcore.difference.didi.entity.webvo.access;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DidiAccessResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 212121233313221100L;

    /**是否允许授信申请*/
    private boolean enableApply;

    /**enableApply 返回false的时候，填入不允许的原因描述*/
    private String desc;


}
