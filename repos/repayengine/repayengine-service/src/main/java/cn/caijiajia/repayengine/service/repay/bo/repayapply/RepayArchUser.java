package cn.caijiajia.repayengine.service.repay.bo.repayapply;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/07/19 13:59
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayArchUser {

    private Long id;

    private String uid;

    private Date createdAt;

    private String createdBy;

    private Date updatedAt;

    private String updatedBy;
}
