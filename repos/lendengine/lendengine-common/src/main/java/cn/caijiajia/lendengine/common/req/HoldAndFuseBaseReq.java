package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Name: cn.caijiajia.lendengine.common.req<br>
 * Date: 2020-08-07<br>
 * Time: 10:27<br>
 *
 * @author zhangzhiwei
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HoldAndFuseBaseReq {

    private String assetId;

    private String status;
}
