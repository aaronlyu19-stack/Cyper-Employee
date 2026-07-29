package cn.caijiajia.channelcore.components.common.handle.item;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 日期字段处理
 *
 * @author wuxiaoxing
 * @date 2023/5/23 15:33
 */
@Getter
@Setter
public class DateFieldHandleVo {
    private Long longDate;
    private Date date;
    private String format;
    private String strDate;
    private String inFormat;
    private String outFormat;


    /**
     * 格式化日期
     * YYYY-MM-DD
     */
    private String dateFormat;

    //加
    private Integer add;

    //身份证开始时间
    private String idStartDate;

    //身份证到期时间
    private String idEndDate;
}
