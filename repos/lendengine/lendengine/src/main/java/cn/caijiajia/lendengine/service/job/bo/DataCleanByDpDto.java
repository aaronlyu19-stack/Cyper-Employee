package cn.caijiajia.lendengine.service.job.bo;

import cn.caijiajia.lendengine.constant.DataCleanType;
import cn.caijiajia.lendengine.util.DateUtil;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.time.ZonedDateTime;
import java.util.Date;

/**
 * 数据清洗参数
 *
 * @author 张能华
 * @date 2025/8/7 17:00
 */
@Data
public class DataCleanByDpDto {
    /**
     * 分区信息
     */
    private String ds;

    /**
     * 数据清理类型
     */
    private DataCleanType dateType;

    /**
     * 检查参数
     *
     * @return ture通过，false失败
     */
    public boolean checkParams() {
        return dateType!=null;
    }

    /**
     * 参数初始化:分区如果为空则使用当前时间减一天分区
     */
    public void paramInit() {
        if (StringUtils.isEmpty(ds)) {
            //获取当前时间减一天并转换成 yyyyMMdd
            ds = DateUtil.convert2Str(Date.from(ZonedDateTime.now().minusDays(1).toInstant()));
        }
    }
}
