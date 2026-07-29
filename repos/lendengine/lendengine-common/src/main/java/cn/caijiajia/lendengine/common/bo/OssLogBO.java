package cn.caijiajia.lendengine.common.bo;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @Auther: handian
 * @Date: 2021/1/13 2:42 下午
 * @Description:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OssLogBO {
    /**
     * 主键
     */
    private Long id;
    /**
     * 用户编号
     */
    private String uid;
    /**
     * 类型
     */
    private String type;
    /**
     * 路由结果
     */
    private String result;
    /**
     * oss唯一标识
     */
    private String fileKey;
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    private String createBy;
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
    private String updateBy;
    /**
     * 业务类型
     */
    private String bizType;
    /**
     * 输入项
     */
    private String facts;
}
