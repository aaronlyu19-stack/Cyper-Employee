package cn.caijiajia.accountingoperation.common.req.flowengine;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Created by wuyichao on 2017/7/16.
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RejectTaskReq {
    private String businessType;

    private String orderNo;

    private String starter;

    private String taskId;

    private Map<String, Object> variables;

    private List<CommentVo> commentList;

    @Data
    public static class CommentVo {
        private String type;

        private String content;

        private String handler;

        private Date createTime;
    }
}
