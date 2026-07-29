package cn.caijiajia.user.common.zhx;

import cn.caijiajia.user.common.req.PageBaseReq;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 中禾信短信记录查询请求
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ZhxUserSmsRecordQueryReq extends PageBaseReq {
    /**
     * 模板编码
     */
    private String templateCode;
}
