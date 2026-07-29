package cn.caijiajia.accountingoperation.proxy.dto;

import cn.caijiajia.oneservice.common.enums.QueryStatusEnum;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

/**
 * OneService 异步查询结果 DTO
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Getter
@Setter
@Builder
public class OneServiceAsyncResult {

    /**
     * 异步查询ID，用于后续轮询获取结果
     */
    private String queryId;

    /**
     * 查询状态
     */
    private QueryStatusEnum queryStatus;

    /**
     * 查询信息
     */
    private String msg;

    /**
     * 查询结果数据（仅在 SUCCESS 时有值）
     */
    private List<Map<String, Object>> jsonData;
}
