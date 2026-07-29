package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.entity.ContractInfoVO;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 权益信息
 *
 * @author XIAYU
 * @create 2025/02/14 16:53
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class EquityUserUrlQueryResponse extends DefaultResponseBody {

    /**
     * 权益订单号
     */
    private String equityOrderNo;


    /**
     * 行权url
     */
    private String equityUserUrl;

}
