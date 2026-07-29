package cn.caijiajia.payment.service.repository.servicefeesynclog;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2019-08-08 17:06
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceFeeSyncLog {
    private Long id;
    private Long lastId;
    private Date dealTime;
    private Date dataInsertTime;
    private Date createdAt;
    private Date updatedAt;
}
