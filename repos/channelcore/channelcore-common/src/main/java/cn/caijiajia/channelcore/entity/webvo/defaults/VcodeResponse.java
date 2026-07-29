package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class VcodeResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 283421407741995914L;
    private String seqNo;
}
