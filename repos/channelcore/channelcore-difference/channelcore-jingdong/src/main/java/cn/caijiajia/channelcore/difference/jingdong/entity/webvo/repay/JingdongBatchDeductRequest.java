package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import lombok.Data;

@Data
public class JingdongBatchDeductRequest extends JingdongRequestBody {
    private static final long serialVersionUID = 1121212333321000L;

    private String withholdDate;

}
