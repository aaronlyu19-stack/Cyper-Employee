package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Setter
@Getter
public class LendListQueryResponse extends DefaultResponseBody {
    private static final long serialVersionUID = 2495211546192335966L;
    private String userId;

    private List<LendQueryResponse> lendQueryResponseList;

    private Integer totalNum;


    @Builder(builderMethodName = "lendListQueryResponseBuilder")
    public LendListQueryResponse(String userId, List<LendQueryResponse> lendQueryResponseList) {
        super();
        this.userId = userId;
        this.lendQueryResponseList = lendQueryResponseList;
    }


    public LendListQueryResponse() {
        super();
    }

    ;

}
