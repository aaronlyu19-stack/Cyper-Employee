package cn.caijiajia.channelcore.difference.hello.entity.webvo.contract;

import java.util.List;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HelloContractResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1253948126009563620L;
    private List<HelloContractUrlResponse> result;
}
