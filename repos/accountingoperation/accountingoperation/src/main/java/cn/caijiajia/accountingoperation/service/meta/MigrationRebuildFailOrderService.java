package cn.caijiajia.accountingoperation.service.meta;

import cn.caijiajia.accountingoperation.domain.MetaRebuildFailOrder;
import cn.caijiajia.accountingoperation.mapper.MetaRebuildFailOrderMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

@Component
public class MigrationRebuildFailOrderService extends AbstractMigrationService<MetaRebuildFailOrder>{

    public static final String BCP_STAGE_ORDER_NOT_EQUAL_BASE_BANKGATEWAY = "bcp_stage_order_not_equal_base_bankgateway";

    @Override
    protected MigrationServiceConfig getConfig() {
        return new MigrationServiceConfig(StringUtils.uncapitalize(MetaRebuildFailOrderMapper.class.getSimpleName()), BCP_STAGE_ORDER_NOT_EQUAL_BASE_BANKGATEWAY);
    }
}
