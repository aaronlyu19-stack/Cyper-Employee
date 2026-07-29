package cn.caijiajia.customeroperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 功能描述：客户基本信息视图变更日志查询
 *
 * @author 刘豪
 * @date 2024/6/24 15:39
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MainInfoViewChangeLogReq {
    @Builder.Default
    private Integer currentPage = 1;
    @Builder.Default
    private Integer pageSize = 10;
    private String customerNo;
    /**
     * 多个以逗号隔开
     */
    private String changeCode;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;
}
