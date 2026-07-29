package cn.caijiajia.channelcore.difference.hello.entity.webvo.contract;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HelloContractUrlResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1253948126009563617L;

    /**
     * 0-征信授权查询委托书1-个人信息使用授权书2-委托扣款协议3-个人借款额度合同4-个人借款电子合同
     **/
    private String type="";

    /**
     * url地址
     **/
    private String url;

    /**
     * 合同名称
     **/
    private String name;

}
