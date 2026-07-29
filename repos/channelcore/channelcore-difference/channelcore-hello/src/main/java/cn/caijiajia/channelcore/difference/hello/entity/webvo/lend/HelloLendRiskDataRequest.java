package cn.caijiajia.channelcore.difference.hello.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HelloLendRiskDataRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1253948126009563528L;

    /**
     * 月收入
     **/
    private String salary;

    /**
     * 公司名称
     **/
    private String companyName;

    /**
     * 公司地址
     **/
    private String companyAddress;

    /**
     * 公司电话
     **/
    private String companyPhone;

    /**
     * 婚姻状态(0 未婚， 1已婚，2丧偶，3 离异)
     **/
    private String marriage;

    /**
     * 邮箱
     **/
    private String email;

}
