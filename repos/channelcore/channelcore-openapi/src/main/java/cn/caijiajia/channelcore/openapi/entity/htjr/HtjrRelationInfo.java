package cn.caijiajia.channelcore.openapi.entity.htjr;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

/**
 * 联系人信息
 * @author xiayu
 * @date 2024/5/11 18:30
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HtjrRelationInfo {

    /**
     * 与本人关系
     */
    @JSONField(name = "relation")
    private String relation;
    /**
     * 联系人姓名
     */
    @JSONField(name = "name")
    private String name;

    /**
     * 联系人电话
     */
    @JSONField(name = "mobileNo")
    private String mobileNo;

}
