package cn.caijiajia.fundcore.bo.cert.context;


import cn.caijiajia.fundcore.bo.cert.config.CertConfigBo;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.enums.cert.CertFilePullModeEnum;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 拉取凭证文件上下文
 *
 * @auth ：majc
 * @date ：2025/2/28
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CertFilePullContext {

    /**
     * 拉取凭证文件模式
     */
    private CertFilePullModeEnum filePullModeEnum;

    /**
     * 资方
     */
    private String bank;

    /**
     * 指定订单号
     */
    private String stageOrderNo;
    /**
     * 业务日期
     */
    private Date bizDate;

    /**
     * 凭证类型
     */
    private CertTypeEnum certType;

    /**
     * 凭证配置
     */
    private CertConfigBo certConfigBo;

    /**
     * oss一次下载最大数量 最小为 2 最大 1000
     */
    private Integer maxNum;

    /**
     * 期次
     */
    private Integer stageNo;

    /**
     * 是否强制更新
     */
    private boolean ifForceUpdate = false;

    /**
     * 资产ID（可选）
     * 用于支持 asset 维度的凭证配置区分
     */
    private String assetId;

    public String getBizDateString() {
        return DateUtils.dateToString(this.bizDate, DateStyle.YYYYMMDD);
    }
}
