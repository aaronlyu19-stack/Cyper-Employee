package cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PPdLendSubmitResponse extends RestFulResponseBody {
	private static final long serialVersionUID = 7734632652680333565L;
	@JSONField(name = "code_status")
	@Builder.Default
    private Integer codeStatus = 0;
	
    @JSONField(name = "bind_card_flag")
    @Builder.Default
    private Integer bindCardFlag = 1;
}
