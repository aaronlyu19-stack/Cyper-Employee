package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;

/**
 * 凭证记录表
 *
 * @author wangzhicheng
 * @date 2025-11-17
 */
@Getter
@Setter
@Table(name = "certificate_record")
public class CertificateRecordPo extends BasePo {

    /**
     * 用户UID
     */
    private String uid;

    /**
     * 订单号
     */
    private String billNo;

    /**
     * 资方
     */
    private String bank;

    /**
     * 凭证类型
     */
    private String certificateType;

    /**
     * 凭证文件OSS路径
     */
    private String filePath;
}
