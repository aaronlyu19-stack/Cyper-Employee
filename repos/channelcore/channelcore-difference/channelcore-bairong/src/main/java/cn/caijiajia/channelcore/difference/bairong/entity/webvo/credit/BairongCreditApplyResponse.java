package cn.caijiajia.channelcore.difference.bairong.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class BairongCreditApplyResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 18501538437814289L;

    private Integer status;//业务状态码

    private String remark;


}
