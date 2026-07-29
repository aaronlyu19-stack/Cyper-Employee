package cn.caijiajia.accountingoperation.service.meta;

import cn.caijiajia.accountingoperation.domain.MetaRepayReverse;
import org.springframework.stereotype.Service;

/**
 * Name: MigrationRepayReverseService<br>
 * Date: 2018/6/20<br>
 * Time: 上午10:58<br>
 *
 * @author yaocheng
 */
@Service
public class MigrationRepayReverseService extends AbstractMigrationService<MetaRepayReverse> {

    public static final String BCP_CHECK_REPAY_BASE_LOAN = "bcp_check_repay_base_loan";

    @Override
    protected MigrationServiceConfig getConfig() {
        return new MigrationServiceConfig("metaRepayReverseMapper", BCP_CHECK_REPAY_BASE_LOAN);
    }
}
