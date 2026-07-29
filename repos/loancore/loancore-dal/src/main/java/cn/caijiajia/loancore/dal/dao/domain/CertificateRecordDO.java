package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 凭证记录DO
 *
 * @author wangzhicheng
 * @date 2025-11-17
 */
@Getter
@Setter
@Accessors(chain = true)
public class CertificateRecordDO extends BaseDO {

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
     * 凭证类型:LOAN-放款凭证 COMPENSATION-代偿凭证
     */
    private String certificateType;

    /**
     * 凭证文件OSS路径
     */
    private String filePath;
}
