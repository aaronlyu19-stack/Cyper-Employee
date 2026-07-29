package cn.caijiajia.channelcore.difference.ppd.entity.webvo.contract;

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
public class PPdContractUrlResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1111111222222311L;

    @JSONField(name = "contract_url")
    private String contractUrl;//合同url	string	否
    @JSONField(name = "contract_name")
    private String contractName;//合同名称	String	否	如下表所示
    @JSONField(name = "contract_type")
    private Integer contractType;//合同类型	int	是	如需要需提前约定


}
