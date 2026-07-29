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
@Table(name = "card_trans_log")
public class CardTransLog implements ISynData {

    @Id
    private Long id;

    private String uid;

    private String transType;

    private String cardNo;

    private String cardType;

    private String transDetails;

    private String fromAppName;

    private Date createdAt;
}
