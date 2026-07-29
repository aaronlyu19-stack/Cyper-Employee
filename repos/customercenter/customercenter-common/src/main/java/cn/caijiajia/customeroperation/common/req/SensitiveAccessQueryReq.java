package cn.caijiajia.customeroperation.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 功能描述：敏感信息日志列表查询REQ
 *
 * @author 刘豪
 * @date 2024/5/1 17:00
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SensitiveAccessQueryReq {

    /**
     * 客户UID
     */
    @ApiModelProperty("uid")
    private String uid;
    /**
     * 内部访问用户UID
     */
    @ApiModelProperty("accessUid")
    private String accessUid;


    /**
     * 查询开始时间
     */
    @ApiModelProperty("createdAt")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    /**
     * 查询结束时间
     */
    @ApiModelProperty("updatedAt")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    /**
     * 当前第几页，从1开始
     */
    @ApiModelProperty("当前第几页，从1开始")
    private Integer currentPage = 1;

    /**
     * 当前每页条数
     */
    @ApiModelProperty("当前每页条数")
    private Integer pageSize = 10;
}
