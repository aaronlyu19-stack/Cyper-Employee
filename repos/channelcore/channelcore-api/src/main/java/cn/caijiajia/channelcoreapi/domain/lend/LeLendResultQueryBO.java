package cn.caijiajia.channelcoreapi.domain.lend;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * lendengine 借款结果查询请求
 *
 * @author liuchenglong
 * @date 2025-02-26 14:54
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LeLendResultQueryBO {

    /**
     * 业务流水号
     */
    private String bizSerial;

    /**
     * 借款提交流水号
     */
    private String submitBizSerial;
    
    /**
     * UID
     */
    private String uid;
}
