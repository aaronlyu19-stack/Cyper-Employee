package cn.caijiajia.channelcore.difference.liantong.entity.webvo.contract;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LiantongSignCodeResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 1121212333111112L;

    /** 协议code */
    private List<String> contractNoList;
}
