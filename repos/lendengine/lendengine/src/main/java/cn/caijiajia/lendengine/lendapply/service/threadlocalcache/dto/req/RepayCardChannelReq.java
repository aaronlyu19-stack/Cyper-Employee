package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author handian
 * @Date 2022/5/13 14:27
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayCardChannelReq {

    private String repayCardId;

    private String repayCardNo;
}
