package cn.caijiajia.channelcore.difference.yqg.entity.contract;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 洋钱罐授信协议列表查询响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class YqgSceneAgreeResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 517340598466919787L;
    /**
     * 合同列表
     */
    @JSONField(name = "contract_list")
    private List<Contract> contractList;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Contract implements Serializable {

        private static final long serialVersionUID = -7135856081472085096L;
        /**
         * 合同名称
         */
        @JSONField(name = "name")
        private String name;
        /**
         * 合同地址
         */
        @JSONField(name = "url")
        private String url;
        /**
         * 强制阅读
         */
        @JSONField(name = "force_read")
        private Integer forceRead;
        /**
         * 强制阅读时间
         * 当force_read为1时,不为空；单位秒
         */
        @JSONField(name = "force_read_time")
        private Integer forceReadTime;
    }
}
