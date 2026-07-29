package cn.caijiajia.customercenter.migration.card.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title:
 * Description:
 * Copyright: 数禾科技 Copyright(c) 2024-06-24
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "contract_log")
public class ContractLog implements ISynData {

    /**
     * id
     */
    @Id
    private Long id;
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 协议流水号
     */
    private String contractSerial;
    /**
     * 协议名称
     */
    private String contractName;
    /**
     * 状态
     */
    private String state;

    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;

}
