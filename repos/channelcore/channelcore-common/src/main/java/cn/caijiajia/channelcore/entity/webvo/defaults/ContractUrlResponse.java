package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractUrlResponse extends RestFulResponseBody {
	private static final long serialVersionUID = -675831531518677255L;
	private String result;
    private String reasonCode;
    private String reasonMsg;
    private String title;
    private String contractUrl;
    private Integer contractPage;
}
