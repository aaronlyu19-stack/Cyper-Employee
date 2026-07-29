package cn.caijiajia.fundcore.domain;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * @author lvyg
 * @date 2021-09-01
 */
@Builder
@Getter
@Setter
public class StageOrderExtendInfo {
    /**
     * 发布日期
     */
    private String publishDate;

    /**
     * lpr利率执行结束时间
     */
    private String lprEndDate;

    /**
     * 1年期限贷款市场报价利率（LPR) 基础利率
     */
    private String baseRate;

    /**
     * 有效日期
     */
    private Date effDate;

    /**
     * 五年期LPR发布日期
     */
    private String fivePublishDate;

    /**
     * 5年期限贷款市场报价利率（LPR）
     */
    private String fiveBaseRate;

    /**
     * 扩展信息
     */
    private String extendInfo;

    public StageOrderExtendInfo(){

    }
    public StageOrderExtendInfo(String publishDate, String lprEndDate, String baseRate, Date effDate, String fivePublishDate, String fiveBaseRate) {
        this.publishDate = publishDate;
        this.lprEndDate = lprEndDate;
        this.baseRate = baseRate;
        this.effDate = effDate;
        this.fivePublishDate = fivePublishDate;
        this.fiveBaseRate = fiveBaseRate;
    }

    public StageOrderExtendInfo(String publishDate, String lprEndDate, String baseRate, Date effDate, String fivePublishDate, String fiveBaseRate,String extendInfo) {
        this.publishDate = publishDate;
        this.lprEndDate = lprEndDate;
        this.baseRate = baseRate;
        this.effDate = effDate;
        this.fivePublishDate = fivePublishDate;
        this.fiveBaseRate = fiveBaseRate;
        this.extendInfo = extendInfo;
    }
}
