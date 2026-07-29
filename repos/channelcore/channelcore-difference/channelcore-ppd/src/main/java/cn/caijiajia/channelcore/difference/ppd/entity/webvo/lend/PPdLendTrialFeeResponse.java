package cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PPdLendTrialFeeResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1111123122222311L;
    private Integer chooseAble;

    private String serviceCode;

    @JSONField(serializeUsing = MoneyParser.class)
    private Integer fee;

    private String serviceName;

    private String protocolName;

    private String url;


}
