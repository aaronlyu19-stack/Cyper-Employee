package cn.caijiajia.customercenter.base.resp.customer;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 变更日志
 *
 * @author 付晓飞
 * @date 2024/11/7 17:04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserApplyInfoChangeLogResp {

    private List<UserApplyChangeLog> changeLogList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserApplyChangeLog{
        private JSONObject preContent;
        private JSONObject afterContent;
        private Date updatedAt;
    }
}
