package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class YzfWithHoldApplyResp extends DefaultResponseBody {
    private static final long serialVersionUID = 477043081233766510L;

    private String orderNo;

    private String deductSeqNo;

}
