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
public class CleanWechatDetailPageResp {

    /**
     * 总页数
     */
    private long pageTotal;

    /**
     * 分页数据
     */
    private List<CleanWechatDetailPageResp.UserWechatDetailData> pageData;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UserWechatDetailData {

        private Long id;

        private String batchNo;

        private String uid;

        private String openid;

        private String status;

        private String bindStatus;

        private Date createdAt;

        @JSONField(format = "yyyy-MM-dd HH:mm:ss")
        private Date updatedAt;

    }
}
