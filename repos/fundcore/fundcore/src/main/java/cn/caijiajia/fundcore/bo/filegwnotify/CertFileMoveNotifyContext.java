package cn.caijiajia.fundcore.bo.filegwnotify;


import cn.caijiajia.fundcore.bo.cert.config.CertConfigBo;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 文件网关通知上下文
 *
 * @auth ：majc
 * @date ：2025/2/28
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CertFileMoveNotifyContext extends FileMoveNotifyContext {

    /**
     * 网关转存路径
     */
    private String dstPath;
    /**
     * 凭证类型
     */
    private CertTypeEnum certTypeEnum;

    /**
     * 业务日期
     */
    private Date bizDate;

    /**
     * 凭证配置
     */
    private CertConfigBo certConfigBo;

}
