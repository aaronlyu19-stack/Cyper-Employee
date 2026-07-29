package cn.caijiajia.channelcore.difference.eleme.entity.mqdto;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ElemeCreditApplyNotifyBo extends RestFulRequestBody {

    private static final long serialVersionUID = 8648405618655943861L;

    private String userId;//用户编号

    private String creditNo;//授信流水号

}
