package cn.caijiajia.user.common.resp;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author gaolong
 * @date 2020/2/26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CleanWechatLogPageResp {

    /**
     * 总页数
     */
    private long pageTotal;

    /**
     * 分页数据
     */
    private List<CleanWechatLogData> pageData;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CleanWechatLogData {

        private Long id;

        private String batchNo;

        private String auditStatus;

        private String type;

        private Integer totalNum;

        private Integer successNum;

        private Integer failNum;

        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date createdAt;

        private Date updatedAt;

        private String operator;

        private String reviewer;

    }
}
