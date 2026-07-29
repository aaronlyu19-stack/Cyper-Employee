package cn.caijiajia.accountingoperation.service.refund;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * date 2020/2/11
 * time 下午2:32
 *
 * @author lilongsheng
 */
@Repository
@Slf4j
@Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
public class RefundProxy {

}
