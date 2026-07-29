package cn.caijiajia.payment.common.resp;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * CBS联行号查询响应
 *
 * @author CBS System
 * @date 2026-02-03
 */
@Getter
@Setter
public class CbsQueryResponse {

    /**
     * 操作是否成功
     */
    private boolean result = false;

    /**
     * 响应消息
     */
    private String message;

    /**
     * 联行号数据列表
     */
    private List<CbsCnapsInfoVO> data;

    /**
     * 构建成功响应对象
     *
     * @param data 联行号数据列表
     * @return 包含成功标识和数据的响应对象
     */
    public static CbsQueryResponse success(List<CbsCnapsInfoVO> data) {
        CbsQueryResponse response = new CbsQueryResponse();
        response.setResult(true);
        response.setMessage("查询成功");
        response.setData(data);
        return response;
    }

    /**
     * 构建失败响应对象
     *
     * @param message 失败原因描述
     * @return 包含失败标识和错误信息的响应对象
     */
    public static CbsQueryResponse fail(String message) {
        CbsQueryResponse response = new CbsQueryResponse();
        response.setResult(false);
        response.setMessage(message);
        return response;
    }
}
