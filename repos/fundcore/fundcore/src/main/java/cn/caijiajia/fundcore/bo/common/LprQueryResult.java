package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author GengZhuozhuo
 * @date 2019-10-15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LprQueryResult implements IBaseResult {

    /**
     * 状态
     */
    private StatusEnum status;


    /**
     * 返回码
     */
    private String retCode;


    /**
     * 返回描述
     */
    private String retMsg;

    /**
     * 发布日期
     */
    private String publishDate;

    /**
     * lpr利率执行结束时间
     */
    private String lprEndDate;

    /**
     * 基础利率
     */
    private String baseRate;

    /**
     * 请求Id
     */
    private String requestNo;

    /**
     * 有效日期
     */
    private Date effDate;

    /**
     * 五年期LPR发布日期
     */
    private String fivePublishDate;

    /**
     * 五年期基础利率
     */
    private String fiveBaseRate;


}
