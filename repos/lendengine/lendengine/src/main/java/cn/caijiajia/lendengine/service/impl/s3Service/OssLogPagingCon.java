package cn.caijiajia.lendengine.service.impl.s3Service;

import cn.caijiajia.lendengine.common.bo.paging.PagingCond;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Auther: handian
 * @Date: 2021/1/14 2:15 下午
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OssLogPagingCon extends PagingCond {

    /**
     * 用户编号
     */
    private String uid;

    /**
     * 开始时间
     */
    private Date startDate;
    /**
     * 结束时间
     */
    private Date endDate;

    /**
     * 路由结果
     */
    private String result;

    /**
     * 类型
     */
    private String type;

    private String bizSerial;

}
